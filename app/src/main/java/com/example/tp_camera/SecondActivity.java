package com.example.tp_camera;

import static android.content.Intent.getIntent;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

public class SecondActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        TextView output = findViewById(R.id.second_output);
        Intent intent = getIntent();
        String mode = intent.getStringExtra("mode");

        if ("array".equals(mode)) {
            String[] names = intent.getStringArrayExtra("names");
            output.setText("String[] extra: " + Arrays.toString(names));
            return;
        }

        if ("parcelable".equals(mode)) {
            Contact contact;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                contact = intent.getParcelableExtra("contact", Contact.class);
            } else {
                contact = intent.getParcelableExtra("contact");
            }
            if (contact != null) {
                output.setText("Parcelable Contact:\nname=" + contact.getName() + "\nphone=" + contact.getPhone());
            }
            return;
        }

        String name = intent.getStringExtra("name");
        int age = intent.getIntExtra("age", 0);
        boolean isStudent = intent.getBooleanExtra("isStudent", false);
        double height = intent.getDoubleExtra("height", 0.0d);
        output.setText(
                "Primitives via putExtra/getIntent:\n"
                        + "name=" + name + "\n"
                        + "age=" + age + "\n"
                        + "isStudent=" + isStudent + "\n"
                        + "height=" + height
        );
    }
}
