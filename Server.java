import java.io.*;
import java.net.*;
import java.util.*;

class Server
{
    public static void main(String A[])
    {
        try
        {
            ServerSocket serversocket = new ServerSocket(9000);

            File serverFolder = new File("ServerFiles");

            if(!serverFolder.exists())
            {
                serverFolder.mkdir();
            }

            System.out.println("--------------------------------");
            System.out.println("--- Server Started ---");
            System.out.println("--------------------------------");

            while(true)
            {
                System.out.println("Server is waiting for client request");

                Socket clientsocket = serversocket.accept();

                System.out.println("Client connected Successfully");

                
                Thread t = new Thread(() -> HandleClientRequest(clientsocket));

                t.start();
            }
        }
        catch(Exception e)
        {
            System.out.println("Exception Occurred : " + e);
        }
    }

    public static void HandleClientRequest(Socket socket)
    {
        try
        {
            DataInputStream dis =
                new DataInputStream(socket.getInputStream());

            DataOutputStream dos =
                new DataOutputStream(socket.getOutputStream());

            File serverFolder = new File("ServerFiles");

            dos.writeUTF("Connected to Server");

            while(true)
            {
                String command = dis.readUTF();

                String parts[] = command.trim().split("\\s+");

                String operation = parts[0].toUpperCase();

                if(operation.equals("LIST"))
                {
                    File files[] = serverFolder.listFiles();

                    StringBuilder result = new StringBuilder();

                    if(files != null)
                    {
                        for(File f : files)
                        {
                            if(f.isFile())
                            {
                                result.append(f.getName()).append("\n");
                            }
                        }
                    }

                    if(result.length() == 0)
                    {
                        dos.writeUTF("No files available on server");
                    }
                    else
                    {
                        dos.writeUTF(result.toString());
                    }
                }
                else if(operation.equals("EXISTS"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Invalid command");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f != null && f.isFile())
                    {
                        dos.writeUTF("File exists on server");
                    }
                    else
                    {
                        dos.writeUTF("File does not exist on server");
                    }
                }
                else if(operation.equals("INFO"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Invalid command");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f != null && f.isFile())
                    {
                        String info = "File Name : " + f.getName()
                                    + "\nFile Size : " + f.length() + " bytes"
                                    + "\nLast Modified : "
                                    + new Date(f.lastModified());

                        dos.writeUTF(info);
                    }
                    else
                    {
                        dos.writeUTF("File not found on server");
                    }
                }
                else if(operation.equals("SIZE"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Invalid command");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f != null && f.isFile())
                    {
                        dos.writeUTF("File Size : " + f.length() + " bytes");
                    }
                    else
                    {
                        dos.writeUTF("File not found on server");
                    }
                }
                else if(operation.equals("GET"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("FILE_NOT_FOUND");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f == null || !f.isFile())
                    {
                        dos.writeUTF("FILE_NOT_FOUND");
                        continue;
                    }

                    dos.writeUTF("OK");

                    long filesize = f.length();

                    dos.writeLong(filesize);

                    FileInputStream fis = new FileInputStream(f);

                    byte buffer[] = new byte[1024];

                    int bytesread;

                    while((bytesread = fis.read(buffer)) != -1)
                    {
                        dos.write(buffer, 0, bytesread);
                    }

                    dos.flush();

                    fis.close();

                    System.out.println("File sent : " + f.getName());
                }
                else if(operation.equals("PUT"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("INVALID_COMMAND");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f == null)
                    {
                        dos.writeUTF("INVALID_FILENAME");
                        continue;
                    }

                    if(f.exists())
                    {
                        dos.writeUTF("FILE_ALREADY_EXISTS");
                        continue;
                    }

                    dos.writeUTF("READY");

                    long filesize = dis.readLong();

                    if(filesize < 0)
                    {
                        dos.writeUTF("UPLOAD_FAILED");
                        continue;
                    }

                    FileOutputStream fos = new FileOutputStream(f);

                    byte buffer[] = new byte[1024];

                    long received = 0;

                    while(received < filesize)
                    {
                        int toread = (int)Math.min(
                            buffer.length,
                            filesize - received
                        );

                        int bytesread = dis.read(buffer, 0, toread);

                        if(bytesread == -1)
                        {
                            break;
                        }

                        fos.write(buffer, 0, bytesread);

                        received = received + bytesread;
                    }

                    fos.close();

                    if(received == filesize)
                    {
                        dos.writeUTF("UPLOAD_SUCCESS");

                        System.out.println("File received : " + f.getName());
                    }
                    else
                    {
                        f.delete();

                        dos.writeUTF("UPLOAD_FAILED");
                    }
                }
                else if(operation.equals("DELETE"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Invalid command");
                        continue;
                    }

                    File f = getSafeFile(serverFolder, parts[1]);

                    if(f != null && f.isFile() && f.delete())
                    {
                        dos.writeUTF("File deleted successfully");
                    }
                    else
                    {
                        dos.writeUTF("File could not be deleted");
                    }
                }
                else if(operation.equals("RENAME"))
                {
                    if(parts.length != 3)
                    {
                        dos.writeUTF("Invalid command");
                        continue;
                    }

                    File oldFile = getSafeFile(serverFolder, parts[1]);

                    File newFile = getSafeFile(serverFolder, parts[2]);

                    if(oldFile == null || newFile == null)
                    {
                        dos.writeUTF("Invalid file name");
                    }
                    else if(!oldFile.isFile())
                    {
                        dos.writeUTF("Old file not found");
                    }
                    else if(newFile.exists())
                    {
                        dos.writeUTF("New file name already exists");
                    }
                    else if(oldFile.renameTo(newFile))
                    {
                        dos.writeUTF("File renamed successfully");
                    }
                    else
                    {
                        dos.writeUTF("File rename failed");
                    }
                }
                else if(operation.equals("QUIT"))
                {
                    dos.writeUTF("Client disconnected successfully");

                    System.out.println("Client disconnected");

                    break;
                }
                else
                {
                    dos.writeUTF("Invalid command");
                }
            }

            dis.close();
            dos.close();
            socket.close();
        }
        catch(Exception e)
        {
            System.out.println("Client Handler Exception : " + e);
        }
    }

    
    public static File getSafeFile(File folder, String filename)
    {
        if(filename.equals(".") || filename.equals("..")
            || filename.contains("/") || filename.contains("\\"))
        {
            return null;
        }

        File f = new File(folder, filename);

        try
        {
            if(!f.getCanonicalFile().getParentFile()
                .equals(folder.getCanonicalFile()))
            {
                return null;
            }
        }
        catch(Exception e)
        {
            return null;
        }

        return f;
    }
}