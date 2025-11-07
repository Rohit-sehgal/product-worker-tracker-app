package com.example.attendanceapp;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {
    TextView tvDate, txtWorkers, txtMilk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        tvDate = findViewById(R.id.tvDate);
        txtWorkers = findViewById(R.id.txtWorkers);
        txtMilk = findViewById(R.id.txtMilk);

        Button btnPick = findViewById(R.id.btnPickDate);
        Calendar c = Calendar.getInstance();
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        tvDate.setText(today);

        btnPick.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(SummaryActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        LocalDate d = LocalDate.of(year, month + 1, dayOfMonth);
                        String date = d.format(DateTimeFormatter.ISO_DATE);
                        tvDate.setText(date);
                        loadSummary(date);
                    }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        loadSummary(today);
    }

    private void loadSummary(String date) {
        Storage storage = new Storage(this);
        List<PersonModel> list = storage.loadAttendanceForDate(date);
        StringBuilder productBuilder = new StringBuilder();
        StringBuilder workerBuilder = new StringBuilder();
        if (list != null) {
            for (PersonModel p : list) {
                try {
                    if (p.role.equalsIgnoreCase("product")) {
                        productBuilder.append(String.format("Total %s Quantity :  %s", p.name, Float.parseFloat(p.milkQty.isEmpty() ? "0" : p.milkQty)));
                        productBuilder.append("\n");
                    }else {
                        workerBuilder.append("\n");
                        workerBuilder.append(String.format("%s Present :  %s day", p.name, Float.parseFloat(p.milkQty.isEmpty() ? "0" : p.milkQty)));
                        workerBuilder.append("\n");
                    }
                } catch (Exception e) {
                }
            }
        }
        txtWorkers.setText(workerBuilder);
        txtMilk.setText(productBuilder);
    }
}
