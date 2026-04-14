package com.example.calculatorfirst.theme;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.calculatorfirst.R;
import com.example.calculatorfirst.user_interface.CalculatorButtonView;

public class ChooseThemeActivity extends AppCompatActivity {
    View background,indicator,historyBack;
    ImageView history,setting;
    CalculatorButtonView operators[]=new CalculatorButtonView[6];
    CalculatorButtonView numbers[]=new CalculatorButtonView[12];
    CalculatorButtonView extensions[]=new CalculatorButtonView[12];
    CalculatorButtonView ac,equal,extension_button;
    public static int currentTheme=0;
    private static final int colorPalette[][] = {{R.color.ac_button,R.color.ac_text,R.color.equal_button,R.color.equal_text,R.color.operator,R.color.number_button,R.color.number_text,R.color.background,R.color.history_back,R.color.extension,R.color.indicator},{R.color.ac_button2,R.color.ac_text2,R.color.equal_button2,R.color.equal_text2,R.color.operator2,R.color.number_button2,R.color.number_text2,R.color.background2,R.color.history_back2,R.color.extension2,R.color.indicator2},{R.color.ac_button3,R.color.ac_text3,R.color.equal_button3,R.color.equal_text3,R.color.operator3,R.color.number_button3,R.color.number_text3,R.color.background3,R.color.history_back3,R.color.extension3,R.color.indicator3}};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_theme);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.theme_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        afterCreate();
        findViewById(R.id.theme_0).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chooseTheme(ChooseThemeActivity.this,0,ac,equal,extension_button,operators,numbers,extensions,background,historyBack,indicator,history,setting);
                currentTheme=0;
            }
        });
        findViewById(R.id.theme_1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chooseTheme(ChooseThemeActivity.this,1,ac,equal,extension_button,operators,numbers,extensions,background,historyBack,indicator,history,setting);
                currentTheme=1;
            }
        });
        findViewById(R.id.theme_2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chooseTheme(ChooseThemeActivity.this,2,ac,equal,extension_button,operators,numbers,extensions,background,historyBack,indicator,history,setting);
                currentTheme=2;
            }
        });
        findViewById(R.id.theme_finish).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void afterCreate() {
        background=findViewById(R.id.theme_preview);
        indicator=findViewById(R.id.preview_indicator);
        operators[0]=findViewById(R.id.preview_parentheses);
        operators[1]=findViewById(R.id.preview_percent);
        operators[2]=findViewById(R.id.preview_divide);
        operators[3]=findViewById(R.id.preview_multi);
        operators[4]=findViewById(R.id.preview_sub);
        operators[5]=findViewById(R.id.preview_plus);
        numbers[0]=findViewById(R.id.preview_0);
        numbers[1]=findViewById(R.id.preview_1);
        numbers[2]=findViewById(R.id.preview_2);
        numbers[3]=findViewById(R.id.preview_3);
        numbers[4]=findViewById(R.id.preview_4);
        numbers[5]=findViewById(R.id.preview_5);
        numbers[6]=findViewById(R.id.preview_6);
        numbers[7]=findViewById(R.id.preview_7);
        numbers[8]=findViewById(R.id.preview_8);
        numbers[9]=findViewById(R.id.preview_9);
        numbers[10]=findViewById(R.id.preview_dot);
        numbers[11]=findViewById(R.id.preview_backspace);
        extension_button=findViewById(R.id.preview_extension_button);
        ac=findViewById(R.id.preview_ac);
        equal=findViewById(R.id.preview_equal);
        extensions[0]=findViewById(R.id.preview_sqrt);
        extensions[1]=findViewById(R.id.preview_pi);
        extensions[2]=findViewById(R.id.preview_power);
        extensions[3]=findViewById(R.id.preview_factorial);
        extensions[4]=findViewById(R.id.preview_deg_unit);
        extensions[5]=findViewById(R.id.preview_sin);
        extensions[6]=findViewById(R.id.preview_cos);
        extensions[7]=findViewById(R.id.preview_tan);
        extensions[8]=findViewById(R.id.preview_inverse);
        extensions[9]=findViewById(R.id.preview_e);
        extensions[10]=findViewById(R.id.preview_ln);
        extensions[11]=findViewById(R.id.preview_log);
        history=findViewById(R.id.preview_open_history);
        setting=findViewById(R.id.preview_open_setting);
        historyBack=findViewById(R.id.preview_history);
    }
    //background indicator(tint)
    //operators equal ac number extension_butt extension
    public static void chooseTheme(Context context, int theme,
                                   CalculatorButtonView ac,
                                   CalculatorButtonView equal,
                                   CalculatorButtonView extension_button,
                                   CalculatorButtonView operators[],
                                   CalculatorButtonView numbers[],
                                   CalculatorButtonView extensions[],
                                   View background, View historyBack,
                                   View indicator,
                                   ImageView history,
                                   ImageView setting) {
        ac.setButtonBackground(colorPalette[theme][0]);
        ac.setButtonTextColor(colorPalette[theme][1]);
        equal.setButtonBackground(colorPalette[theme][2]);
        equal.setButtonTextColor(colorPalette[theme][3]);
        for (CalculatorButtonView operator : operators) {
            operator.setButtonBackground(colorPalette[theme][4]);
        }
        for (CalculatorButtonView number : numbers) {
            number.setButtonBackground(colorPalette[theme][5]);
            number.setButtonTextColor(colorPalette[theme][6]);
        }
        setTint(context,history,colorPalette[theme][6]);
        setTint(context,setting, colorPalette[theme][6]);
        background.setBackgroundResource(colorPalette[theme][7]);
        for (CalculatorButtonView extension:extensions) {
            extension.setButtonBackground(colorPalette[theme][7]);
        }
        historyBack.setBackgroundResource(colorPalette[theme][8]);
        extension_button.setButtonBackground(colorPalette[theme][9]);
        setBackgroundTint(context,indicator,colorPalette[theme][10]);
    }
    public static void setBackgroundTint(Context context, View v, int id) {
        v.setBackgroundTintList(ContextCompat.getColorStateList(context, id));
    }
    public static void setTint(Context context, ImageView v, int id) {
        v.setImageTintList(ContextCompat.getColorStateList(context, id));
    }}