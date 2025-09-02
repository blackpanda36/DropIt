package com.example.dropit;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // links to XML layout


        Button sendBtn = findViewById(R.id.btn_send);
        Button receiveBtn = findViewById(R.id.btn_receive);
        Button setpathBtn = findViewById(R.id.btn_setpath);

        EditText etInput = findViewById(R.id.et_input);


        sendBtn.setOnClickListener(v -> {
            // Open the new SendActivity
            Intent intent = new Intent(MainActivity.this, SendActivity.class);
            startActivity(intent);
        });

        receiveBtn.setOnClickListener(v -> {
            // Open the new SendActivity
            String inputText = etInput.getText().toString();
            Intent intent = new Intent(MainActivity.this, ReceiveActivity.class);
            intent.putExtra("user_input", inputText);
            startActivity(intent);
        });

        setpathBtn.setOnClickListener(v -> {
            // Open the new SendActivity
            Intent intent = new Intent(MainActivity.this, SendActivity.class);
            startActivity(intent);
        });


    }

}
