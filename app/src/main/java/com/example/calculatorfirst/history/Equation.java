package com.example.calculatorfirst.history;

public class Equation {
    private String id;
    private String expression;
    private String result;
    public Equation(String expression, String result) {
        id=String.valueOf(System.currentTimeMillis());
        this.expression=expression;
        this.result=result;
    }
    public String getExpression() {
        return expression;
    }
    public String getId() {
        return id;
    }
    public String getResult() {
        return result;
    }
    public void setId(String id) {
        this.id = id;
    }
    public void setExpression(String expression) {
        this.expression = expression;
    }
    public void setResult(String result) {
        this.result = result;
    }
}
