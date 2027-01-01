# Library 5.2.1

Made by yasseee (https://github.com/yasseee-dev), 
this is a collection of useful java classes I use
on my projects to simplify things and lower the
amount of boilerplate needed.

## Main features

### `StylizedTerminal`: 
Paired with `Prompt` and `Ansi`, it simplifies 
the job of getting data in and from
the terminal, with methods like `println`, 
`printList`, `ansiBuilder`, `askDoble`...

### `Storage` framework:
This framework is the star of the project, it
makes serializing and deserializing JSON files
easier than ever. Its main features are 
`Repository<T>` (POJO persistence), 
`SecureRepository<T>` (a `Repository` with data
integrity), `EncryptedRepository<T>` (an AES
encrypted `Repository` with custom formatting) and `Repo` (a simplified
version of `Repository` that works like a
`Map<String>`).

### `Connection`:
Paired with `Packet<t>`, `Client`, `Server` and
`ConnectionHandler`, it makes establishing a
connection between two `main` 
methods straightforward.

