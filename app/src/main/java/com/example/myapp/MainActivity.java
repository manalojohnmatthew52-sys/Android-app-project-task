package com.example.myapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {


    DatabaseHelper db;

    TextView mondayRemaining,tuesdayRemaining,wednesdayRemaining,
            thursdayRemaining,fridayRemaining,saturdayRemaining;

    EditText expenseName,expenseAmount;
    ProgressBar mondayProgress,tuesdayProgress,wednesdayProgress,thursdayProgress,fridayProgress,saturdayProgress;
    Button addExpense, addBudgetButton;
    ImageButton settingsButton, allhistoryButton;

    double[] dailyBudgets = new double[6];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        db = new DatabaseHelper(this);

        //textviews
        mondayRemaining = findViewById(R.id.mondayRemaining);
        tuesdayRemaining = findViewById(R.id.tuesdayRemaining);
        wednesdayRemaining = findViewById(R.id.wednesdayRemaining);
        thursdayRemaining = findViewById(R.id.thursdayRemaining);
        fridayRemaining = findViewById(R.id.fridayRemaining);
        saturdayRemaining = findViewById(R.id.saturdayRemaining);

        //progress
        mondayProgress = findViewById(R.id.mondayProgress);
        tuesdayProgress = findViewById(R.id.tuesdayProgress);
        wednesdayProgress = findViewById(R.id.wednesdayProgress);
        thursdayProgress = findViewById(R.id.thursdayProgress);
        fridayProgress = findViewById(R.id.fridayProgress);
        saturdayProgress = findViewById(R.id.saturdayProgress);

        expenseName = findViewById(R.id.expenseName);
        expenseAmount = findViewById(R.id.expenseAmount);
        addExpense = findViewById(R.id.addExpense);

        settingsButton =(ImageButton) findViewById(R.id.settingsButton);
        settingsButton.setImageResource(R.drawable.settlittle);
        settingsButton.setOnClickListener(v -> settingsButton());

        allhistoryButton =(ImageButton) findViewById(R.id.allhistoryButton);
        allhistoryButton.setImageResource(R.drawable.historylittle);
        allhistoryButton.setOnClickListener(v -> showWeeklyHistoryDialog());

        checkFirstRun();
        loadDailyBudgets();
        String weekStart = getStartOfWeek();
        db.initializeWeekIfNeeded(weekStart);
        updateRemaining();



        addExpense.setOnClickListener(v -> addExpense());


        findViewById(R.id.mondayHistoryButton).setOnClickListener(v -> showHistoryDialog("Monday"));
        findViewById(R.id.tuesdayHistoryButton).setOnClickListener(v -> showHistoryDialog("Tuesday"));
        findViewById(R.id.wednesdayHistoryButton).setOnClickListener(v -> showHistoryDialog("Wednesday"));
        findViewById(R.id.thursdayHistoryButton).setOnClickListener(v -> showHistoryDialog("Thursday"));
        findViewById(R.id.fridayHistoryButton).setOnClickListener(v -> showHistoryDialog("Friday"));
        findViewById(R.id.saturdayHistoryButton).setOnClickListener(v -> showHistoryDialog("Saturday"));

        addBudgetButton = findViewById(R.id.addBudgetButton);
        addBudgetButton.setOnClickListener(v -> showAddBudgetDialog());


    }



     void showAddBudgetDialog() {
        // Create an AlertDialog with input
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Add Extra Budget");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("Add Extra Budget")
                .setMessage("Enter amount to add:")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        double amount = Double.parseDouble(text);
                        addExtraBudget(amount); // Call your function
                    } else {
                        Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void addExtraBudget(double extraAmount) {

        String weekStart = getStartOfWeek();

        // Ensure week exists
        db.initializeWeekIfNeeded(weekStart);

        double[] budgets = db.getWeeklyBudgets(weekStart);

        Calendar calendar = Calendar.getInstance();
        int todayIndex = -1;

        switch (calendar.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: todayIndex = 0; break;
            case Calendar.TUESDAY: todayIndex = 1; break;
            case Calendar.WEDNESDAY: todayIndex = 2; break;
            case Calendar.THURSDAY: todayIndex = 3; break;
            case Calendar.FRIDAY: todayIndex = 4; break;
            case Calendar.SATURDAY: todayIndex = 5; break;
        }

        // Days including today
        int daysAffected = 6 - todayIndex;

        if (daysAffected <= 0) return;

        double addPerDay = extraAmount / daysAffected;

        for (int i = todayIndex; i < 6; i++) {
            budgets[i] += addPerDay;
        }

        db.updateWeeklyBudgets(
                weekStart,
                budgets[0],
                budgets[1],
                budgets[2],
                budgets[3],
                budgets[4],
                budgets[5]
        );

        updateRemaining();

        Toast.makeText(this,
                "₱" + extraAmount + " added to remaining days",
                Toast.LENGTH_SHORT).show();
    }

    private void showHistoryDialog(String day){
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_history, null);
        builder.setView(view);

        TextView title = view.findViewById(R.id.dialogTitle);
        title.setText(day + " Expenses");

        androidx.recyclerview.widget.RecyclerView recycler = view.findViewById(R.id.expenseRecycler);
        recycler.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        String startOfWeek = getStartOfWeek();
        List<Expense> expenses = db.getExpensesForDay(day, startOfWeek);

        ExpenseAdapter adapter = new ExpenseAdapter(expenses);
        recycler.setAdapter(adapter);

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
    private void checkFirstRun() {
        SharedPreferences prefs = getSharedPreferences("savvy_prefs", MODE_PRIVATE);
        boolean firstRun = prefs.getBoolean("first_run", true);

        if (firstRun) {
            showSetupDialog();
            prefs.edit().putBoolean("first_run", false).apply();
        }
    }
    private void showSetupDialog() {

        View view = getLayoutInflater().inflate(R.layout.dialog_setup_budget, null);

        EditText monday = view.findViewById(R.id.inputMonday);
        EditText tuesday = view.findViewById(R.id.inputTuesday);
        EditText wednesday = view.findViewById(R.id.inputWednesday);
        EditText thursday = view.findViewById(R.id.inputThursday);
        EditText friday = view.findViewById(R.id.inputFriday);
        EditText saturday = view.findViewById(R.id.inputSaturday);

        new AlertDialog.Builder(this)
                .setTitle("Set Your Weekly Budget")
                .setView(view)
                .setCancelable(false)
                .setPositiveButton("Save", (dialog, which) -> {

                    double[] inputs = new double[6];

                    inputs[0] = getValue(monday);
                    inputs[1] = getValue(tuesday);
                    inputs[2] = getValue(wednesday);
                    inputs[3] = getValue(thursday);
                    inputs[4] = getValue(friday);
                    inputs[5] = getValue(saturday);

                    applyFirstWeekLogic(inputs);

                })
                .show();
    }
    private double getValue(EditText editText){
        String text = editText.getText().toString().trim();
        return text.isEmpty() ? 0 : Double.parseDouble(text);
    }
    private void applyFirstWeekLogic(double[] budgets){

        Calendar calendar = Calendar.getInstance();
        int todayIndex = -1;

        switch(calendar.get(Calendar.DAY_OF_WEEK)){
            case Calendar.MONDAY: todayIndex = 0; break;
            case Calendar.TUESDAY: todayIndex = 1; break;
            case Calendar.WEDNESDAY: todayIndex = 2; break;
            case Calendar.THURSDAY: todayIndex = 3; break;
            case Calendar.FRIDAY: todayIndex = 4; break;
            case Calendar.SATURDAY: todayIndex = 5; break;
        }

        // ✅ 1. SAVE ORIGINAL VALUES TO SETTINGS (UNCHANGED)
        db.updateBudgets(
                budgets[0],
                budgets[1],
                budgets[2],
                budgets[3],
                budgets[4],
                budgets[5]
        );

        // ✅ 2. MODIFY SAME ARRAY FOR WEEKLY USE
        for(int i = 0; i < todayIndex; i++){
            budgets[i] = 0;
        }

        // ✅ 3. SAVE MODIFIED VALUES TO WEEKLY TABLE
        String weekStart = getStartOfWeek();

        db.initializeWeekIfNeeded(weekStart);

        db.updateWeeklyBudgets(
                weekStart,
                budgets[0],
                budgets[1],
                budgets[2],
                budgets[3],
                budgets[4],
                budgets[5]
        );

        updateRemaining();

        Toast.makeText(this, "Budget initialized!", Toast.LENGTH_SHORT).show();
    }
    private void loadDailyBudgets(){
        dailyBudgets[0] = db.getBudget("monday");
        dailyBudgets[1] = db.getBudget("tuesday");
        dailyBudgets[2] = db.getBudget("wednesday");
        dailyBudgets[3] = db.getBudget("thursday");
        dailyBudgets[4] = db.getBudget("friday");
        dailyBudgets[5] = db.getBudget("saturday");
    }

    private void addExpense() {
        String name = expenseName.getText().toString().trim();
        String amountStr = expenseAmount.getText().toString().trim();

        // Check if fields are empty
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter an expense name", Toast.LENGTH_SHORT).show();
            return; // Stop execution
        }

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return; // Stop execution
        }

        // Parse amount safely
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current day
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        String dayName = "";

        switch(day){
            case Calendar.MONDAY: dayName="Monday"; break;
            case Calendar.TUESDAY: dayName="Tuesday"; break;
            case Calendar.WEDNESDAY: dayName="Wednesday"; break;
            case Calendar.THURSDAY: dayName="Thursday"; break;
            case Calendar.FRIDAY: dayName="Friday"; break;
            case Calendar.SATURDAY: dayName="Saturday"; break;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());


        // Insert into DB
        db.insertExpense(name, amount, dayName, date,"user");

        // Update UI
        updateRemaining();

        // Clear input fields
        expenseName.setText("");
        expenseAmount.setText("");
    }

    private void settingsButton() {
        Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
        startActivity(intent);
    };

    private void updateRemaining() {

        Calendar calendar = Calendar.getInstance();
        String weekStart = getStartOfWeek();
        String[] days = {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};

        // 1️⃣ Initialize this week if needed
        db.initializeWeekIfNeeded(weekStart);

        // 2️⃣ Load weekly budgets
        double[] weeklyBudgets = db.getWeeklyBudgets(weekStart);

        // 3️⃣ Load spent amounts from expenses
        double[] spent = new double[6];
        for (int i = 0; i < 6; i++) {
            spent[i] = db.getTotalForDay(days[i], weekStart);
        }

        // 4️⃣ Determine today index (0 = Monday)
        int todayIndex = -1;
        switch (calendar.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: todayIndex = 0; break;
            case Calendar.TUESDAY: todayIndex = 1; break;
            case Calendar.WEDNESDAY: todayIndex = 2; break;
            case Calendar.THURSDAY: todayIndex = 3; break;
            case Calendar.FRIDAY: todayIndex = 4; break;
            case Calendar.SATURDAY: todayIndex = 5; break;
        }

        // 5️⃣ Redistribute leftover from previous days
        double leftover = 0;
        for (int i = 0; i < todayIndex; i++) {
            if (weeklyBudgets[i] > spent[i]) {
                leftover += (weeklyBudgets[i] - spent[i]);
                weeklyBudgets[i] = spent[i]; // lock past days
            }
        }

        if (leftover > 0 && todayIndex < 6) {
            int daysLeft = 6 - todayIndex;
            double add = leftover / daysLeft;
            for (int i = todayIndex; i < 6; i++) {
                weeklyBudgets[i] += add;
            }
        }

        // 6️⃣ Handle overspending today
        double todayRemaining = weeklyBudgets[todayIndex] - spent[todayIndex];
        if (todayRemaining < 0 && todayIndex < 5) {
            double excess = -todayRemaining;
            int daysLeft = 5 - todayIndex;
            double deduction = excess / daysLeft;

            for (int i = todayIndex + 1; i < 6; i++) {
                weeklyBudgets[i] -= deduction;

                // Prevent negative budgets
                if (weeklyBudgets[i] < spent[i]) {
                    weeklyBudgets[i] = spent[i];
                }
            }

            weeklyBudgets[todayIndex] = spent[todayIndex]; // lock today
        }

        // 7️⃣ Save updated weekly budgets
        db.updateWeeklyBudgets(
                weekStart,
                weeklyBudgets[0],
                weeklyBudgets[1],
                weeklyBudgets[2],
                weeklyBudgets[3],
                weeklyBudgets[4],
                weeklyBudgets[5]
        );

        // 8️⃣ Calculate remaining for UI
        double[] remaining = new double[6];
        for (int i = 0; i < 6; i++) {
            remaining[i] = weeklyBudgets[i] - spent[i];
            if (remaining[i] < 0) remaining[i] = 0;
        }

        // 9️⃣ Update UI
        mondayRemaining.setText(String.format("₱%.2f", remaining[0]));
        tuesdayRemaining.setText(String.format("₱%.2f", remaining[1]));
        wednesdayRemaining.setText(String.format("₱%.2f", remaining[2]));
        thursdayRemaining.setText(String.format("₱%.2f", remaining[3]));
        fridayRemaining.setText(String.format("₱%.2f", remaining[4]));
        saturdayRemaining.setText(String.format("₱%.2f", remaining[5]));

        mondayProgress.setMax((int) weeklyBudgets[0]);
        mondayProgress.setProgress((int) (weeklyBudgets[0] - remaining[0]));

        tuesdayProgress.setMax((int) weeklyBudgets[1]);
        tuesdayProgress.setProgress((int) (weeklyBudgets[1] - remaining[1]));

        wednesdayProgress.setMax((int) weeklyBudgets[2]);
        wednesdayProgress.setProgress((int) (weeklyBudgets[2] - remaining[2]));

        thursdayProgress.setMax((int) weeklyBudgets[3]);
        thursdayProgress.setProgress((int) (weeklyBudgets[3] - remaining[3]));

        fridayProgress.setMax((int) weeklyBudgets[4]);
        fridayProgress.setProgress((int) (weeklyBudgets[4] - remaining[4]));

        saturdayProgress.setMax((int) weeklyBudgets[5]);
        saturdayProgress.setProgress((int) (weeklyBudgets[5] - remaining[5]));
    }
    private void showWeeklyHistoryDialog(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_history, null);
        builder.setView(view);

        TextView title = view.findViewById(R.id.dialogTitle);
        title.setText("Weekly History");

        RecyclerView recycler = view.findViewById(R.id.expenseRecycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        Map<String, Map<String, List<Expense>>> history = db.getWeeklyHistory();

        List<Object> displayList = new ArrayList<>();

        for(String week : history.keySet()){

            displayList.add("Week of " + week);

            Map<String, List<Expense>> days = history.get(week);

            for(String day : days.keySet()){

                displayList.add(day);

                displayList.addAll(days.get(day));
            }
        }

        WeeklyHistoryAdapter adapter = new WeeklyHistoryAdapter(displayList);
        recycler.setAdapter(adapter);

        builder.setPositiveButton("Close",(d,w)->d.dismiss());
        builder.create().show();
    }



    private String getStartOfWeek(){
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        }

}