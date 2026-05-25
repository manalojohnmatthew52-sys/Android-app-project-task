package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class SettingsActivity extends AppCompatActivity {

    EditText mondayBudget, tuesdayBudget, wednesdayBudget,
            thursdayBudget, fridayBudget, saturdayBudget;

    Button saveBudget;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        db = new DatabaseHelper(this);

        mondayBudget = findViewById(R.id.mondayBudget);
        tuesdayBudget = findViewById(R.id.tuesdayBudget);
        wednesdayBudget = findViewById(R.id.wednesdayBudget);
        thursdayBudget = findViewById(R.id.thursdayBudget);
        fridayBudget = findViewById(R.id.fridayBudget);
        saturdayBudget = findViewById(R.id.saturdayBudget);

        saveBudget = findViewById(R.id.saveBudget);

        loadBudgets();

        saveBudget.setOnClickListener(v -> saveBudgets());
    }
    private String getStartOfWeek(){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(calendar.getTime());
    }


    private void loadBudgets(){

        mondayBudget.setText(String.valueOf(db.getBudget("monday")));
        tuesdayBudget.setText(String.valueOf(db.getBudget("tuesday")));
        wednesdayBudget.setText(String.valueOf(db.getBudget("wednesday")));
        thursdayBudget.setText(String.valueOf(db.getBudget("thursday")));
        fridayBudget.setText(String.valueOf(db.getBudget("friday")));
        saturdayBudget.setText(String.valueOf(db.getBudget("saturday")));
    }


    private void saveBudgets(){


        try {
            double monday = Double.parseDouble(mondayBudget.getText().toString().trim());
            double tuesday = Double.parseDouble(tuesdayBudget.getText().toString().trim());
            double wednesday = Double.parseDouble(wednesdayBudget.getText().toString().trim());
            double thursday = Double.parseDouble(thursdayBudget.getText().toString().trim());
            double friday = Double.parseDouble(fridayBudget.getText().toString().trim());
            double saturday = Double.parseDouble(saturdayBudget.getText().toString().trim());

            db.updateBudgets(monday, tuesday, wednesday, thursday, friday, saturday);


            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(intent);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for all days", Toast.LENGTH_SHORT).show();
        }
    }
}