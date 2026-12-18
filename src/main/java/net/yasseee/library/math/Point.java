package net.yasseee.library.math;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Point implements Operable<Point> {

    private double x;
    private double y;
    private double z;
    private boolean is3d = false;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }
    public Point(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.is3d = true;
    }
    public static Point of(Double x, Double y, @Nullable Double z) {
        if(z == null) {
            return new Point(x, y);
        } else {
            return new Point(x, y, z);
        }
    }
    public static Point of(List<Double> coordinates) {
        switch(coordinates.size()) {
            case 2 -> {
                return new Point(
                        coordinates.get(0),
                        coordinates.get(1)
                        );
            }
            case 3 -> {
                return new Point(
                        coordinates.get(0),
                        coordinates.get(1),
                        coordinates.get(2)
                );
            }
            default -> {
                throw new IllegalArgumentException("Invalid coordinates size " + coordinates.size());
            }
        }
    }

    public Point convert(boolean is3d) {
        if(this.is3d) {
            return new Point(x, y, z);
        } else {
            return new Point(x, y);
        }
    }

    public static double distance(Point a, Point b) {
        double xa = a.x; double ya = a.y; double za = a.z;
        double xb = b.x; double yb = b.y; double zb = b.z;
        if(a.is3d == b.is3d) {
            double x = (xb - xa) * (xb - xa);
            double y = (yb - ya) * (yb - ya);
            double z = (zb - za) * (zb - za);
            return Math.sqrt(x + y + z);
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }

    // region ADD

    public static Point add(Point a, Point b) {
        double xa = a.x; double ya = a.y; double za = a.z;
        double xb = b.x; double yb = b.y; double zb = b.z;
        if(a.is3d == b.is3d) {
            if(a.is3d) {
                return new Point(xa + xb, ya + yb, za + zb);
            } else {
                return new Point(xa + xb, ya + yb);
            }
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }
    @Override
    public Point add(Point other) {
        double xo = other.x; double yo = other.y; double zo = other.z;
        if(is3d == other.is3d) {
            return new Point(
                    this.x + other.x,
                    this.y + other.y,
                    this.z + other.z
            );
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }

    // endregion

    // region SUB

    public static Point sub(Point a, Point b) {
        double xa = a.x; double ya = a.y; double za = a.z;
        double xb = b.x; double yb = b.y; double zb = b.z;
        if(a.is3d == b.is3d) {
            if(a.is3d) {
                return new Point(xa - xb, ya - yb, za - zb);
            } else {
                return new Point(xa - xb, ya - yb);
            }
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }
    @Override
    public Point sub(Point other) {
        if(is3d == other.is3d) {
            return new Point(
                    this.x - other.x,
                    this.y - other.y,
                    this.z - other.z
            );
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }

    // endregion

    @Override
    public Point mul(Point other) {
        if(this.is3d == other.is3d) {
            return new Point(
                    this.x * other.x,
                    this.y * other.y,
                    this.z * other.z
            );
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }

    @Override
    public Point div(Point other) {
        if(this.is3d == other.is3d) {
            return new Point(
                    this.x / other.x,
                    this.y / other.y,
                    this.z / other.z
            );
        } else {
            throw new IllegalArgumentException("Points axis don't match");
        }
    }

    public void scale(double scale) {
        x = x * scale;
        y = y * scale;
        z = z * scale;
    }

    public double magnitude() {
        double xx = x * x;
        double yy = y * y;
        double zz = z * z;
        return Math.sqrt(xx + yy + zz);
    }

    @Override
    public String toString() {
        if(is3d) {
            return "(" + x + ", " + y + ", " + z + ")";
        } else {
            return "(" + x + ", " + y + ")";
        }
    }

}
