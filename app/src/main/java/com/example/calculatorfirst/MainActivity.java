package com.example.calculatorfirst;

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

import com.example.calculatorfirst.mechanic.EquationConverter;
import com.example.calculatorfirst.user_interface.CalculatorButtonView;

import org.w3c.dom.Text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Queue;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {
    private final String TAG="MainActivity";
    private boolean extending=false;
    private boolean showingResult = false;
    private boolean readyToCalculate = false;
    CalculatorButtonView numberButtons[]= new CalculatorButtonView[10];
//    CalculatorButtonView percent,parenthesis,dot,ac,backspace,equal,add,sub,mul,div,sqrt,power,factorial;
    String operatorSet="+–×÷√^(";
    EditText expressionUI;
    int currentPosition;
    double resultHint;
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
/*        ac=findViewById(R.id.main_ac);
        backspace=findViewById(R.id.main_backspace);*/
        findViewById(R.id.main_ac).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainExpression.delete(0,mainExpression.length());
                expressionUI.setText(convertToUI());
                buttonPressed();
            }
        });
        findViewById(R.id.main_backspace).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int deleted=0;
                currentPosition=expressionUI.getSelectionEnd();
                if(currentPosition>0&&expressionUI.getSelectionStart()==expressionUI.getSelectionEnd()){
                    mainExpression.deleteCharAt(currentPosition-1);
                    deleted=1;
                }
                else {
                    mainExpression.delete(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd());
                    deleted=expressionUI.getSelectionEnd()-expressionUI.getSelectionStart();
                }
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition-deleted);
                buttonPressed();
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
                    if(showingResult) {
                        mainExpression.setLength(0);
                        expressionUI.setText(convertToUI());
                    }
                    currentPosition= expressionUI.getSelectionStart();
                    mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),String.valueOf(num));
                    expressionUI.setText(convertToUI());
                    expressionUI.setSelection(++currentPosition);
                    buttonPressed();
                }
            });
        }
        //operators
        findViewById(R.id.main_equal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buttonPressed();
                calculate();
            }
        });
        findViewById(R.id.main_plus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperator(getResources().getString(R.string.add));
            }
        });
        findViewById(R.id.main_sub).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperator(getResources().getString(R.string.sub));
            }
        });
        findViewById(R.id.main_multi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperator(getResources().getString(R.string.mul));
            }
        });
        findViewById(R.id.main_divide).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperator(getResources().getString(R.string.divide));
            }
        });
       /* findViewById(R.id.main_sqrt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition= expressionUI.getSelectionEnd();
                mainExpression.insert(currentPosition++,getResources().getString(R.string.sqrt));
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition);
                Log.i(TAG, "onClick: position"+currentPosition);
            }
        });
        findViewById(R.id.main_power).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition= expressionUI.getSelectionEnd();
                mainExpression.insert(currentPosition++,getResources().getString(R.string.power));
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition);
                Log.i(TAG, "onClick: position"+currentPosition);
            }
        });
        findViewById(R.id.main_factorial).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition= expressionUI.getSelectionEnd();
                mainExpression.insert(currentPosition++,getResources().getString(R.string.factorial));
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition);
                Log.i(TAG, "onClick: position"+currentPosition);
            }
        });
        findViewById(R.id.main_percent).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition= expressionUI.getSelectionEnd();
                mainExpression.insert(currentPosition++,getResources().getString(R.string.percent));
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition);
                Log.i(TAG, "onClick: position"+currentPosition);
            }
        });*/
        //further consideration:check opening from starts
//        findViewById(R.id.main_parenthesis).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                currentPosition= expressionUI.getSelectionEnd();
//                mainExpression.insert(currentPosition++,"(");
//                expressionUI.setText(convertToUI());
//                expressionUI.setSelection(currentPosition);
//                Log.i(TAG, "onClick: position"+currentPosition);
//            }
//        });
        findViewById(R.id.main_dot);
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
/*        for(int i=0;i<temp.length();i++) {
            if(isNumber(temp.charAt(i))&&(i==0||!isNumber(temp.charAt(i-1)))) {
                int numberLength = getNumbersLength(i)-1;
                for(int j=1;j<=numberLength/3;j++) {
                    temp.insert(i+numberLength-j*3+1,',');
                    currentPosition++;
                }
            }
        }*/

        return temp.toString();
    }
    private boolean isNumber(char c) {
        return (c >= '0' && c <= '9');
    }
    private void insertOperator(String operator) {
        boolean isSub = operator.equals(getResources().getString(R.string.sub));
        currentPosition= expressionUI.getSelectionStart();
        if(currentPosition==0) {
            if(isSub) {
                Log.i(TAG, "insertOperator: position=0");
                mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),operator);
                currentPosition++;
            }
        }
        else if (operatorSet.contains(String.valueOf(mainExpression.charAt(currentPosition-1)))) {
            char preOperator = mainExpression.charAt(currentPosition-1);
            Log.i(TAG, "insertOperator: pre operator detected "+preOperator);
            if(!isSub&&preOperator=='–'&&(currentPosition-1==0||operatorSet.contains(String.valueOf(mainExpression.charAt(currentPosition-2))))) {
                mainExpression.delete(--currentPosition,expressionUI.getSelectionEnd());
                Log.i(TAG, "insertOperator: pre operator -");
            }
            else if(isSub&&preOperator!='–'&&preOperator!='+') {
                mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),operator);
                currentPosition++;
            }
            else {
                mainExpression.replace(expressionUI.getSelectionStart()-1,expressionUI.getSelectionEnd(),operator);
            }
        }
        else {
            mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),operator);
            currentPosition++;
        }
        expressionUI.setText(convertToUI());
        expressionUI.setSelection(currentPosition);
        buttonPressed();
    }
    private void calculate() {
        mainExpression.setLength(0);
        TextView hint = findViewById(R.id.main_result_hint);
        mainExpression.append(hint.getText());
        expressionUI.setText(convertToUI());
        expressionUI.setSelection(mainExpression.length());
        showingResult=true;
        hint.setText(null);
    }
    private void buttonPressed() {
        showingResult=false;
        Queue<String> currentExQueue = EquationConverter.infixToPostfix(mainExpression.toString());
        Stack<String> numbers = new Stack<>();
        double tempRes;
        TextView hint = findViewById(R.id.main_result_hint);
        DecimalFormat df = new DecimalFormat("0.#########E0");
        try {
            for(String i: currentExQueue) {
                if(!operatorSet.contains(i)) {
                    numbers.push(i);
                }
                else {
                    double b=Double.parseDouble(numbers.pop());
                    double a=Double.parseDouble(numbers.pop());
                    if(i.contains("+")) {
                        tempRes=a+b;
                        numbers.push(String.valueOf(tempRes));
                    } else if (i.contains("–")) {
                        tempRes=a-b;
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if (i.contains("×")) {
                        tempRes=a*b;
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if (i.contains("÷")) {
                        tempRes=a/b;
                        numbers.push(String.valueOf(tempRes));
                    }
                }
            }
            readyToCalculate=true;
            resultHint = Double.parseDouble(numbers.pop());
            if(resultHint%1==0&&Math.abs(resultHint)<= 999999999) {
                long res = (long) resultHint;
                hint.setText(String.valueOf(res));
            }
             else {
                hint.setText(df.format(resultHint));
            }

        } catch (Exception e) {
            readyToCalculate=false;
            hint.setText(null);
        }


    }

/*
    private int getNumbersLength(int start) {
        int length =0;
        for(int i=start;i<mainExpression.length();i++) {
            if(isNumber(mainExpression.charAt(i))){
                length++;
            }
        }
        return length;
    }
*/

}