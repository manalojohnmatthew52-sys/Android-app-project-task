package com.example.myapp;

import java.util.List;

public class WeeklyHistory {
    public String weekStart; // "yyyy-MM-dd"
    public List<DailyExpense> dailyExpenses;

    public WeeklyHistory(String weekStart, List<DailyExpense> dailyExpenses){
        this.weekStart = weekStart;
        this.dailyExpenses = dailyExpenses;
    }
}