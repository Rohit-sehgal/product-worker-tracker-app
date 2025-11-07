package com.example.attendanceapp;

public class PersonModel {
    public long id;
    public String name;
    public String defaultValue;
    public String role; // WORKER or MILKMAN
    public boolean present;
    public String milkQty;

    public PersonModel(long id, String name, String role, String defaultValue){
        this.id = id; this.name = name; this.role = role;this.defaultValue=defaultValue;
        this.present = false; this.milkQty = "";
    }
}
