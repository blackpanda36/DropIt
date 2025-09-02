package com.example.dropit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SetPathActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_PATH = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_set_path);

        // Open file manager directly when activity starts
        openFolderPicker();
    }

    private void openFolderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
//                Intent.FLAG_PERSISTABLE_URI_PERMISSION |
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_CODE_PICK_PATH);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_PICK_PATH && resultCode == RESULT_OK) {
            if (data != null) {
                Uri uri = data.getData();

                // Persist permission so app can access folder later
                final int takeFlags = (data.getFlags() &
                        (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
                getContentResolver().takePersistableUriPermission(uri, takeFlags);

                // Return selected path to previous activity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("selectedPath", uri.toString());
                setResult(RESULT_OK, resultIntent);

                Toast.makeText(this, "Path Selected: " + uri.toString(), Toast.LENGTH_SHORT).show();

                finish(); // Close SetPathActivity
            }
        } else {
            Toast.makeText(this, "No path selected", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
