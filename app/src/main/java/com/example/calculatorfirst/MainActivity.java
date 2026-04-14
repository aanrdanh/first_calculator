package com.example.calculatorfirst;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.transition.AutoTransition;
import android.transition.Slide;
import android.transition.TransitionManager;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.calculatorfirst.history.Equation;
import com.example.calculatorfirst.history.HistoryAdapter;
import com.example.calculatorfirst.history.HistoryManager;
import com.example.calculatorfirst.mechanic.EquationConverter;
import com.example.calculatorfirst.mechanic.MathEngine;
import com.example.calculatorfirst.theme.ChooseThemeActivity;
import com.example.calculatorfirst.user_interface.CalculatorButtonView;
import com.example.calculatorfirst.user_interface.TokenSpan;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Queue;
import java.util.Stack;

public class MainActivity extends AppCompatActivity implements HistoryAdapter.OnItemClickListener {
    private final String TAG="MainActivity";
    private boolean unitIsRad=true;
    private boolean isInverse=false;
    private boolean extending=false, showingHistory=false;
    private boolean showingResult = false;
    private boolean readyToCalculate=false;
    private HistoryManager historyManager;
    CalculatorButtonView numberButtons[]= new CalculatorButtonView[10];
    String monoOperators="√(arcsin(arccos(arctan(ln(log(exp(!%²";
    String preOperators="√(";
    String inOperators="+–×÷^";
    String postOperators="!%²";
    String operatorSet="+–×÷^√(arcsin(arccos(arctan(ln(log(exp(!%²";
    EditText expressionUI;
    TextView hint;
    View history;
    RecyclerView recyclerHistory;
    HistoryAdapter historyAdapter;
    ArrayList<Equation> historyEquations = new ArrayList<>();
    int currentPosition;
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
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        afterCreateActivity();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideKeyboard(this);
        setTheme();
    }

    private void afterCreateActivity() {
        //extension button
        findViewById(R.id.main_extension_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextView textView = findViewById(R.id.main_extension_button_direction);
                ConstraintSet set = new ConstraintSet();
                set.clone((ConstraintLayout) findViewById(R.id.main_buttons));
                if(extending) {
                    if(!showingHistory){
                        textView.setText(R.string.extension_down);
                        set.setDimensionRatio(R.id.main_basic_buttons, "4:5");
                        set.applyTo(findViewById(R.id.main_buttons));
                    }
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
                currentPosition=0;
                calculate();
            }
        });
        findViewById(R.id.main_backspace).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int deleted=0;
                Editable text = expressionUI.getText();
                currentPosition=expressionUI.getSelectionEnd();
                //check if there's span in selection
                TokenSpan[] spans = text.getSpans(expressionUI.getSelectionStart() - 1, expressionUI.getSelectionStart()+1, TokenSpan.class);
                if(currentPosition>0&&expressionUI.getSelectionStart()==expressionUI.getSelectionEnd()){
                    if (spans.length > 0) {
                        int spanStart = text.getSpanStart(spans[0]);
                        int spanEnd = text.getSpanEnd(spans[0]);
                        // Xóa sạch cả vùng mà Token đó chiếm giữ
                        mainExpression.delete(spanStart, spanEnd);
                        deleted = spanEnd - spanStart;
                    }
                    else {
                    mainExpression.deleteCharAt(currentPosition-1);
                    deleted=1;
                    }
                }
                else {
                    int deleteStart=expressionUI.getSelectionStart();
                    if (spans.length > 0) {
                        int firstSelected=0;
                        if(text.getSpanEnd(spans[firstSelected])==deleteStart) firstSelected++;
                        int spanStart = text.getSpanStart(spans[firstSelected]);
                        int spanEnd = text.getSpanEnd(spans[firstSelected]);
                        // Xóa sạch cả vùng mà Token đó chiếm giữ
                        deleteStart=spanStart;
                        currentPosition=Integer.max(spanEnd,currentPosition);
                    }
                    mainExpression.delete(deleteStart,currentPosition);
                    deleted=currentPosition-deleteStart;
                }
                expressionUI.setText(convertToUI());
                expressionUI.setSelection(currentPosition-deleted);
                currentPosition=expressionUI.getSelectionEnd();
                calculate();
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
                insertDot();
            }
        });

        //operators
        findViewById(R.id.main_equal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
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
                    calculatorButtonView.setButtonText("cos");
                    calculatorButtonView = findViewById(R.id.main_tan);
                    calculatorButtonView.setButtonText("tan");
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
                boolean isUpdating=false;
                if(isUpdating) return;
                isUpdating=true;
                TokenSpan.tokenize(s);
                isUpdating=false;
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

        //history
        historyManager=new HistoryManager(this);
        historyEquations.addAll(historyManager.getEquations());
        history=findViewById(R.id.main_history);
        recyclerHistory=findViewById(R.id.main_history_recycler);
        historyAdapter = new HistoryAdapter(historyEquations);
        historyAdapter.setOnItemClickListener(this);
        recyclerHistory.setAdapter(historyAdapter);
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false));
        findViewById(R.id.main_open_history).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConstraintSet set = new ConstraintSet();
                set.clone((ConstraintLayout) findViewById(R.id.main_buttons));
                AutoTransition transition = new AutoTransition();
                View currentExpression=findViewById(R.id.current_expression);
                if(showingHistory) {
                    currentExpression.setVisibility(GONE);
                    transition.setDuration(300);
                    TransitionManager.beginDelayedTransition(findViewById(android.R.id.content), transition);
                    history.setVisibility(GONE);
                    findViewById(R.id.main_open_history).setBackground(null);
                    if(!extending){
                        set.setDimensionRatio(R.id.main_basic_buttons, "4:5");
                        set.applyTo(findViewById(R.id.main_buttons));
                    }
                    showingHistory=false;
                }
                else {
                    transition.setDuration(300);
                    TransitionManager.beginDelayedTransition(findViewById(android.R.id.content), transition);
                    set.setDimensionRatio(R.id.main_basic_buttons,null);
                    set.applyTo(findViewById(R.id.main_buttons));
                    history.setVisibility(VISIBLE);
                    findViewById(R.id.main_open_history).setBackgroundResource(R.drawable.history_background);
                    currentExpression.setVisibility(VISIBLE);
                    showingHistory=true;
                }
            }
        });

        //setting
        findViewById(R.id.main_open_setting).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View mainSetting = findViewById(R.id.main_setting);
                if(mainSetting.getVisibility()==VISIBLE) {
                    mainSetting.setVisibility(GONE);
                }
                else {
                    mainSetting.setVisibility(VISIBLE);
                }
            }
        });
        findViewById(R.id.main_setting_history).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.main_setting).setVisibility(GONE);
                findViewById(R.id.main_open_history).callOnClick();
            }
        });
        findViewById(R.id.main_setting_theme).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.main_setting).setVisibility(GONE);
                Intent intent = new Intent(MainActivity.this, ChooseThemeActivity.class);
                startActivity(intent);
            }
        });
        findViewById(R.id.main_setting_privacy).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.main_setting).setVisibility(GONE);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.hbomax.com/privacy"));
                startActivity(intent);
            }
        });
        findViewById(R.id.main_setting_feedback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.main_setting).setVisibility(GONE);
                Toast.makeText(getApplicationContext(), "Thanks for you feedback!", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.main_setting_help).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.main_setting).setVisibility(GONE);
                Toast.makeText(getApplicationContext(), "Help arrived!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private String convertToUI() {
        //remove old ,
        StringBuilder temp=new StringBuilder(mainExpression);
        for (int i=0;i<temp.length();i++){
            if(temp.charAt(i)==','){
                if(i<currentPosition) currentPosition--;
                temp.deleteCharAt(i);
            }
        }
        int count=0;
        //convert all numbers -> numbers with ,
        for(int i=temp.length()-1;i>=0;i--) {
            if(i>0&&isNumber(temp.charAt(i))&&isNumber(temp.charAt(i-1))) {
                count++;
                if(count==3) {
                    temp.insert(i,",");
                    count-=3;
                    if(i<currentPosition) currentPosition++;
                    Log.i(TAG, "convertToUI: position = "+currentPosition);
                }
            }
            else if(temp.charAt(i)=='.') {
                count=0;
                if(i<temp.length()-1){
                    int j = i + 1;
                    if (temp.charAt(j) == ',') {
                        if (i < currentPosition) currentPosition--;
                        temp.deleteCharAt(j + 1);
                        j++;
                    }
                    while (isNumber(temp.charAt(j))&&j<temp.length()-1) {
                        if (temp.charAt(j + 1) == ',') {
                            if (i < currentPosition) currentPosition--;
                            temp.deleteCharAt(j + 1);
                        }
                        j++;
                    }
                }
            }
            else {
                count=0;
            }
        }
        mainExpression.setLength(0);
        mainExpression.append(temp);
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
        else if (inOperators.contains(String.valueOf(mainExpression.charAt(currentPosition-1)))||preOperators.contains(String.valueOf(mainExpression.charAt(currentPosition-1)))) {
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
            else if(!monoOperators.contains(preOperators)) {
                mainExpression.replace(expressionUI.getSelectionStart()-1,expressionUI.getSelectionEnd(),operator);
            }
        }
        else {
            mainExpression.replace(expressionUI.getSelectionStart(),expressionUI.getSelectionEnd(),operator);
            currentPosition++;
        }
        expressionUI.setText(convertToUI());
        expressionUI.setSelection(currentPosition);
        calculate();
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
        calculate();
    }
    private void insertDot() {
        Log.i(TAG, "insertDot: current position="+currentPosition);
        int i=currentPosition-1;
        try {
            if (i >= 0) {
                while (i>=0&&isNumber(mainExpression.charAt(i))) {
                    i--;
                    Log.i(TAG, "insertDot: i=" + i);
                }
                if (i >= 0 && mainExpression.charAt(i) == '.') {
                    return;
                }
                i=currentPosition;
                while (i<mainExpression.length()&&(isNumber(mainExpression.charAt(i))||mainExpression.charAt(i)==',')){
                    i++;
                }
                if(i<mainExpression.length()&&mainExpression.charAt(i)=='.') {
                    return;
                }
            }
            insertOperand(getResources().getString(R.string.dot));
            calculate();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        calculate();
    }
    private void showResult() {
        //add old equation to history
        updateHistory();
        //show result
        mainExpression.setLength(0);
        mainExpression.append(hint.getText());
        expressionUI.setText(convertToUI());
        expressionUI.setSelection(mainExpression.length());
        showingResult=true;
        hint.setText(null);
    }
    //migrate most to equation converter or some new mechanic class
    private void calculate() {
        //button pressed
        showingResult=false;
        //convert to elements in postfix order
        Queue<String> currentExQueue = EquationConverter.infixToPostfix(mainExpression.toString());
        if(currentExQueue==null) {
            showError("Wrong Format!");
            return;
        }
        for(String i: currentExQueue) {
            Log.i(TAG, "buttonPressed: "+i);
        }
        Stack<String> operands = new Stack<>();
        double tempRes;
        DecimalFormat df = new DecimalFormat("0.#########E0");
        try {
            for(String i: currentExQueue) {
                //check if operand
                if(!operatorSet.contains(i)||("e".contains(i))) {
                    if("e".contains(i)) {
                        operands.push(String.valueOf(Math.E));
                    }
                    else if(getResources().getString(R.string.pi).contains(i)) {
                        operands.push(String.valueOf(Math.PI));
                    }
                    else {
                        operands.push(i);
                    }
                    Log.i(TAG, "buttonPressed: number "+i);
                }
                //make new function
                else if (monoOperators.contains(i)) {
                    Number a= MathEngine.convertToSmartNumber(operands.pop());
                    if (i.contains("!")) {
                        if(!(a instanceof BigInteger)){
                            showError("Wrong Format!");
                            return;
                        }
                        else if(((BigInteger) a).compareTo(BigInteger.valueOf(100))>0){
                            showError("Out Of Bound Error!");
                        }
                        else{
                            int b = a.intValue();
                            operands.push(MathEngine.factorialLarge(b));
                        }
                    }
                    else if (i.contains("²")) {
                        operands.push(String.valueOf(MathEngine.square(a)));
                    }
                    else {
                        tempRes=a.doubleValue();
                        if(i.contains("√")) {
                            tempRes = Math.sqrt(tempRes);
                            operands.push(String.valueOf(tempRes));
                        }
                        else if (i.contains("%")) {
                            tempRes=tempRes/100;
                            operands.push(String.valueOf(tempRes));

                        }
                        else if (i.contains("sin")) {
                            if(i.contains("arc")) {
                                if(tempRes>1||tempRes<-1) {
                                    showError("Domain Error!");
                                    return;
                                }
                                else {
                                    tempRes=Math.asin(tempRes);
                                    if(!unitIsRad) {
                                        tempRes=tempRes/Math.PI*180;
                                    }
                                    operands.push(String.valueOf(tempRes));
                                }
                            }
                            else {
                                if(!unitIsRad) {
                                    tempRes=tempRes*Math.PI/180;
                                }
                                tempRes=Math.sin(tempRes);
                                operands.push(String.valueOf(tempRes));
                            }
                        }
                        else if (i.contains("cos")) {
                            if(i.contains("arc")) {
                                if(tempRes>1||tempRes<-1) {
                                    showError("Domain Error!");
                                    return;
                                }
                                else {
                                    tempRes=Math.acos(tempRes);
                                    if(!unitIsRad) {
                                        tempRes=tempRes/Math.PI*180;
                                    }
                                    operands.push(String.valueOf(tempRes));
                                }
                            }
                            else {
                                if(!unitIsRad) {
                                    tempRes=tempRes*Math.PI/180;
                                }
                                tempRes=Math.cos(tempRes);
                                operands.push(String.valueOf(tempRes));
                            }
                        }
                        else if (i.contains("tan")) {
                            if(i.contains("arc")) {
                                if(tempRes>1||tempRes<-1) {
                                    showError("Domain Error!");
                                    return;
                                }
                                else {
                                    tempRes=Math.atan(tempRes);
                                    if(!unitIsRad) {
                                        tempRes=tempRes/Math.PI*180;
                                    }
                                    operands.push(String.valueOf(tempRes));
                                }
                            }
                            else {
                                if(!unitIsRad) {
                                    tempRes=tempRes*Math.PI/180;
                                }
                                tempRes=Math.tan(tempRes);
                                operands.push(String.valueOf(tempRes));
                            }
                        }
                        else if (i.contains("ln")) {
                            tempRes=Math.log(tempRes);
                            operands.push(String.valueOf(tempRes));
                        }
                        else if (i.contains("log")) {
                            tempRes=Math.log10(tempRes);
                            operands.push(String.valueOf(tempRes));
                        }
                        else if (i.contains("exp")) {
                            tempRes=Math.exp(tempRes);
                            operands.push(String.valueOf(tempRes));
                        }

                    }
                }
                else {
                    Number b=MathEngine.convertToSmartNumber(operands.pop());
                    Number a=MathEngine.convertToSmartNumber(operands.pop());
                    if(i.contains("^")) {
                        if(MathEngine.pow(a,b)!=null) {
                            operands.push(String.valueOf(MathEngine.pow(a,b)));
                        }
                        else {
                            showError("Out Of Bound!");
                        }
                    }
                    if(i.contains("+")) {
                        if(MathEngine.add(a,b)!=null) {
                            operands.push(String.valueOf(MathEngine.add(a,b)));
                        }
                        else {
                            showError("Out Of Bound!");
                        }
                    }
                    else if (i.contains("–")) {
                        if(MathEngine.sub(a,b)!=null) {
                            operands.push(String.valueOf(MathEngine.sub(a,b)));
                        }
                        else {
                            showError("Out Of Bound!");
                        }                    }
                    else if (i.contains("×")) {
                        if(MathEngine.mul(a,b)!=null) {
                            operands.push(String.valueOf(MathEngine.mul(a,b)));
                        }
                        else {
                            showError("Out Of Bound!");
                        }                     }
                    else if (i.contains("÷")) {
                        if(MathEngine.div(a,b)!=null) {
                            operands.push(String.valueOf(MathEngine.div(a,b)));
                        }
                        else {
                            showError("Out Of Bound!");
                        }
                    }
                }
            }
            readyToCalculate=true;
            Number n = MathEngine.convertToSmartNumber(operands.pop());
            hint.setText(MathEngine.prettyPrint(n));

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
    private void updateHistory() {
        Equation curEquation = new Equation(mainExpression.toString(),hint.getText().toString());
        historyEquations.add(curEquation);
        historyManager.addEquations(curEquation);
        historyAdapter.refresh(historyEquations);
    }
    private boolean isNumber(char c) {
        return ((c>='0'&&c<='9'));
    }
    public static void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        if (view == null) view = activity.getWindow().getDecorView();
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(activity.getWindow(), view);
        insetsController.hide(WindowInsetsCompat.Type.ime());
        Log.i("hideKeyboard", "hideKeyboard: hidden");
    }
    public void setTheme() {
        View background,indicator;
        ImageView historyb,setting;
        CalculatorButtonView operators[]=new CalculatorButtonView[6];
        CalculatorButtonView numbers[]=new CalculatorButtonView[12];
        CalculatorButtonView extensions[]=new CalculatorButtonView[12];
        CalculatorButtonView ac,equal,extension_button;
        background=findViewById(R.id.main);
        indicator=findViewById(R.id.main_indicator);
        operators[0]=findViewById(R.id.main_parentheses);
        operators[1]=findViewById(R.id.main_percent);
        operators[2]=findViewById(R.id.main_divide);
        operators[3]=findViewById(R.id.main_multi);
        operators[4]=findViewById(R.id.main_sub);
        operators[5]=findViewById(R.id.main_plus);
        numbers[0]=findViewById(R.id.main_0);
        numbers[1]=findViewById(R.id.main_1);
        numbers[2]=findViewById(R.id.main_2);
        numbers[3]=findViewById(R.id.main_3);
        numbers[4]=findViewById(R.id.main_4);
        numbers[5]=findViewById(R.id.main_5);
        numbers[6]=findViewById(R.id.main_6);
        numbers[7]=findViewById(R.id.main_7);
        numbers[8]=findViewById(R.id.main_8);
        numbers[9]=findViewById(R.id.main_9);
        numbers[10]=findViewById(R.id.main_dot);
        numbers[11]=findViewById(R.id.main_backspace);
        extension_button=findViewById(R.id.main_extension_button);
        ac=findViewById(R.id.main_ac);
        equal=findViewById(R.id.main_equal);
        extensions[0]=findViewById(R.id.main_sqrt);
        extensions[1]=findViewById(R.id.main_pi);
        extensions[2]=findViewById(R.id.main_power);
        extensions[3]=findViewById(R.id.main_factorial);
        extensions[4]=findViewById(R.id.main_deg_unit);
        extensions[5]=findViewById(R.id.main_sin);
        extensions[6]=findViewById(R.id.main_cos);
        extensions[7]=findViewById(R.id.main_tan);
        extensions[8]=findViewById(R.id.main_inverse);
        extensions[9]=findViewById(R.id.main_e);
        extensions[10]=findViewById(R.id.main_ln);
        extensions[11]=findViewById(R.id.main_log);
        historyb=findViewById(R.id.main_open_history);
        setting=findViewById(R.id.main_open_setting);
        ChooseThemeActivity.chooseTheme(this,ChooseThemeActivity.currentTheme,ac,equal,extension_button,operators,numbers,extensions,background,history,indicator,historyb,setting);
    }

    //load expression from history
    @Override
    public void onItemClickExpression(Equation equation) {
        Log.i(TAG, "onItemClickExpression: clicked");
        if(mainExpression.length()==0) {
            insertOperand(equation.getExpression());
        }
        else {
            insertOperand("("+equation.getExpression()+")");
        }
    }
    //load result from history
    @Override
    public void onItemClickResult(Equation equation) {
        Log.i(TAG, "onItemClickResult: clicked");
        if(mainExpression.length()==0) {
            insertOperand(equation.getResult());
        }
        else {
            insertOperand("("+equation.getResult()+")");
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