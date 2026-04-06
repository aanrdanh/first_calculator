package com.example.calculatorfirst.mechanic;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Stack;

public class EquationConverter {
    static int priority(char c) {
        //ln log sin cos tan
        if(c=='!') return 5;
        else if (c == '^') {
            return 4;
        }
        else if(c=='√') return 3;
        else if(c=='÷'||c=='×') {
            return 2;
        }
        else if(c=='+'||c=='–') {
            return 1;
        }
        else return -1;
    }
    static boolean isRightAssociative(char c) {
        return (c == '^');
    }
    public static Queue<String> infixToPostfix(String s) {
        Stack<Character> operators = new Stack<>();
        StringBuilder temp = new StringBuilder();
        Queue<String> resultEquation = new ArrayDeque<>();
        for(int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            //collect the number as a whole string
            if(isNumber(c)) {
                temp.append(c);
                if(i==s.length()-1) {
                    resultEquation.add(temp.toString());
                }
            }
            else {
                //the operand ends, add to result
                if(temp.length()>0) resultEquation.add(temp.toString());
                temp.setLength(0);
                //push ( to stack
                if (c=='(') {
                    operators.push(c);
                }
                //if ), pop until (
                else if(c==')') {
                    while (!operators.isEmpty()&&operators.peek()!='(') {
                        resultEquation.add(String.valueOf(operators.pop()));
                    }
                    operators.pop();
                }
                //if operator
                else {
                    while (!operators.isEmpty() && operators.peek()!='(' &&
                            (priority(operators.peek())>priority(c)||
                                    (priority(operators.peek())==priority(c)&&!isRightAssociative(c)))) {
                        resultEquation.add(String.valueOf(operators.pop()));
                    }
                    operators.push(c);
                }
            }
        }
        //pop remaining operators
        while (!operators.isEmpty()) {
            resultEquation.add(String.valueOf(operators.pop()));
        }
        return resultEquation;
    }
    static boolean isNumber(char c) {
        return ((c>='0'&&c<='9')||c=='.');
    }
    public static double convertToDouble(String s) {
        return Double.parseDouble(s);
    }
}
