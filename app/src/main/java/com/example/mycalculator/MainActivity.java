package com.example.mycalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

import java.util.Stack;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvDisplay;
    private String dataToCalculate = "";
    private boolean isDegree = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tv_display);

        // Scientific Buttons
        assignId(R.id.btn_sin);
        assignId(R.id.btn_cos);
        assignId(R.id.btn_tan);
        assignId(R.id.btn_log);
        assignId(R.id.btn_rad);
        assignId(R.id.btn_square);
        assignId(R.id.btn_root);
        assignId(R.id.btn_cuberoot);
        assignId(R.id.btn_inv);
        assignId(R.id.btn_percent);
        assignId(R.id.btn_unit);
        assignId(R.id.btn_currency);

        // Standard Buttons
        assignId(R.id.btn_clear);
        assignId(R.id.btn_bracket_open);
        assignId(R.id.btn_bracket_close);
        assignId(R.id.btn_divide);
        assignId(R.id.btn_7);
        assignId(R.id.btn_8);
        assignId(R.id.btn_9);
        assignId(R.id.btn_multiply);
        assignId(R.id.btn_4);
        assignId(R.id.btn_5);
        assignId(R.id.btn_6);
        assignId(R.id.btn_subtract);
        assignId(R.id.btn_1);
        assignId(R.id.btn_2);
        assignId(R.id.btn_3);
        assignId(R.id.btn_add);
        assignId(R.id.btn_ac);
        assignId(R.id.btn_0);
        assignId(R.id.btn_dot);
        assignId(R.id.btn_equals);
    }

    void assignId(int id) {
        MaterialButton btn = findViewById(id);
        btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        MaterialButton button = (MaterialButton) view;
        String buttonText = button.getText().toString();

        if (buttonText.equals("AC")) {
            dataToCalculate = "";
            tvDisplay.setText("0");
            return;
        }
        if (buttonText.equals("=")) {
            String finalResult = calculate(dataToCalculate);
            if (!finalResult.equals("Err")) {
                tvDisplay.setText(finalResult);
                dataToCalculate = finalResult;
            } else {
                tvDisplay.setText(R.string.error);
            }
            return;
        }
        if (buttonText.equals("C")) {
            if (!dataToCalculate.isEmpty()) {
                dataToCalculate = dataToCalculate.substring(0, dataToCalculate.length() - 1);
            }
        } else if (buttonText.equals("RAD") || buttonText.equals("DEG")) {
            isDegree = !isDegree;
            button.setText(isDegree ? "DEG" : "RAD");
            return;
        } else if (buttonText.equals("sin") || buttonText.equals("cos") || buttonText.equals("tan") || buttonText.equals("log")) {
            dataToCalculate += buttonText + "(";
        } else if (buttonText.equals("x²")) {
            dataToCalculate += "^2";
        } else if (buttonText.equals("√")) {
            dataToCalculate += "sqrt(";
        } else if (buttonText.equals("∛")) {
            dataToCalculate += "cbrt(";
        } else if (buttonText.equals("1/x")) {
            dataToCalculate += "1/(";
        } else if (buttonText.equals("Unit") || buttonText.equals("Curr")) {
            Toast.makeText(this, buttonText + " conversion coming soon!", Toast.LENGTH_SHORT).show();
            return;
        } else {
            dataToCalculate += buttonText;
        }

        if (dataToCalculate.isEmpty()) {
            tvDisplay.setText("0");
        } else {
            tvDisplay.setText(dataToCalculate);
        }
    }

    String calculate(String data) {
        try {
            return String.valueOf(evaluate(data));
        } catch (Exception e) {
            return "Err";
        }
    }

    public double evaluate(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (; ; ) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (; ; ) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else if (eat('%')) x %= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z' || ch == '√' || ch == '∛') {
                    while (ch >= 'a' && ch <= 'z' || ch == '√' || ch == '∛') nextChar();
                    String func = expression.substring(startPos, this.pos);
                    x = parseFactor();
                    if (func.equals("sqrt") || func.equals("√")) x = Math.sqrt(x);
                    else if (func.equals("cbrt") || func.equals("∛")) x = Math.cbrt(x);
                    else if (func.equals("sin")) x = Math.sin(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("cos")) x = Math.cos(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("tan")) x = Math.tan(isDegree ? Math.toRadians(x) : x);
                    else if (func.equals("log")) x = Math.log10(x);
                    else throw new RuntimeException("Unknown function: " + func);
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());

                return x;
            }
        }.parse();
    }
}
