package com.example.project2;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OperationActivity extends AppCompatActivity {

    private String domain;
    private int port;
    private Spinner spinnerOp;
    private EditText etNum1, etNum2;
    private TextView tvResult;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_operation);

        domain = getIntent().getStringExtra("domain");
        port = Integer.parseInt(getIntent().getStringExtra("port"));

        spinnerOp = findViewById(R.id.spinnerOp);
        etNum1 = findViewById(R.id.etNum1);
        etNum2 = findViewById(R.id.etNum2);
        tvResult = findViewById(R.id.tvResult);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String op = spinnerOp.getSelectedItem().toString();
            String num1 = etNum1.getText().toString();
            String num2 = etNum2.getText().toString();
            performNetworkOperation(op, num1, num2);
        });
    }

    private void performNetworkOperation(String op, String num1, String num2) {
        executorService.execute(() -> {
            String result;
            try (Socket socket = new Socket(domain, port);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                
                out.println(op);
                out.println(num1);
                out.println(num2);
                
                result = in.readLine();
            } catch (Exception e) {
                result = "Error: " + e.getMessage();
            }

            final String finalResult = result;
            mainThreadHandler.post(() -> tvResult.setText(finalResult));
        });
    }
}
