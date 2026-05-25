package com.example.myapp;

import java.util.List;

public class DailyExpense {
    public String day; // "Monday"
    public List<Expense> expenses;

    public DailyExpense(String day, List<Expense> expenses){
        this.day = day;
        this.expenses = expenses;
    }
}
