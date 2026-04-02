package com.example.calculatorfirst;

import static android.content.ContentValues.TAG;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.calculatorfirst.user_interface.CalculatorButtonView;

import org.w3c.dom.Text;

public class MainActivity extends AppCompatActivity {
    private boolean extending=false;
    CalculatorButtonView numberButtons[]= new CalculatorButtonView[10];
    CalculatorButtonView operators[]= new CalculatorButtonView[8];
    CalculatorButtonView percent,parenthesis,dot,ac,backspace;
    EditText expressionUI;
    int currentPosition;
    private StringBuilder mainExpression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setUpButtons();
    }

    private void setUpButtons() {
        //extension button
        findViewById(R.id.main_extension_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextView textView = findViewById(R.id.main_extension_button_direction);
                ConstraintSet set = new ConstraintSet();
                set.clone((ConstraintLayout) findViewById(R.id.main_buttons));
                if(extending) {
                    textView.setText(R.string.extension_down);
                    set.setDimensionRatio(R.id.main_basic_buttons,"4:5");
                    set.applyTo(findViewById(R.id.main_buttons));
                    findViewById(R.id.main_extension).setVisibility(GONE);
                    extending=false;
                }
                else {
                    textView.setText(R.string.extension_up);
                    set.setDimensionRatio(R.id.main_basic_buttons,null);
                    set.applyTo(findViewById(R.id.main_buttons));
                    findViewById(R.id.main_extension).setVisibility(VISIBLE);
                    extending=true;
                }
            }
        });
        //control buttons
        ac=findViewById(R.id.main_ac);
        backspace=findViewById(R.id.main_backspace);
        ac.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainExpression.delete(0,mainExpression.length());
                expressionUI.setText(convertToUI());
            }
        });
        backspace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition=expressionUI.getSelectionEnd();
                if(currentPosition>0){
                    mainExpression.deleteCharAt(currentPosition-1);
                }
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition-1);
                //if just pressed = -> load the previous expression to the ui
            }
        });
        //number buttons
        numberButtons[0]=findViewById(R.id.main_0);
        numberButtons[1]=findViewById(R.id.main_1);
        numberButtons[2]=findViewById(R.id.main_2);
        numberButtons[3]=findViewById(R.id.main_3);
        numberButtons[4]=findViewById(R.id.main_4);
        numberButtons[5]=findViewById(R.id.main_5);
        numberButtons[6]=findViewById(R.id.main_6);
        numberButtons[7]=findViewById(R.id.main_7);
        numberButtons[8]=findViewById(R.id.main_8);
        numberButtons[9]=findViewById(R.id.main_9);
        for(int i=0;i<=9;i++) {
            int num=i;
            numberButtons[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    currentPosition= expressionUI.getSelectionEnd();
                    mainExpression.insert(currentPosition,num);
                    expressionUI.setText(convertToUI());
                    expressionUI.setSelection(currentPosition+1);
                    Log.i(TAG, "onClick: position"+currentPosition);
                }
            });
        }
        //operators
        operators[0]=findViewById(R.id.main_equal);
        operators[1]=findViewById(R.id.main_plus);
        operators[2]=findViewById(R.id.main_sub);
        operators[3]=findViewById(R.id.main_multi);
        operators[4]=findViewById(R.id.main_divide);
        operators[5]=findViewById(R.id.main_sqrt);
        operators[6]=findViewById(R.id.main_power);
        operators[7]=findViewById(R.id.main_factorial);
        percent=findViewById(R.id.main_percent);
        parenthesis=findViewById(R.id.main_parenthesis);
        dot=findViewById(R.id.main_dot);
        //extensions
        //edit text autosize
        expressionUI = findViewById(R.id.main_expression);
        TextView textSizeCloner = findViewById(R.id.main_text_size);
        expressionUI.setShowSoftInputOnFocus(false);
        expressionUI.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(mainExpression.length()!=0){
                    expressionUI.requestFocus();
                }
                textSizeCloner.setText(expressionUI.getText().toString());
                expressionUI.setTextSize(TypedValue.COMPLEX_UNIT_PX,textSizeCloner.getTextSize());
            }
        });
    }
    private String convertToUI() {
        StringBuilder temp=new StringBuilder(mainExpression);
        //convert all numbers -> numbers with ,
        for(int i=0;i<temp.length();i++) {
            if(isNumber(temp.charAt(i))) {
                int numberLength = getNumbersLength(i)-1;
                for(int j=1;j<=numberLength/3;j++) {
                    temp.insert(i+numberLength-j*3,',');
                }
            }
        }
        return temp.toString();
    }
    private int getNumbersLength(int start) {
        int length =0;
        for(int i=start;i<mainExpression.length();i++) {
            if(isNumber(mainExpression.charAt(i))){
                length++;
            }
        }
        return length;
    }
    private boolean isNumber(char c) {
        return (c >= '0' && c <= '9');
    }
}