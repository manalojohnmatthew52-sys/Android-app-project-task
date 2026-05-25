package com.example.myapp;

public class Expense {
    public String name;
    public double amount;

    public Expense(String name, double amount){
        this.name = name;
        this.amount = amount;
    }

    public String getName(){ return name; }
    public double getAmount(){ return amount; }
}