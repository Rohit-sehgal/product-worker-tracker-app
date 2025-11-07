package com.example.attendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AttendanceActivity extends AppCompatActivity {

    Storage storage;
    List<PersonModel> people;
    AttendanceAdapter adapter;
    TextView tvDate;
    String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        storage = new Storage(this);
        people = storage.loadPeople();
        if(people.isEmpty()){
            // default sample people
            people = new ArrayList<>();
            people.add(new PersonModel(System.currentTimeMillis(), "Raju", "WORKER"));
            people.add(new PersonModel(System.currentTimeMillis()+1, "Shyam", "WORKER"));
            people.add(new PersonModel(System.currentTimeMillis()+2, "Mohan", "MILKMAN"));
            people.add(new PersonModel(System.currentTimeMillis()+3, "Hari", "MILKMAN"));
        }

        tvDate = findViewById(R.id.tvDate);
        Button btnPick = findViewById(R.id.btnPickDate);
        currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        tvDate.setText(currentDate);

        btnPick.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(AttendanceActivity.this,
                (view, year, month, dayOfMonth) -> {
                    // month is 0-based
                    LocalDate d = LocalDate.of(year, month+1, dayOfMonth);
                    currentDate = d.format(DateTimeFormatter.ISO_DATE);
                    tvDate.setText(currentDate);
                    loadForDate(currentDate);
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        // initial load for today
        loadForDate(currentDate);

        Button btn = findViewById(R.id.btnSave);
        btn.setOnClickListener(v -> {
            adapter.commitEdits();
            // ensure absent milkmen have milkQty = "0"
            for(PersonModel p : people){
                if(!p.present && "MILKMAN".equals(p.role)) p.milkQty = "0";
            }
            storage.saveAttendanceForDate(currentDate, people);
            Toast.makeText(this, "Attendance saved for " + currentDate, Toast.LENGTH_SHORT).show();
        });
    }

    private void loadForDate(String date){
        List<PersonModel> saved = storage.loadAttendanceForDate(date);
        if(saved != null){
            people = saved;
        } else {
            List<PersonModel> base = storage.loadPeople();
            if(!base.isEmpty()){
                people = new ArrayList<>();
                for(PersonModel p : base){
                    PersonModel copy = new PersonModel(p.id, p.name, p.role);
                    people.add(copy);
                }
            }
        }
        adapter = new AttendanceAdapter(people);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }
}
