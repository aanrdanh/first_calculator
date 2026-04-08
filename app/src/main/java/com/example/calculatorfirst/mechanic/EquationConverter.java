package com.example.calculatorfirst.mechanic;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Stack;

public class EquationConverter {
    static int priority(char c) {
        //ln log sin cos tan exp
        if(c=='!'||c=='%'||c=='²') return 5;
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
    static boolean isPost(char c) {
        return (("!%²πe)".contains(String.valueOf(c)))||isNumber(c));
    }
    public static Queue<String> infixToPostfix(String s) {
        Stack<Character> operators = new Stack<>();
        StringBuilder preProccesed = new StringBuilder();
        StringBuilder temp = new StringBuilder();
        Queue<String> resultEquation = new ArrayDeque<>();
        int openingParentheses=0;
        //pre processing
        for(int i=0;i<s.length();i++) {
            if(i>0&&(s.charAt(i)=='('||s.charAt(i)=='√'||s.charAt(i)=='s'||s.charAt(i)=='c'||s.charAt(i)=='t'||s.charAt(i)=='l')&&isPost(s.charAt(i-1))){
                preProccesed.append("×");
            }
            if(s.charAt(i)=='(') {
                openingParentheses++;
            }
            else if(s.charAt(i)==')') {
                openingParentheses--;
            }
            if("!%²".contains(String.valueOf(s.charAt(i)))) {
                if(i==0) {
                    return null;
                }
                else if(!isPost(s.charAt(i-1))) {
                    return null;
                }
            }
            preProccesed.append(s.charAt(i));
        }
        for(int i=0;i<openingParentheses;i++) {
            preProccesed.append(')');
        }
        //
        for(int i=0;i<preProccesed.length();i++) {
            char c=preProccesed.charAt(i);
            //collect the number as a whole string
            if(isNumber(c)) {
                temp.append(c);
                if(i==preProccesed.length()-1) {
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
    public static String factorialLarge(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return String.valueOf(result);
    }
}
