package com.example.dropit;

import java.io.*;
import java.net.*;
public class FileServer {
    private int port;
    public long totalSend=0;
    public long totalSize = SendActivity.fileSize;
    public static int percent;

    public FileServer(int port) {
        this.port = port;
    }

    // ✅ Send file with InputStream (parameter type is InputStream)
    public void sendFile(InputStream inputStream) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server waiting for connection on port " + port);

            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            OutputStream os = socket.getOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;

            // Copy from input stream to socket output stream
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
                totalSend = totalSend+bytesRead;
                if (totalSize > 0) {
                    percent = (int) ((totalSend * 100) / totalSize);
                } else {
                    percent = 0; // or handle error
                }
            }

            os.flush();
            os.close();
            socket.close();
            inputStream.close();

            System.out.println("File sent successfully!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public boolean isSending(){
        if(percent>100&&percent<=0){
            return false;
        }
        else{
            return false;
        }
    }
}
