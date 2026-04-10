package com.example.calculatorfirst.mechanic;

import android.util.Log;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class MathEngine {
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
    public static Number square(Number a) {
        if(a instanceof BigInteger) {
            return (((BigInteger) a).multiply((BigInteger) a));
        }
        else {
            return a.doubleValue()*a.doubleValue();
        }
    }
    public static Number add(Number a, Number b) {
        if(a instanceof BigInteger && b instanceof BigInteger) {
            return ((BigInteger) a).add((BigInteger)b);
        }
        else if(!Double.isFinite(a.doubleValue())||!Double.isFinite(b.doubleValue())) {
            return null;
        }
        else {
            return (a.doubleValue()+b.doubleValue());
        }
    }
    public static Number sub(Number a, Number b) {
        if(a instanceof BigInteger && b instanceof BigInteger) {
            return ((BigInteger) a).subtract((BigInteger)b);
        }
        else if(!Double.isFinite(a.doubleValue())||!Double.isFinite(b.doubleValue())) {
            return null;
        }
        else {
            return (a.doubleValue()-b.doubleValue());
        }
    }
    public static Number mul(Number a, Number b) {
        if(a instanceof BigInteger && b instanceof BigInteger) {
            return ((BigInteger) a).multiply((BigInteger)b);
        }
        else if(!Double.isFinite(a.doubleValue())||!Double.isFinite(b.doubleValue())) {
            return null;
        }
        else {
            return (a.doubleValue()*b.doubleValue());
        }
    }
    public static Number div(Number a, Number b) {
        if(a instanceof BigInteger && b instanceof BigInteger && ((BigInteger) a).mod((BigInteger) b).compareTo(BigInteger.ZERO)==0) {
            return ((BigInteger) a).divide((BigInteger)b);
        }
        else if(!Double.isFinite(a.doubleValue())||!Double.isFinite(b.doubleValue())) {
            return null;
        }
        else {
            return (a.doubleValue()/b.doubleValue());
        }
    }
    public static Number pow(Number a, Number b) {
        if(!Double.isFinite(a.doubleValue())||!Double.isFinite(b.doubleValue())) {
            return null;
        }
        else {
            return Math.pow(a.doubleValue(),b.doubleValue());
        }
    }
    private static Number cleanFloatingPoint(double val) {
        if (Math.abs(val) < 1E-12) return BigInteger.ZERO;
        if (Math.abs(val - Math.round(val)) < 1E-12) return BigInteger.valueOf((long) Math.round(val));
        return val;
    }
    public static String prettyPrint(Number n) {
        if (n == null) return "0";
        //if integer
        if (n instanceof BigInteger) {
            if(n.toString().length() > 12) {
                DecimalFormat df = new DecimalFormat("0.#########E0");
                return df.format(new BigDecimal((BigInteger) n));
            }
            return ((BigInteger) n).toString();
        }
        else if(cleanFloatingPoint(n.doubleValue())instanceof BigInteger) {
            if(cleanFloatingPoint(n.doubleValue()).toString().length() > 12) {
                DecimalFormat df = new DecimalFormat("0.#########E0");
                return df.format(new BigDecimal((BigInteger) cleanFloatingPoint(n.doubleValue())));
            }
            return ((BigInteger) cleanFloatingPoint(n.doubleValue())).toString();
        }
        // Nếu là số thực, giới hạn 9 chữ số thập phân và thêm dấu phẩy
        else if(String.valueOf(n.doubleValue()).length()<10) {
            return String.valueOf(n.doubleValue());
        }
        else if(Math.log10(n.doubleValue())<3.5) {
            DecimalFormat df = new DecimalFormat("0.#########");
            return df.format(n);
        }
        DecimalFormat df = new DecimalFormat("0.#########E0");
        return df.format(n);
    }
}
