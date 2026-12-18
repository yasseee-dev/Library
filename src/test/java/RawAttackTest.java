import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente "malo": habla con tu servidor usando solo sockets del JDK,
 * sin Connection, sin PacketSerializer y sin tu registro de tipos.
 *
 * Uso:
 *   1. Arranca tu EchoServer (puerto 5000 por defecto).
 *   2. Ejecuta este archivo:  java RawAttackTest.java [host] [puerto]
 *
 * Despues de cada mensaje malicioso comprueba que el servidor sigue
 * atendiendo a un cliente normal.
 */
public class RawAttackTest {

    /** hangUp = true: el cliente cierra el socket justo despues de enviar. */
    record Case(String name, byte[] bytes, boolean hangUp) {}

    enum Outcome { CLOSED, OPEN, ANSWERED, HUNG_UP, UNREACHABLE }

    static final int TIMEOUT_MS = 2000;
    static final String HEALTH_JSON =
            "{\"id\":\"hc\",\"type\":\"core:string\",\"payload\":\"ping\"}";

    static String host = "localhost";
    static int port = 5000;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) host = args[0];
        if (args.length > 1) port = Integer.parseInt(args[1]);

        System.out.println("Probando servidor en " + host + ":" + port);
        if (!alive()) {
            System.out.println("El servidor no responde a un cliente normal."
                    + " Esta corriendo EchoServer? Esta bien el puerto?");
            System.exit(2);
        }
        System.out.println("Linea base OK: un cliente normal recibe su eco.\n");

        int pass = 0, warn = 0, info = 0, fail = 0;

        for (Case c : cases()) {
            Outcome outcome = attack(c);
            Thread.sleep(300);
            boolean healthy = alive();

            String verdict;
            String detail;
            if (!healthy) {
                verdict = "FAIL";
                detail = "el servidor dejo de atender a clientes normales";
                fail++;
            } else if (outcome == Outcome.CLOSED || outcome == Outcome.HUNG_UP) {
                verdict = "PASS";
                detail = outcome == Outcome.CLOSED
                        ? "el servidor cerro esa conexion y sigue vivo"
                        : "el servidor sigue vivo tras cortar el cliente";
                pass++;
            } else if (outcome == Outcome.OPEN) {
                verdict = "WARN";
                detail = "el servidor dejo la conexion abierta esperando mas"
                        + " (sigue vivo, pero revisa si deberia cerrarla)";
                warn++;
            } else {
                verdict = "INFO";
                detail = "el servidor respondio algo (sigue vivo)";
                info++;
            }
            System.out.printf("[%s] %-46s %s%n", verdict, c.name(), detail);
        }

        System.out.printf("%nResumen: %d PASS, %d WARN, %d INFO, %d FAIL%n",
                pass, warn, info, fail);
        if (fail > 0) System.exit(1);
    }

    // ------------------------------------------------------------------
    // Mensajes a probar
    // ------------------------------------------------------------------

    static List<Case> cases() {
        List<Case> list = new ArrayList<>();

        // Tipos
        list.add(new Case("tipo inventado (java.lang.Runtime)",
                frame("{\"id\":\"1\",\"type\":\"java.lang.Runtime\",\"payload\":{}}"), false));
        list.add(new Case("tipo con nombre de clase de tu libreria",
                frame("{\"id\":\"1\",\"type\":\"net.yasseee.library.com.Connection\",\"payload\":{}}"), false));
        list.add(new Case("tipo registrado, payload equivocado",
                frame("{\"id\":\"1\",\"type\":\"core:int\",\"payload\":\"abc\"}"), false));
        list.add(new Case("sin campo type",
                frame("{\"id\":\"1\",\"payload\":\"hola\"}"), false));
        list.add(new Case("payload null en core:string",
                frame("{\"id\":\"1\",\"type\":\"core:string\",\"payload\":null}"), false));

        // Contenido que no es un paquete
        list.add(new Case("no es JSON (palabra suelta)", frame("hola"), false));
        list.add(new Case("JSON vacio {}", frame("{}"), false));
        list.add(new Case("JSON null", frame("null"), false));
        list.add(new Case("bytes que no son UTF-8 valido",
                frame(new byte[] {(byte) 0xFF, (byte) 0xFE, (byte) 0xFD, (byte) 0xC3, 0x28}), false));

        // Cabecera de longitud
        list.add(new Case("longitud negativa (-1)", header(-1), false));
        list.add(new Case("longitud cero", header(0), false));
        list.add(new Case("longitud gigante (2 GB) sin datos", header(2_000_000_000), false));

        // Mensaje incompleto y cliente que se va
        byte[] truncated = ByteBuffer.allocate(4 + 10)
                .putInt(100).put("0123456789".getBytes(StandardCharsets.UTF_8)).array();
        list.add(new Case("longitud 100, solo 10 bytes y el cliente se va", truncated, true));

        return list;
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    /** Formato de tu protocolo: 4 bytes de longitud (big-endian) + los bytes. */
    static byte[] frame(byte[] body) {
        return ByteBuffer.allocate(4 + body.length).putInt(body.length).put(body).array();
    }

    static byte[] frame(String json) {
        return frame(json.getBytes(StandardCharsets.UTF_8));
    }

    /** Solo la cabecera de longitud, sin contenido. */
    static byte[] header(int length) {
        return ByteBuffer.allocate(4).putInt(length).array();
    }

    /** Envia bytes crudos por un socket nuevo y mira como reacciona el servidor. */
    static Outcome attack(Case c) {
        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            try {
                out.write(c.bytes());
                out.flush();
            } catch (IOException e) {
                return Outcome.CLOSED;
            }
            if (c.hangUp()) {
                return Outcome.HUNG_UP;
            }
            try {
                int b = socket.getInputStream().read();
                return b == -1 ? Outcome.CLOSED : Outcome.ANSWERED;
            } catch (SocketTimeoutException e) {
                return Outcome.OPEN;
            } catch (IOException e) {
                return Outcome.CLOSED; // connection reset
            }
        } catch (IOException e) {
            return Outcome.UNREACHABLE;
        }
    }

    /** Un cliente normal: envia un paquete valido y espera un eco que contenga "ping". */
    static boolean alive() {
        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(TIMEOUT_MS);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            byte[] body = HEALTH_JSON.getBytes(StandardCharsets.UTF_8);
            out.writeInt(body.length);
            out.write(body);
            out.flush();

            int length = in.readInt();
            if (length < 1 || length > 1_000_000) return false;
            byte[] response = new byte[length];
            in.readFully(response);
            return new String(response, StandardCharsets.UTF_8).contains("ping");
        } catch (IOException e) {
            return false;
        }
    }
}
