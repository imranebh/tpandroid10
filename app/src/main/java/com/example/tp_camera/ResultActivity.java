package com.example.tp_camera;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int a = getIntent().getIntExtra("a", 0);
        int b = getIntent().getIntExtra("b", 0);
        int sum = a + b;

        TextView values = findViewById(R.id.result_values);
        values.setText(getString(R.string.result_values_template, a, b, sum));

        Button sendBack = findViewById(R.id.btn_send_back_result);
        sendBack.setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra("sum", sum);
            setResult(RESULT_OK, data);
            finish();
        });
    }
}
