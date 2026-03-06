package com.example.tp_camera;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_SUM = 1001;
    public static final String ACTION_CUSTOM_SMS = "com.example.tp_camera.ACTION_CUSTOM_SMS";
    public static final String ACTION_BONJOUR = "com.example.tp_camera.BONJOUR";

    private EditText inputName;
    private EditText inputAge;
    private EditText inputA;
    private EditText inputB;
    private EditText inputUrl;
    private EditText inputSmsNumber;
    private EditText inputSmsBody;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputName = findViewById(R.id.input_name);
        inputAge = findViewById(R.id.input_age);
        inputA = findViewById(R.id.input_a);
        inputB = findViewById(R.id.input_b);
        inputUrl = findViewById(R.id.input_url);
        inputSmsNumber = findViewById(R.id.input_sms_number);
        inputSmsBody = findViewById(R.id.input_sms_body);
        resultText = findViewById(R.id.result_text);

        Button sendPrimitives = findViewById(R.id.btn_send_primitives);
        Button sendArray = findViewById(R.id.btn_send_array);
        Button sendParcelable = findViewById(R.id.btn_send_parcelable);
        Button startForResult = findViewById(R.id.btn_start_for_result);
        Button openWeb = findViewById(R.id.btn_open_web);
        Button composeSms = findViewById(R.id.btn_compose_sms);
        Button customSms = findViewById(R.id.btn_custom_sms);
        Button sendBonjour = findViewById(R.id.btn_send_bonjour);

        sendPrimitives.setOnClickListener(v -> openSecondWithPrimitives());
        sendArray.setOnClickListener(v -> openSecondWithArray());
        sendParcelable.setOnClickListener(v -> openSecondWithParcelable());
        startForResult.setOnClickListener(v -> launchResultActivity());
        openWeb.setOnClickListener(v -> openWebsite());
        composeSms.setOnClickListener(v -> composeSmsIntent());
        customSms.setOnClickListener(v -> sendCustomSmsIntent());
        sendBonjour.setOnClickListener(v -> sendBroadcast(new Intent(ACTION_BONJOUR).setClass(this, BonjourReceiver.class)));
    }

    private void openSecondWithPrimitives() {
        Intent intent = new Intent(this, SecondActivity.class);
        intent.putExtra("mode", "primitives");
        intent.putExtra("name", inputName.getText().toString().trim());
        intent.putExtra("age", parseInt(inputAge.getText().toString(), 0));
        intent.putExtra("isStudent", true);
        intent.putExtra("height", 1.75d);
        startActivity(intent);
    }

    private void openSecondWithArray() {
        Intent intent = new Intent(this, SecondActivity.class);
        intent.putExtra("mode", "array");
        intent.putExtra("names", new String[]{"Alice", "Bob", "Charlie", "Diana"});
        startActivity(intent);
    }

    private void openSecondWithParcelable() {
        Intent intent = new Intent(this, SecondActivity.class);
        intent.putExtra("mode", "parcelable");
        intent.putExtra("contact", new Contact("Bill Gates", "+1 555-0100"));
        startActivity(intent);
    }

    private void launchResultActivity() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("a", parseInt(inputA.getText().toString(), 0));
        intent.putExtra("b", parseInt(inputB.getText().toString(), 0));
        startActivityForResult(intent, REQUEST_SUM);
    }

    private void openWebsite() {
        String url = inputUrl.getText().toString().trim();
        if (url.isEmpty()) {
            url = "https://developer.android.com";
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    private void composeSmsIntent() {
        String number = inputSmsNumber.getText().toString().trim();
        String body = inputSmsBody.getText().toString().trim();
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + number));
        intent.putExtra("sms_body", body);
        startActivity(intent);
    }

    private void sendCustomSmsIntent() {
        String number = inputSmsNumber.getText().toString().trim();
        String body = inputSmsBody.getText().toString().trim();
        Intent intent = new Intent(ACTION_CUSTOM_SMS);
        intent.setData(Uri.parse("smsto:" + number));
        intent.putExtra("sms_body", body);
        startActivity(intent);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SUM && resultCode == RESULT_OK && data != null) {
            int sum = data.getIntExtra("sum", 0);
            resultText.setText(getString(R.string.result_sum_template, sum));
        }
    }
}
