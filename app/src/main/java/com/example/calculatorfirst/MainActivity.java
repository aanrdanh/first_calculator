package com.example.calculatorfirst;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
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
import com.example.calculatorfirst.user_interface.TokenSpan;

import org.w3c.dom.Text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Queue;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {
    private final String TAG="MainActivity";
    private boolean unitIsRad=true;
    private boolean isInverse=false;
    private boolean extending=false;
    private boolean showingResult = false;
    private boolean readyToCalculate=false;
    CalculatorButtonView numberButtons[]= new CalculatorButtonView[10];
    String operatorSet="+–×÷^√(sin(cos(tan(ln(log(exp(!%²";
    EditText expressionUI;
    TextView hint;
    int currentPosition;
    double resultHint;
    private final StringBuilder mainExpression = new StringBuilder();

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
                    insertOperand(String.valueOf(num));
                }
            });
        }
        findViewById(R.id.main_dot).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperand(getResources().getString(R.string.dot));
            }
        });
        //operators
        findViewById(R.id.main_equal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buttonPressed();
                if(readyToCalculate) showResult();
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
        findViewById(R.id.main_sqrt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("²");
                }
                else insertOperand(getResources().getString(R.string.sqrt));
            }
        });
        findViewById(R.id.main_power).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperator(getResources().getString(R.string.power));
            }
        });
        findViewById(R.id.main_factorial).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperand(getResources().getString(R.string.factorial));
            }
        });
        findViewById(R.id.main_percent).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperand(getResources().getString(R.string.percent));
            }
        });
        //further consideration:check opening from starts
        findViewById(R.id.main_parentheses).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertParentheses();
            }
        });
        //extensions
        CalculatorButtonView degUnit = findViewById(R.id.main_deg_unit);
        degUnit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(unitIsRad) {
                    degUnit.setButtonText(getResources().getString(R.string.deg));
                    unitIsRad=false;
                }
                else {
                    degUnit.setButtonText(getResources().getString(R.string.rad));
                    unitIsRad=true;
                }
            }
        });
        findViewById(R.id.main_inverse).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!isInverse) {
                    CalculatorButtonView calculatorButtonView = findViewById(R.id.main_sin);
                    calculatorButtonView.setButtonText("sin⁻¹");
                    calculatorButtonView = findViewById(R.id.main_cos);
                    calculatorButtonView.setButtonText("cos⁻¹");
                    calculatorButtonView = findViewById(R.id.main_tan);
                    calculatorButtonView.setButtonText("tan⁻¹");
                    calculatorButtonView = findViewById(R.id.main_ln);
                    calculatorButtonView.setButtonText("eˣ");
                    calculatorButtonView = findViewById(R.id.main_log);
                    calculatorButtonView.setButtonText("10ˣ");
                    calculatorButtonView = findViewById(R.id.main_sqrt);
                    calculatorButtonView.setButtonText(getResources().getString(R.string.square));
                    isInverse=true;
                }
                else {
                    CalculatorButtonView calculatorButtonView = findViewById(R.id.main_sin);
                    calculatorButtonView.setButtonText("sin");
                    calculatorButtonView = findViewById(R.id.main_cos);
                    calculatorButtonView.setButtonText("cos⁻¹");
                    calculatorButtonView = findViewById(R.id.main_tan);
                    calculatorButtonView.setButtonText("tan⁻¹");
                    calculatorButtonView = findViewById(R.id.main_ln);
                    calculatorButtonView.setButtonText(getResources().getString(R.string.ln));
                    calculatorButtonView = findViewById(R.id.main_log);
                    calculatorButtonView.setButtonText(getResources().getString(R.string.log));
                    calculatorButtonView = findViewById(R.id.main_sqrt);
                    calculatorButtonView.setButtonText(getResources().getString(R.string.sqrt));
                    isInverse=false;
                }
            }
        });
        findViewById(R.id.main_pi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperand(getResources().getString(R.string.pi));
            }
        });
        findViewById(R.id.main_sin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("arcsin(");
                }
                else {
                    insertOperand(getResources().getString(R.string.sin)+"(");
                }
            }
        });
        findViewById(R.id.main_cos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("arccos(");
                }
                else {
                    insertOperand(getResources().getString(R.string.cos)+"(");
                }
            }
        });
        findViewById(R.id.main_tan).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("arctan(");
                }
                else {
                    insertOperand(getResources().getString(R.string.tan)+"(");
                }
            }
        });
        findViewById(R.id.main_e).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertOperand(getResources().getString(R.string.e));
            }
        });
        findViewById(R.id.main_ln).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("exp(");
                }
                else {
                    insertOperand(getResources().getString(R.string.ln)+"(");
                }
            }
        });
        findViewById(R.id.main_log).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isInverse) {
                    insertOperand("10^");
                }
                else {
                    insertOperand(getResources().getString(R.string.log)+"(");
                }
            }
        });

        // edit text autosize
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
        hint=findViewById(R.id.main_result_hint);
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
            else if(preOperator!='√'&&preOperator!='(') {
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
    private void insertOperand(String operand) {
        if(showingResult&&isLeftAssociative(operand.charAt(operand.length()-1))) {
            mainExpression.setLength(0);
            expressionUI.setText(convertToUI());
        }
        currentPosition= expressionUI.getSelectionStart();
        mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),operand);
        expressionUI.setText(convertToUI());
        expressionUI.setSelection(currentPosition+=operand.length());
        buttonPressed();
    }
    private void insertParentheses () {
        if(showingResult) {
            mainExpression.setLength(0);
            expressionUI.setText(convertToUI());
        }
        else {
            currentPosition= expressionUI.getSelectionStart();
            if(currentPosition==0||operatorSet.contains(String.valueOf(mainExpression.charAt(currentPosition-1)))) {
                mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),"(");
                currentPosition++;
            }
            else {
                int countOpening=0;
                for(int i=0;i<currentPosition;i++) {
                    if(mainExpression.charAt(i)=='(') countOpening++;
                    else if (mainExpression.charAt(i)==')') countOpening--;
                }
                if(countOpening>0) {
                    mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),")");
                    currentPosition++;
                }
                else {
                    mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),"(");
                    currentPosition++;
                }

            }
            expressionUI.setText(convertToUI());
            expressionUI.setSelection(currentPosition);
        }
        buttonPressed();
    }
    private void showResult() {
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
        if(currentExQueue==null) {
            showError("Wrong Format!");
            return;
        }
        for(String i: currentExQueue) {
            Log.i(TAG, "buttonPressed: "+i);
        }
        Stack<String> numbers = new Stack<>();
        double tempRes;
        DecimalFormat df = new DecimalFormat("0.#########E0");
        try {
            for(String i: currentExQueue) {
                if(!operatorSet.contains(i)) {
                    numbers.push(i);
                    Log.i(TAG, "buttonPressed: numbers"+i);
                    //exception for e and pi
                }
                //use BigInteger for integer value
                //make new function
                else if ("√(sin(cos(tan(ln(log(exp(!%²".contains(i)) {
                    double a=Double.parseDouble(numbers.pop());
                    if(i.contains("√")) {
                        tempRes = Math.sqrt(a);
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if (i.contains("!")) {
                        if(a%1!=0) {
                            showError("Wrong Format!");
                            return;
                        }
                        int b= (int) a;
                        numbers.push(EquationConverter.factorialLarge(b));
                    }
                    else if (i.contains("%")) {
                        tempRes=a/100;
                        numbers.push(String.valueOf(tempRes));

                    }
                    else if (i.contains("²")) {
                        tempRes=a*a;
                        numbers.push(String.valueOf(tempRes));

                    }
                    else if (i.contains("sin")) {
                        if(i.contains("arc")) {
                            if(a>1||a<-1) {
                                showError("Domain Error!");
                                return;
                            }
                            else {
                                tempRes=Math.asin(a);
                                numbers.push(String.valueOf(tempRes));
                            }
                        }
                        else {
                            if(!unitIsRad) {
                                a=a*Math.PI/180;
                            }
                            tempRes=Math.sin(a);
                            numbers.push(String.valueOf(tempRes));
                        }
                    }
                    else if (i.contains("cos")) {
                        if(i.contains("arc")) {
                            if(a>1||a<-1) {
                                showError("Domain Error!");
                                return;
                            }
                            else {
                                tempRes=Math.acos(a);
                                numbers.push(String.valueOf(tempRes));
                            }
                        }
                        else {
                            if(!unitIsRad) {
                                a=a*Math.PI/180;
                            }
                            tempRes=Math.cos(a);
                            numbers.push(String.valueOf(tempRes));
                        }
                    }
                    else if (i.contains("tan")) {
                        if(i.contains("arc")) {
                            if(a>1||a<-1) {
                                showError("Domain Error!");
                                return;
                            }
                            else {
                                tempRes=Math.atan(a);
                                numbers.push(String.valueOf(tempRes));
                            }
                        }
                        else {
                            if(!unitIsRad) {
                                a=a*Math.PI/180;
                            }
                            tempRes=Math.tan(a);
                            numbers.push(String.valueOf(tempRes));
                        }
                    }
                    else if (i.contains("ln")) {
                        tempRes=Math.log(a);
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if (i.contains("log")) {
                        tempRes=Math.log10(a);
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if (i.contains("exp")) {
                        tempRes=Math.exp(a);
                        numbers.push(String.valueOf(tempRes));
                    }
                }
                else {
                    double b=Double.parseDouble(numbers.pop());
                    double a=Double.parseDouble(numbers.pop());
                    if(i.contains("^")) {
                        tempRes=Math.pow(a,b);
                        numbers.push(String.valueOf(tempRes));
                    }
                    else if(i.contains("+")) {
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
            if(Math.abs(resultHint)<= 999999999) {
                if(resultHint%1==0) {
                    long res = (long) resultHint;
                    hint.setText(String.valueOf(res));
                }
                else {
                    hint.setText(String.valueOf(resultHint));
                }
            }
             else {
                hint.setText(df.format(resultHint));
            }

        } catch (Exception e) {
            readyToCalculate=false;
            hint.setText(null);
        }
    }
    private boolean isLeftAssociative(char c) {
        return ((c >= '0' && c <= '9')||c=='.'||c=='√'||c=='e'||c=='('||c=='π');
    }
    private void showError(String errorType) {
        hint.setText(errorType);
    }
/*    public void tokenize(EditText editText) {
        String content = editText.getText().toString();
        SpannableStringBuilder ssb = new SpannableStringBuilder(content);

        String[] tokens = {"sin(", "cos(", "tan(", "log(","ln("};

        for (String token : tokens) {
            int index = content.indexOf(token);
            while (index >= 0) {
                ssb.setSpan(new TokenSpan(),
                        index,
                        index + token.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                index = content.indexOf(token, index + token.length());
            }
        }

        // Đặt lại text cho EditText mà không làm mất vị trí con trỏ
        int selectionStart = editText.getSelectionStart();
        int selectionEnd = editText.getSelectionEnd();
        editText.setText(ssb);
        editText.setSelection(selectionStart, selectionEnd);
    }*/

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