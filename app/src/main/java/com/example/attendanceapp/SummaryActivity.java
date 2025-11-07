package com.example.attendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;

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
                    LocalDate d = LocalDate.of(year, month+1, dayOfMonth);
                    String date = d.format(DateTimeFormatter.ISO_DATE);
                    tvDate.setText(date);
                    loadSummary(date);
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        loadSummary(today);
    }

    private void loadSummary(String date){
        Storage storage = new Storage(this);
        List<PersonModel> list = storage.loadAttendanceForDate(date);
        int present = 0; float milkTotal = 0f; float workerTotal = 0f;
        if(list != null){
            for(PersonModel p : list){
                if(p.present) present++;
                try{
                    if(p.role.equalsIgnoreCase("milkman")) {
                        milkTotal += Float.parseFloat(p.milkQty.isEmpty() ? "0" : p.milkQty);
                    }else {
                        workerTotal += Float.parseFloat(p.milkQty.isEmpty() ? "0" : p.milkQty);
                    }
                } catch(Exception e){}
            }
        }
        txtWorkers.setText("Total workers Present on " + date + ": " + workerTotal);
        txtMilk.setText("Total Milk: " + milkTotal + " L");
    }
}
