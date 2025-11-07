package com.example.attendanceapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MonthlyReportActivity extends AppCompatActivity {

    TextView tvMonth;
    RecyclerView rv;
    Storage storage;
    List<PersonModel> people;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_report);

        storage = new Storage(this);
        people = storage.loadPeople();
        if (people.isEmpty()) {
            // fallback sample people
            people = new ArrayList<>();
            people.add(new PersonModel(System.currentTimeMillis(), "Raju", "WORKER","0.0"));
        }

        tvMonth = findViewById(R.id.tvMonth);
        rv = findViewById(R.id.rvMonthly);

        Button btnPick = findViewById(R.id.btnPickMonth);
        btnPick.setOnClickListener(v -> showMonthPicker());
        // default month = current
        YearMonth ym = YearMonth.now();
        tvMonth.setText(ym.getMonth().toString() + " " + ym.getYear());
        computeAndShow(ym.getYear(), ym.getMonthValue());
    }

    private void showMonthPicker() {
        final NumberPicker npMonth = new NumberPicker(this);
        npMonth.setMinValue(1);
        npMonth.setMaxValue(12);
        npMonth.setValue(LocalDate.now().getMonthValue());

        final NumberPicker npYear = new NumberPicker(this);
        npYear.setMinValue(2000);
        npYear.setMaxValue(2100);
        npYear.setValue(LocalDate.now().getYear());

        LinearLayoutCompat ll = new LinearLayoutCompat(this);
        ll.setOrientation(LinearLayoutCompat.HORIZONTAL);
        ll.addView(npMonth);
        ll.addView(npYear);

        new AlertDialog.Builder(this)
                .setTitle("Select Month & Year")
                .setView(ll)
                .setPositiveButton("OK", (d, w) -> {
                    int month = npMonth.getValue();
                    int year = npYear.getValue();
                    tvMonth.setText(java.time.Month.of(month).toString() + " " + year);
                    computeAndShow(year, month);
                }).setNegativeButton("Cancel", null).show();
    }

    private void computeAndShow(int year, int month) {
        // create map of personId -> totals
        List<MonthlyRow> rows = new ArrayList<>();
        for (PersonModel p : people) {
            rows.add(new MonthlyRow(p.id, p.name, p.role));
        }

        YearMonth ym = YearMonth.of(year, month);
        DateTimeFormatter fmt = DateTimeFormatter.ISO_DATE;
        int days = ym.lengthOfMonth();
        for (int d = 1; d <= days; d++) {
            String date = ym.atDay(d).format(fmt);
            List<PersonModel> day = storage.loadAttendanceForDate(date);
            if (day == null) continue;
            for (PersonModel pDay : day) {
                for (MonthlyRow r : rows) {
                    if (r.id == pDay.id) {
                        if (pDay.present) r.presentDays++;
                        try {
                            r.workDaysTotal += Float.parseFloat(pDay.milkQty.isEmpty() ? "0" : pDay.milkQty);
                        } catch (Exception e) {
                        }
                    }
                }
            }
        }

        MonthlyAdapter ma = new MonthlyAdapter(rows);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(ma);
    }

    static class MonthlyRow {
        long id;
        String name;
        String role;
        int presentDays;
        float milkTotal;
        float workDaysTotal;

        MonthlyRow(long id, String name, String role) {
            this.id = id;
            this.name = name;
            this.role = role;
            this.presentDays = 0;
            this.milkTotal = 0f;
            this.workDaysTotal = 0f;
        }
    }

    static class MonthlyAdapter extends RecyclerView.Adapter<MonthlyAdapter.VH> {
        List<MonthlyRow> list;

        MonthlyAdapter(List<MonthlyRow> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_monthly_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            MonthlyRow r = list.get(position);
            holder.tvName.setText(r.name);
            if (r.role.equalsIgnoreCase("Worker")) {
                holder.tvDays.setEnabled(false);
                holder.tvMilk.setText(r.workDaysTotal + " d");
            } else {
                holder.tvDays.setEnabled(false);
                holder.tvMilk.setText(r.workDaysTotal + " L");
            }
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvDays, tvMilk;

            public VH(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvDays = itemView.findViewById(R.id.tvDays);
                tvMilk = itemView.findViewById(R.id.tvMilk);
            }
        }
    }
}
