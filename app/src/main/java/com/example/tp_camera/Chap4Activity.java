package com.example.tp_camera;

import android.app.ListActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Chap4Activity extends ListActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chap4);

        String[] firstNames = getResources().getStringArray(R.array.first_names);
        setListAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, firstNames));

        ListView classicList = findViewById(R.id.classic_list);
        String[] classicNames = getResources().getStringArray(R.array.classic_names);
        ArrayAdapter<String> classicAdapter = new ArrayAdapter<>(
                this,
                R.layout.layout1,
                R.id.layout1_text,
                classicNames
        );
        classicList.setAdapter(classicAdapter);

        GridView namesGrid = findViewById(R.id.names_grid);
        String[] gridNames = getResources().getStringArray(R.array.grid_names);
        ArrayAdapter<String> gridAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_multiple_choice,
                android.R.id.text1,
                gridNames
        );
        namesGrid.setAdapter(gridAdapter);
        namesGrid.setChoiceMode(GridView.CHOICE_MODE_MULTIPLE);

        ListView contactList = findViewById(R.id.contact_list);
        List<HashMap<String, String>> contactData = new ArrayList<>();
        addContact(contactData, "Bill Gates", "+1 555-0100", String.valueOf(R.drawable.ic_launcher_foreground));
        addContact(contactData, "Niels Bohr", "+45 555-0192", String.valueOf(R.drawable.ic_launcher_foreground));
        addContact(contactData, "Ada Lovelace", "+44 555-0110", String.valueOf(R.drawable.ic_launcher_foreground));

        String[] from = {"name", "phone", "icon"};
        int[] to = {R.id.contact_name, R.id.contact_phone, R.id.contact_icon};
        SimpleAdapter contactAdapter = new SimpleAdapter(
                this,
                contactData,
                R.layout.row_contact,
                from,
                to
        );
        contactAdapter.setViewBinder((view, data, textRepresentation) -> bindImage(view, data));
        contactList.setAdapter(contactAdapter);
    }

    private void addContact(List<HashMap<String, String>> data, String name, String phone, String icon) {
        HashMap<String, String> row = new HashMap<>();
        row.put("name", name);
        row.put("phone", phone);
        row.put("icon", icon);
        data.add(row);
    }

    private boolean bindImage(View view, Object data) {
        if (view.getId() != R.id.contact_icon) {
            return false;
        }
        ImageView iconView = (ImageView) view;
        iconView.setImageResource(Integer.parseInt(String.valueOf(data)));
        return true;
    }
}
