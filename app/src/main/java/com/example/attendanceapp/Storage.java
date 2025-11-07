package com.example.attendanceapp;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Storage {
    private static final String PREF = "AttendanceAppPrefs";
    private static final String KEY_PEOPLE = "people_list";
    private SharedPreferences sp;
    private Gson gson = new Gson();

    public Storage(Context ctx){
        sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public List<PersonModel> loadPeople(){
        String json = sp.getString(KEY_PEOPLE, null);
        if(json == null) return new ArrayList<>();
        Type t = new TypeToken<List<PersonModel>>(){}.getType();
        return gson.fromJson(json, t);
    }

    public void savePeople(List<PersonModel> list){
        String json = gson.toJson(list);
        sp.edit().putString(KEY_PEOPLE, json).apply();
    }

    public void saveAttendanceForDate(String date, List<PersonModel> list){
        String key = "att_" + date;
        String json = gson.toJson(list);
        sp.edit().putString(key, json).apply();
    }

    public List<PersonModel> loadAttendanceForDate(String date){
        String key = "att_" + date;
        String json = sp.getString(key, null);
        if(json == null) return null;
        Type t = new TypeToken<List<PersonModel>>(){}.getType();
        return gson.fromJson(json, t);
    }

    public Map<String, ?> all(){ return sp.getAll(); }
}
