package com.example.calculatorfirst.mechanic;

import java.math.BigDecimal;
import java.math.BigInteger;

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
}
