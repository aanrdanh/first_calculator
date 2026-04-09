package com.example.calculatorfirst.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.calculatorfirst.R;

import org.w3c.dom.Text;

import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private ArrayList<Equation> historyEquations = new ArrayList<>();
    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView expression;
        TextView result;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            expression=itemView.findViewById(R.id.history_expression);
            result=itemView.findViewById(R.id.history_result);
        }
    }
    public HistoryAdapter(ArrayList<Equation> equations){
        historyEquations.addAll(equations);
    }
    public interface OnItemClickListener {
        void onItemClickExpression (Equation equation);
        void onItemClickResult (Equation equation);
    }
    private OnItemClickListener listener;
    public void setOnItemClickListener (OnItemClickListener listener) {
        this.listener=listener;
    }
    @NonNull
    @Override
    public HistoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View historyView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.history_equation,parent,false);
        return new HistoryAdapter.ViewHolder(historyView);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryAdapter.ViewHolder holder, int position) {
        Equation equation = historyEquations.get(position);
        holder.expression.setText(equation.getExpression());
        holder.result.setText(equation.getResult());
        holder.expression.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClickExpression(equation);
            }
        });
        holder.result.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClickResult(equation);
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyEquations.size();
    }

    public void refresh(ArrayList<Equation> equations) {
        historyEquations.clear();
        historyEquations.addAll(equations);
        notifyDataSetChanged();
    }
}
