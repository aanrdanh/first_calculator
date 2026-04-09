package com.example.calculatorfirst.mechanic;

import android.util.Log;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Stack;

public class EquationConverter {
    private static final String TAG="EquationConverter";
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
    static boolean isIn(char c) {
        return (("^÷×+–").contains(String.valueOf(c)));
    }
    static boolean isOperator(char c) {
        return ("!%²^÷×+–√".contains(String.valueOf(c)));
    }
    public static Queue<String> infixToPostfix(String s) {
        Stack<Character> operators = new Stack<>();
        Stack<String> prefixOperators = new Stack<>();
        StringBuilder preProcessed = new StringBuilder();
        StringBuilder temp = new StringBuilder();
        Queue<String> resultEquation = new ArrayDeque<>();
        int openingParentheses=0;
        //pre processing
        for(int i=0;i<s.length();i++) {
            if(i>0&&(s.charAt(i)=='('||s.charAt(i)=='√'||s.charAt(i)=='s'||s.charAt(i)=='c'||s.charAt(i)=='t'||s.charAt(i)=='l'||s.charAt(i)=='e'||s.charAt(i)=='π')&&isPost(s.charAt(i-1))){
                preProcessed.append("×");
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
            if(isNumber(s.charAt(i))&&i>0&&isPost(s.charAt(i-1))&&!isNumber(s.charAt(i))) {
                preProcessed.append("×");
            }
            preProcessed.append(s.charAt(i));
        }
        for(int i=0;i<openingParentheses;i++) {
            preProcessed.append(')');
        }
        Log.i(TAG, "infixToPostfix: preproccess "+preProcessed.toString());
        //
        for(int i=0;i<preProcessed.length();i++) {
            char c=preProcessed.charAt(i);
            //collect the number as a whole string
            if(isNumber(c)) {
                temp.append(c);
                if(i==preProcessed.length()-1) {
                    resultEquation.add(temp.toString());
                }
            }
            else {
                //the operand ends, add to result
                if(temp.length()>0) resultEquation.add(temp.toString());
                temp.setLength(0);
                //if post operator/ other operand, add directly to queue
                if(isPost(c)&&!("!%²)").contains(String.valueOf(c))) {
                    resultEquation.add(String.valueOf(c));
                }
                //push ( to stack
                if (c=='(') {
                    operators.push(c);
                    int j=i-1;
                    StringBuilder tempPre = new StringBuilder();
                    while(j>=0&&!(preProcessed.charAt(j)=='('||isPost(preProcessed.charAt(j))||isIn(preProcessed.charAt(j)))) {
                        tempPre.insert(0,preProcessed.charAt(j--));
                    }
                    if(tempPre.length()>0) {
                        prefixOperators.push(tempPre.toString());
                        Log.i("EquationConverter", "infixToPostfix: "+tempPre.toString());
                    }
                }
                //if ), pop until (
                else if(c==')') {
                    while (!operators.isEmpty()&&operators.peek()!='(') {
                        resultEquation.add(String.valueOf(operators.pop()));
                    }
                    operators.pop();
                    if(!prefixOperators.isEmpty()) {
                        resultEquation.add(prefixOperators.pop());
                    }
                }
                //if operator
                else if(isOperator(c)){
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
        return ((c>='0'&&c<='9')||c=='.'||c==',');
    }
    public static Number convertToSmartNumber(String input) {
        BigDecimal bd = new BigDecimal(input);

        // Kiểm tra xem có phần thập phân không
        if (bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
            // Nếu là số nguyên, chuyển sang BigInteger cho gọn
            return bd.toBigInteger();
        } else {
            // Nếu có phần thập phân, giữ nguyên BigDecimal hoặc chuyển sang Double
            return bd.doubleValue();
        }
    }

    public static String factorialLarge(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return String.valueOf(result);
    }
}
