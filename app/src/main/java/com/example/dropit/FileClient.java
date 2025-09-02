package com.example.dropit;

import java.io.*;
import java.net.*;

public class FileClient {
    private String serverIP;
    private int port;

    public FileClient(String serverIP, int port) {
        this.serverIP = serverIP;
        this.port = port;
    }

    public void receiveFile(String savePath) {
        try (Socket socket = new Socket(serverIP, port)) {
            System.out.println("Connected to server!");

            InputStream is = socket.getInputStream();
            FileOutputStream fos = new FileOutputStream(savePath);
            BufferedOutputStream bos = new BufferedOutputStream(fos);

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = is.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }

            bos.flush();
            System.out.println("File received successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

