package com.example.project2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etDomain = findViewById(R.id.etDomain);
        EditText etPort = findViewById(R.id.etPort);
        Button btnConnect = findViewById(R.id.btnConnect);

        btnConnect.setOnClickListener(v -> {
            String domain = etDomain.getText().toString();
            String port = etPort.getText().toString();

            if (!domain.isEmpty() && !port.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, OperationActivity.class);
                intent.putExtra("domain", domain);
                intent.putExtra("port", port);
                startActivity(intent);
            }
        });
    }
}
