package com.example.tp_camera;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Chap2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chap2);

        TextView xmlText = findViewById(R.id.xml_text);
        Button xmlButton = findViewById(R.id.xml_button);

        xmlText.setText(R.string.hello);
        xmlButton.setText(getResources().getString(R.string.hello_button));

        LinearLayout root = findViewById(R.id.main);

        LinearLayout dynamicLayout = new LinearLayout(this);
        dynamicLayout.setOrientation(LinearLayout.HORIZONTAL);
        dynamicLayout.setGravity(Gravity.CENTER);

        TextView dynamicText = new TextView(this);
        dynamicText.setText(getResources().getString(R.string.dynamic_label));

        Drawable icon = getResources().getDrawable(R.drawable.ic_launcher_foreground, getTheme());
        dynamicText.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null);

        dynamicLayout.addView(dynamicText);
        root.addView(dynamicLayout);
    }
}
