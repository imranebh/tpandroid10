package com.example.tp_camera;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.Chronometer;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class Chap3Activity extends AppCompatActivity {

    private int progressValue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chap3);

        TextClock textClock = findViewById(R.id.text_clock);
        textClock.setFormat12Hour("hh:mm a");
        textClock.setFormat24Hour("HH:mm");

        Button alertButton = findViewById(R.id.btn_alert_dialog);
        alertButton.setOnClickListener(v -> showAlertDialog());

        Button listDialogButton = findViewById(R.id.btn_list_dialog);
        listDialogButton.setOnClickListener(v -> showListDialog());

        CalendarView calendarView = findViewById(R.id.calendar_view);
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String message = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    dayOfMonth
            );
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });

        Calendar calendar = Calendar.getInstance();
        calendar.set(2024, Calendar.JANUARY, 15);
        calendarView.setDate(calendar.getTimeInMillis(), false, true);

        TextView datePickerText = findViewById(R.id.date_picker_text);
        DatePicker datePicker = findViewById(R.id.date_picker);
        datePicker.init(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH),
                (view, year, monthOfYear, dayOfMonth) -> {
                    String value = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            monthOfYear + 1,
                            dayOfMonth
                    );
                    datePickerText.setText(value);
                }
        );

        TimePicker timePicker = findViewById(R.id.time_picker);
        timePicker.setIs24HourView(true);
        TextView timePickerText = findViewById(R.id.time_picker_text);
        timePicker.setOnTimeChangedListener((view, hourOfDay, minute) -> {
            String value = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
            timePickerText.setText(value);
        });

        EditText dateDialogEdit = findViewById(R.id.date_dialog_edit);
        Button openDateDialog = findViewById(R.id.btn_date_dialog);
        openDateDialog.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String value = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                year,
                                month + 1,
                                dayOfMonth
                        );
                        dateDialogEdit.setText(value);
                    },
                    now.get(Calendar.YEAR),
                    now.get(Calendar.MONTH),
                    now.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        ProgressBar progressBar = findViewById(R.id.progress_bar);
        progressBar.setMax(100);
        progressBar.setProgress(progressValue);

        Button incProgress = findViewById(R.id.btn_progress_inc);
        incProgress.setOnClickListener(v -> {
            progressValue = Math.min(100, progressValue + 10);
            progressBar.setProgress(progressValue);
        });

        Button decProgress = findViewById(R.id.btn_progress_dec);
        decProgress.setOnClickListener(v -> {
            progressValue = Math.max(0, progressValue - 10);
            progressBar.setProgress(progressValue);
        });

        SeekBar seekBar = findViewById(R.id.seek_bar);
        TextView seekBarText = findViewById(R.id.seek_bar_text);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                seekBarText.setText(String.valueOf(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        RatingBar ratingBar = findViewById(R.id.rating_bar);
        TextView ratingText = findViewById(R.id.rating_text);
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) ->
                ratingText.setText(String.format(Locale.US, "%.1f", rating)));

        Chronometer chronometer = findViewById(R.id.chronometer);
        chronometer.setBase(SystemClock.elapsedRealtime());
        chronometer.start();
        chronometer.setOnChronometerTickListener(ch -> {
            long elapsedSeconds = (SystemClock.elapsedRealtime() - ch.getBase()) / 1000;
            Toast.makeText(this, "Chronometer: " + elapsedSeconds + "s", Toast.LENGTH_SHORT).show();
        });
    }

    private void showAlertDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(R.string.dialog_message)
                .setPositiveButton(R.string.dialog_positive, (dialog, which) ->
                        Toast.makeText(this, R.string.dialog_positive, Toast.LENGTH_SHORT).show())
                .setNegativeButton(R.string.dialog_negative, (dialog, which) -> {
                    Toast.makeText(this, R.string.dialog_negative, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNeutralButton(R.string.dialog_neutral, (dialog, which) ->
                        Toast.makeText(this, R.string.dialog_neutral, Toast.LENGTH_SHORT).show())
                .show();
    }

    private void showListDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.list_dialog_title)
                .setItems(R.array.dialog_items, (dialog, which) -> {
                    String[] items = getResources().getStringArray(R.array.dialog_items);
                    String message = "Selected index " + which + ": " + items[which];
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
