import java.io.*;
import java.net.*;
import java.util.*;

class Client
{
    public static void main(String A[])
    {
        Scanner sobj = new Scanner(System.in);

        try
        {
            System.out.println("-------------------------------------");
            System.out.println("----- Client Started -----");
            System.out.println("-------------------------------------");

            Socket socket = new Socket("127.0.0.1", 9000);

            System.out.println("Connection with Server is successful");

            DataInputStream dis =
                new DataInputStream(socket.getInputStream());

            DataOutputStream dos =
                new DataOutputStream(socket.getOutputStream());

            System.out.println(dis.readUTF());

            while(true)
            {
                System.out.println("-------------------------------------");
                System.out.println("FTP Commands");
                System.out.println("-------------------------------------");

                System.out.println("LIST");
                System.out.println("EXISTS <FileName>");
                System.out.println("INFO <FileName>");
                System.out.println("SIZE <FileName>");
                System.out.println("GET <FileName>");
                System.out.println("PUT <FileName>");
                System.out.println("DELETE <FileName>");
                System.out.println("RENAME <OldFileName> <NewFileName>");
                System.out.println("QUIT");

                System.out.println("-------------------------------------");

                System.out.print("Enter command : ");

                String command = sobj.nextLine().trim();

                if(command.isEmpty())
                {
                    continue;
                }

                String parts[] = command.split("\\s+");

                String operation = parts[0].toUpperCase();

                if(operation.equals("GET"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : GET <FileName>");
                        continue;
                    }

                    dos.writeUTF("GET " + parts[1]);

                    String response = dis.readUTF();

                    if(response.equals("FILE_NOT_FOUND"))
                    {
                        System.out.println("File not found on server");
                        continue;
                    }

                    if(!response.equals("OK"))
                    {
                        System.out.println(response);
                        continue;
                    }

                    long filesize = dis.readLong();

                    System.out.println("File size is : " + filesize);

                    String newFileName = "Download_" + parts[1];

                    FileOutputStream fos =
                        new FileOutputStream(newFileName);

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
                        System.out.println("Download completed successfully");

                        System.out.println("Downloaded file : " + newFileName);
                    }
                    else
                    {
                        new File(newFileName).delete();

                        System.out.println("Download failed");
                    }
                }
                else if(operation.equals("PUT"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : PUT <FileName>");
                        continue;
                    }

                    File f = new File(parts[1]);

                    if(!f.isFile())
                    {
                        System.out.println("File not found on client");
                        continue;
                    }

                    dos.writeUTF("PUT " + f.getName());

                    String response = dis.readUTF();

                    if(!response.equals("READY"))
                    {
                        System.out.println(response);
                        continue;
                    }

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

                    String result = dis.readUTF();

                    if(result.equals("UPLOAD_SUCCESS"))
                    {
                        System.out.println("Upload completed successfully");
                    }
                    else
                    {
                        System.out.println("Upload failed");
                    }
                }
                else if(operation.equals("INFO"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : INFO <FileName>");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println("-------------------------------------");
                    System.out.println("File information : ");
                    System.out.println(response);
                    System.out.println("-------------------------------------");
                }
                else if(operation.equals("SIZE"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : SIZE <FileName>");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);
                }
                else if(operation.equals("EXISTS"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : EXISTS <FileName>");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);
                }
                else if(operation.equals("RENAME"))
                {
                    if(parts.length != 3)
                    {
                        System.out.println(
                            "Usage : RENAME <OldFileName> <NewFileName>"
                        );

                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);
                }
                else if(operation.equals("DELETE"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : DELETE <FileName>");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);
                }
                else if(operation.equals("LIST"))
                {
                    if(parts.length != 1)
                    {
                        System.out.println("Usage : LIST");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println("-------------------------------------");
                    System.out.println("Files present on server are : ");
                    System.out.println(response);
                    System.out.println("-------------------------------------");
                }
                else if(operation.equals("QUIT"))
                {
                    if(parts.length != 1)
                    {
                        System.out.println("Usage : QUIT");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);

                    break;
                }
                else
                {
                    System.out.println("There is no such command");
                }
            }

            socket.close();
            sobj.close();

            System.out.println("Client closed successfully");
        }
        catch(Exception e)
        {
            System.out.println("Exception Occurred : " + e);
        }
    }
}