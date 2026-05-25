package com.example.myapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DailyHistoryAdapter extends RecyclerView.Adapter<DailyHistoryAdapter.DailyViewHolder> {

    private List<DailyExpense> days;

    public DailyHistoryAdapter(List<DailyExpense> days){ this.days = days; }

    @Override
    public DailyViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily, parent, false);
        return new DailyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(DailyViewHolder holder, int position){
        DailyExpense day = days.get(position);
        holder.dayTitle.setText(day.day);

        StringBuilder sb = new StringBuilder();
        for(Expense e: day.expenses){
            sb.append(e.name).append(": ₱").append(e.amount).append("\n");
        }
        holder.expenseList.setText(sb.toString());
    }

    @Override
    public int getItemCount(){ return days.size(); }

    public static class DailyViewHolder extends RecyclerView.ViewHolder{
        TextView dayTitle, expenseList;
        public DailyViewHolder(View itemView){
            super(itemView);
            dayTitle = itemView.findViewById(R.id.dayTitle);
            expenseList = itemView.findViewById(R.id.expenseList);
        }
    }
}