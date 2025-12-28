package com.example.currencyconverterapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<ConversionHistory> historyList;

    public HistoryAdapter(List<ConversionHistory> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        ConversionHistory item = historyList.get(position);

        holder.tvConversion.setText(String.format(Locale.getDefault(), "%.2f %s -> %s", 
                item.getInputAmount(), item.getFromCurrency(), item.getToCurrency()));
        
        holder.tvResult.setText(String.format(Locale.getDefault(), "%.2f", item.getResultAmount()));

        if (item.getTimestamp() != null) {
             SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());
             holder.tvDate.setText(sdf.format(item.getTimestamp().toDate()));
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvConversion, tvResult, tvDate;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvConversion = itemView.findViewById(R.id.tvConversion);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
