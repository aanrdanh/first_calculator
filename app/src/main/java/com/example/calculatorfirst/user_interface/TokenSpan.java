package com.example.calculatorfirst.user_interface;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Editable;
import android.text.Spannable;
import android.text.style.ReplacementSpan;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class TokenSpan extends ReplacementSpan {
    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt fm) {
        return (int) paint.measureText(text, start, end);
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
        // Vẽ cụm từ lên Canvas
        canvas.drawText(text, start, end, x, y, paint);
    }
    public static void tokenize(Editable editText) {
        //clear old span to avoid overlapping
        TokenSpan[] oldSpans = editText.getSpans(0, editText.length(), TokenSpan.class);
        for (TokenSpan span : oldSpans) editText.removeSpan(span);

        String content = editText.toString();

        String[] tokens = {
                "arcsin(", "arccos(", "arctan(",
                "sinh(", "cosh(", "tanh(",
                "sin(", "cos(", "tan(", "log(", "ln("
        };

        for (String token : tokens) {
            int index = content.indexOf(token);
            while (index >= 0) {
                int end = index + token.length();

                // Áp dụng Span để biến cụm từ thành một "khối"
                editText.setSpan(new TokenSpan(), index, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                // Tìm vị trí tiếp theo của từ khóa đó trong chuỗi
                index = content.indexOf(token, end);
            }
        }

        // Đặt lại text cho EditText mà không làm mất vị trí con trỏ
    }

}