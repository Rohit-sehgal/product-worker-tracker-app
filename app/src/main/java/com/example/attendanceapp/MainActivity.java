package com.example.attendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnManage).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ManagePeopleActivity.class)));

        findViewById(R.id.btnAttendance).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AttendanceActivity.class)));

        findViewById(R.id.btnSummary).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SummaryActivity.class)));

        findViewById(R.id.btnMonthly).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MonthlyReportActivity.class)));
    }
}
