package com.example.calculatorfirst.history;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class HistoryManager {
    private final String KEY = "HISTORY_KEY";
    private final ArrayList<Equation> equations = new ArrayList<>();
    private final Gson gson = new Gson();
    private final SharedPreferences.Editor editor;
    public HistoryManager(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("HISTORY_MANAGER", MODE_PRIVATE);
        editor= sharedPreferences.edit();
        String json = sharedPreferences.getString(KEY,"");
        Type arrayListType = new TypeToken<ArrayList<Equation>>(){}.getType();
        try {
            equations.addAll(gson.fromJson(json, arrayListType));
        }
        catch (Exception e) {
            Log.i("HistoryManager", "HistoryManager: "+equations);
            Log.i("HistoryManager", "HistoryManager: "+gson.fromJson(json,arrayListType));
        }
    }
    public void apply() {
        String json= gson.toJson(equations);
        editor.putString(KEY,json);
        editor.apply();
    }
    public void addEquations(Equation equation) {
        equations.add(equation);
        apply();
    }
    public void removeEquations(Equation equation) {
        for(int i=0;i<equations.size();i++) {
            if(equation.getId().equals(equations.get(i).getId())) {
                equations.remove(i);
                break;
            }
        }
    }

    public ArrayList<Equation> getEquations() {
        return equations;
    }
}
