# Client-Server File Transfer System

## Overview

A Java-based Client-Server File Transfer System developed using Socket Programming and TCP/IP Networking. The project enables communication between a client and server and provides command-based file management and transfer functionality.

## Technologies Used

- Java
- Socket Programming
- TCP/IP Networking
- Multithreading
- Java I/O
- DataInputStream and DataOutputStream

## Features

- Establishes TCP connection between client and server.
- Supports multiple client connections using multithreading.
- Provides command-based file management.
- Supports file upload and download.
- Displays file information and file size.
- Supports file renaming and deletion.

## Available Commands

| Command | Description |
|---|---|
| LIST | List files on server |
| EXISTS | Check file existence |
| INFO | Display file information |
| SIZE | Display file size |
| GET | Download file |
| PUT | Upload file |
| DELETE | Delete file |
| RENAME | Rename file |
| QUIT | Disconnect from server |

## How to Run

**1. Compile the server**

```bash
javac Server.java
```

**2. Start the server**

```bash
java Server
```

**3. Compile the client in another terminal**

```bash
javac Client.java
```

**4. Start the client**

```bash
java Client
```

The server listens on port 9000, and the client connects using TCP Socket Programming.

## Author

Samiksha Shinde

