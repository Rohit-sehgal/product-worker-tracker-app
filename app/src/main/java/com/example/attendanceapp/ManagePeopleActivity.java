package com.example.attendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.List;

public class ManagePeopleActivity extends AppCompatActivity {
    Storage storage;
    java.util.List<PersonModel> people;
    PeopleManageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_people);

        storage = new Storage(this);
        people = storage.loadPeople();

        EditText etName = findViewById(R.id.etName);
        EditText etValue = findViewById(R.id.etValue);
        Spinner sp = findViewById(R.id.spinnerRole);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"WORKER","PRODUCT"}));

        Button btnAdd = findViewById(R.id.btnAdd);
        RecyclerView rv = findViewById(R.id.rvPeople);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PeopleManageAdapter(people, storage, this);
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String role = sp.getSelectedItem().toString();
            String defaultVal= etValue.getText().toString().trim();
            if(name.isEmpty()){ Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show(); return; }
            long id = System.currentTimeMillis();
            PersonModel p = new PersonModel(id, name, role,defaultVal);
            people.add(p);
            storage.savePeople(people);
            adapter.notifyDataSetChanged();
            etName.setText(""); Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show();
        });
    }
}
