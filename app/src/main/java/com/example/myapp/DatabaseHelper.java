package com.example.myapp;

import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "savvy.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    public List<Expense> getExpensesForDay(String day, String startOfWeek){
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT name, amount FROM expenses WHERE day=? AND date >= ?",
                new String[]{day, startOfWeek}
        );

        if(cursor.moveToFirst()){
            do {
                String name = cursor.getString(0);
                int amount = cursor.getInt(1);
                list.add(new Expense(name, amount));
            } while(cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "amount REAL," +
                "day TEXT," +
                "date TEXT,"+
                "type TEXT)";

        String createSettings = "CREATE TABLE settings (" +
                "id INTEGER PRIMARY KEY," +
                "monday real," +
                "tuesday real," +
                "wednesday real," +
                "thursday real," +
                "friday real," +
                "saturday real)";
        String createweeklybudget=" CREATE TABLE weekly_budget ("+
                "id INTEGER PRIMARY KEY,"+
                "week_start TEXT,"+
                "monday REAL,"+
                "tuesday REAL,"+
                "wednesday REAL,"+
                "thursday REAL,"+
                "friday REAL,"+
                "saturday REAL)";


        db.execSQL(createTable);
        db.execSQL(createSettings);
        db.execSQL(createweeklybudget);

        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("monday", 150);
        values.put("tuesday", 150);
        values.put("wednesday", 300);
        values.put("thursday", 300);
        values.put("friday", 300);
        values.put("saturday", 300);

        db.insert("settings", null, values);
    }
    public Map<String, Map<String, List<Expense>>> getWeeklyHistory(){

        Map<String, Map<String, List<Expense>>> result = new LinkedHashMap<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT date, day, name, amount FROM expenses ORDER BY date ASC",
                null
        );

        if(cursor.moveToFirst()){
            do{
                String date = cursor.getString(0);
                String day = cursor.getString(1);
                String name = cursor.getString(2);
                double amount = cursor.getDouble(3);

                String weekStart = getWeekStartFromDate(date);

                if(!result.containsKey(weekStart)){
                    result.put(weekStart, new LinkedHashMap<>());
                }

                Map<String, List<Expense>> week = result.get(weekStart);

                if(!week.containsKey(day)){
                    week.put(day, new ArrayList<>());
                }

                week.get(day).add(new Expense(name, amount));

            }while(cursor.moveToNext());
        }

        cursor.close();
        return result;
    }

    public String getWeekStartFromDate(String dateStr){

        try{
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(dateStr));

            cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

            return sdf.format(cal.getTime());
        }
        catch(Exception e){
            return dateStr;
        }
    }

    public void initializeWeekIfNeeded(String weekStart){

        SQLiteDatabase db = this.getWritableDatabase();

        // Check if week already exists
        Cursor cursor = db.rawQuery(
                "SELECT id FROM weekly_budget WHERE week_start=?",
                new String[]{weekStart}
        );

        if(!cursor.moveToFirst()){

            // Week does not exist, copy from settings
            Cursor settingsCursor = db.rawQuery(
                    "SELECT monday,tuesday,wednesday,thursday,friday,saturday FROM settings WHERE id=1",
                    null
            );

            if(settingsCursor.moveToFirst()){

                ContentValues values = new ContentValues();
                values.put("week_start", weekStart);
                values.put("monday", settingsCursor.getDouble(0));
                values.put("tuesday", settingsCursor.getDouble(1));
                values.put("wednesday", settingsCursor.getDouble(2));
                values.put("thursday", settingsCursor.getDouble(3));
                values.put("friday", settingsCursor.getDouble(4));
                values.put("saturday", settingsCursor.getDouble(5));

                db.insert("weekly_budget", null, values);
            }

            settingsCursor.close();
        }

        cursor.close();
    }
    public double[] getWeeklyBudgets(String weekStart){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT monday,tuesday,wednesday,thursday,friday,saturday FROM weekly_budget WHERE week_start=?",
                new String[]{weekStart}
        );

        double[] budgets = new double[6];

        if(cursor.moveToFirst()){
            for(int i=0;i<6;i++){
                budgets[i] = cursor.getDouble(i);
            }
        }

        cursor.close();
        return budgets;
    }
    public void updateWeeklyBudgets(String weekStart,
                                    double mon,double tue,double wed,
                                    double thu,double fri,double sat){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("monday",mon);
        values.put("tuesday",tue);
        values.put("wednesday",wed);
        values.put("thursday",thu);
        values.put("friday",fri);
        values.put("saturday",sat);

        db.update("weekly_budget",values,"week_start=?",new String[]{weekStart});
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS expenses");
        db.execSQL("DROP TABLE IF EXISTS settings");
        onCreate(db);

    }
    public void updateWeeklyBudgetSafely(String weekStart,
                                         double monday,
                                         double tuesday,
                                         double wednesday,
                                         double thursday,
                                         double friday,
                                         double saturday){

        String[] days = {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};
        double[] newBudgets = {monday,tuesday,wednesday,thursday,friday,saturday};

        SQLiteDatabase db = this.getWritableDatabase();

        for(int i=0;i<6;i++){

            double spent = getTotalForDay(days[i], weekStart);

            if(newBudgets[i] < spent){
                newBudgets[i] = spent; // prevent lowering below spent
            }
        }

        ContentValues values = new ContentValues();
        values.put("monday", newBudgets[0]);
        values.put("tuesday", newBudgets[1]);
        values.put("wednesday", newBudgets[2]);
        values.put("thursday", newBudgets[3]);
        values.put("friday", newBudgets[4]);
        values.put("saturday", newBudgets[5]);

        db.update("weekly_budget", values, "week_start=?", new String[]{weekStart});
    }


    // INSERT EXPENSE
    public void insertExpense(String name, double amount, String day, String date, String type){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("amount", amount);
        values.put("day", day);
        values.put("date", date);
        values.put("type", type);

        db.insert("expenses", null, values);
    }


    // GET TOTAL EXPENSE FOR A DAY
    public double getTotalForDay(String day, String startOfWeek){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM expenses WHERE day=? AND date >= ?",
                new String[]{day, startOfWeek}
        );

        int total = 0;

        if(cursor.moveToFirst()){
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }
    public Cursor getAllExpenses(){
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT name, amount, day, date FROM expenses ORDER BY date ASC",
                null
        );
    }
    public void deleteSystemTransactions(){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("expenses", "type=?", new String[]{"system"});
    }
    public double getBudget(String day){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + day + " FROM settings WHERE id=1",
                null
        );

        double budget = 0;

        if(cursor.moveToFirst()){
            budget = cursor.getDouble(0);
        }

        cursor.close();

        return  budget;
    }

    // UPDATE DAILY BUDGETS
    public void updateBudgets(double monday, double tuesday, double wednesday,
                              double thursday, double friday, double saturday){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("monday", monday);
        values.put("tuesday", tuesday);
        values.put("wednesday", wednesday);
        values.put("thursday", thursday);
        values.put("friday", friday);
        values.put("saturday", saturday);

        db.update("settings", values, "id=1", null);
    }

}
