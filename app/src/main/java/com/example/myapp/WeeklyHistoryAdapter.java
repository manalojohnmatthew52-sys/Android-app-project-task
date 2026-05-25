package com.example.myapp;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.DailyHistoryAdapter;
import com.example.myapp.R;
import com.example.myapp.WeeklyHistory;

import java.util.List;

public class WeeklyHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private final int TYPE_WEEK = 0;
    private final int TYPE_DAY = 1;
    private final int TYPE_EXPENSE = 2;

    private List<Object> items;

    public WeeklyHistoryAdapter(List<Object> items){
        this.items = items;
    }

    @Override
    public int getItemViewType(int position){

        Object obj = items.get(position);

        if(obj instanceof Expense) return TYPE_EXPENSE;

        String text = (String)obj;

        if(text.startsWith("Week")) return TYPE_WEEK;

        return TYPE_DAY;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,int viewType){

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if(viewType == TYPE_WEEK){

            View view = inflater.inflate(android.R.layout.simple_list_item_1,parent,false);
            return new WeekHolder(view);

        }else if(viewType == TYPE_DAY){

            View view = inflater.inflate(android.R.layout.simple_list_item_1,parent,false);
            return new DayHolder(view);

        }else{

            View view = inflater.inflate(android.R.layout.simple_list_item_2,parent,false);
            return new ExpenseHolder(view);

        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder,int position){

        Object obj = items.get(position);

        if(holder instanceof WeekHolder){

            ((WeekHolder)holder).text.setText((String)obj);

        }else if(holder instanceof DayHolder){

            ((DayHolder)holder).text.setText("   " + obj);

        }else{

            Expense e = (Expense)obj;

            ((ExpenseHolder)holder).name.setText(e.getName());
            ((ExpenseHolder)holder).amount.setText("₱"+e.getAmount());
        }
    }

    @Override
    public int getItemCount(){
        return items.size();
    }

    static class WeekHolder extends RecyclerView.ViewHolder{
        TextView text;
        WeekHolder(View v){
            super(v);
            text = v.findViewById(android.R.id.text1);
        }
    }

    static class DayHolder extends RecyclerView.ViewHolder{
        TextView text;
        DayHolder(View v){
            super(v);
            text = v.findViewById(android.R.id.text1);
        }
    }

    static class ExpenseHolder extends RecyclerView.ViewHolder{
        TextView name,amount;
        ExpenseHolder(View v){
            super(v);
            name = v.findViewById(android.R.id.text1);
            amount = v.findViewById(android.R.id.text2);
        }
    }
}
