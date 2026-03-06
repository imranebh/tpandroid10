package com.example.tp_camera;

import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CustomSmsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_sms);

        Uri data = getIntent().getData();
        String body = getIntent().getStringExtra("sms_body");

        TextView output = findViewById(R.id.custom_sms_output);
        output.setText("Custom SMS action handled:\ngetData()=" + data + "\nsms_body=" + body);
    }
}
