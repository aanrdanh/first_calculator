package com.example.calculatorfirst.user_interface;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.example.calculatorfirst.R;

public class CalculatorButtonView extends ConstraintLayout {
    private ImageView buttonBackground;
    private TextView buttonText;
    private ImageView buttonRipple;
    private Context context;
    public CalculatorButtonView(Context context) {
        super(context);
        init(context);
    }
    public CalculatorButtonView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }
    private void init(Context context) {
        inflate(context, R.layout.calculator_button, this);
        buttonBackground = findViewById(R.id.button_back);
        buttonText = findViewById(R.id.button_text);
        buttonRipple = findViewById(R.id.button_ripple);
    }
    private void init(Context context, AttributeSet attrs) {
        inflate(context, R.layout.calculator_button, this);
        buttonBackground = findViewById(R.id.button_back);
        buttonText = findViewById(R.id.button_text);
        buttonRipple = findViewById(R.id.button_ripple);
        this.context=context;
        if (attrs != null) {
            try (TypedArray a = context.obtainStyledAttributes(attrs,
                    R.styleable.CalculatorButtonView)) {
                String name = a.getString(R.styleable.CalculatorButtonView_buttonText);
                int imageRes = a.getResourceId(R.styleable.CalculatorButtonView_buttonColor, R.color.number_button);
                int textColor = a.getColor(R.styleable.CalculatorButtonView_buttonTextColor, Color.WHITE);
                float textSize = a.getFloat(R.styleable.CalculatorButtonView_buttonTextSize,30);
                int rippleRes = a.getResourceId(R.styleable.CalculatorButtonView_buttonRipple,R.drawable.ripple_background);
                if (name != null) buttonText.setText(name);
                buttonBackground.setImageResource(imageRes);
                buttonText.setTextColor(textColor);
                buttonText.setTextSize(TypedValue.COMPLEX_UNIT_SP,textSize);
                buttonRipple.setImageResource(rippleRes);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setButtonBackground(int resID) {
        buttonBackground.setImageResource(resID);
    }
    public void setButtonText(String content) {
        buttonText.setText(content);
    }
    public void setButtonTextColor(int colorID) {
        buttonText.setTextColor(getResources().getColor(colorID));
        buttonText.setTextColor(ContextCompat.getColor(context, colorID));

    }

/*
    public void setButtonInverse(String content) {
        buttonInverse.setText(content);
    }
*/
}
