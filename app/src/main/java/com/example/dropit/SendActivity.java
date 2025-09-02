package com.example.dropit;
import java.io.ByteArrayInputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;

import java.io.InputStream;
import android.provider.OpenableColumns;
import android.database.Cursor;

public class SendActivity extends AppCompatActivity {

    // ✅ Declare the file picker launcher
    private ActivityResultLauncher<String> pickFileLauncher;
    private static InputStream fileLocation;
    private TextView testField;
    private String fileName;
    public static long fileSize;
    private String[] sizeAndName = new String[2];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send);
        testField = findViewById(R.id.numberDisplay);
        // ✅ Initialize launcher
        pickFileLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
//                        fileName = getFileName(uri);
//                        fileSize = getFileSize(uri);
//                        sizeAndName[0] = fileName;
//                        sizeAndName[1] = fileSize+"";
                        Log.d("SendActivity", "File URI: " + uri.toString());
                        try {
                            InputStream inputStream = getContentResolver().openInputStream(uri);
                            fileLocation = inputStream;

                            // TODO: send file using this InputStream
                            // sendFileToServer(inputStream);
                            String serverId = getLocalIpAddress(this);
//                            Log.e("MyTag", serverId);
//                            Toast.makeText(this,serverId, Toast.LENGTH_SHORT).show();

//                            String lastFour = serverId.substring(serverId.length() - 4);
                            if(serverId==null) {
                                testField.setText("ih");
                            }else{
                                testField.setText(serverId);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.e("SendActivity", "Error reading file", e);
                        }
                    }

                });

        // ✅ Launch the file picker immediately
        pickFileLauncher.launch("*/*"); // allow all file types

        String combinedSizeAndName = String.join(",",sizeAndName);
//        byte[] bytesSizeAndName = combinedSizeAndName.getBytes(StandardCharsets.UTF_8);
//        Thread t2 = new Thread(() -> {
//            try{
//                InputStream fileStream =new ByteArrayInputStream(bytesSizeAndName);
//                FileServer server = new FileServer(5000); // choose a free port
//                server.sendFile(fileStream);
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        });
//        t2.start();
//        try {
//            t2.join();
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }

        //creating server

        FileServer server = new FileServer(5000); // choose a free port
        Thread t1 = new Thread(() -> {
            try {
                InputStream fileStream = SendActivity.getFile(); // returns InputStream
                while (fileStream==null) {
                    try {
                        Thread.sleep(100); // wait a bit, avoid CPU 100%
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                server.sendFile(fileStream);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        t1.start();

        ProgressBar circularProgress = findViewById(R.id.sendcircularProgress);
        if(server.isSending()==true){
            Toast.makeText(this, "Sending", Toast.LENGTH_SHORT).show();
        }
        else{
            Toast.makeText(this, "Not Sending", Toast.LENGTH_SHORT).show();
        }
        Toast.makeText(this, "total size ="+fileSize, Toast.LENGTH_SHORT).show();
        Toast.makeText(this, "file name ="+fileName , Toast.LENGTH_SHORT).show();
        Thread t3 = new Thread(() ->{
            while (server.isSending()) {
                int percent = server.percent;
                runOnUiThread(() -> circularProgress.setProgress(percent));

                try { Thread.sleep(500); } catch (InterruptedException e) {}
            }
        });

        t3.start();


    }
    public static InputStream getFile(){
        return fileLocation;
    }

    public static String getLocalIpAddress(AppCompatActivity activity) {
        try {
            WifiManager wm = (WifiManager) activity.getApplicationContext().getSystemService(WIFI_SERVICE);
            if (wm != null) {
                int ipInt = wm.getConnectionInfo().getIpAddress();
                if (ipInt != 0) {
                    return Formatter.formatIpAddress(ipInt); // returns something like 192.168.43.1
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    //Return fileName using uri
    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    result = cursor.getString(nameIndex);
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment(); // fallback if DISPLAY_NAME not found
        }
        return result;
    }


    // Return file size using uri
    private long getFileSize(Uri uri) {
        long size = -1;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                    size = cursor.getLong(sizeIndex);
                }
            }
        }
        return size;
    }

}

