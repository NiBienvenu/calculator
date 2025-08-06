package com.nibienvenu.calculator;


import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Toast;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private TextView btnRes;
    private String currentInput = "";
    private String operator = "";
    private double firstValue = 0;
    private boolean isOperatorPressed = false;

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

        btnRes = findViewById(R.id.btn_res);
        setupButtons();
    }

    private void setupButtons() {
        int[] numberIds = {R.id.btn_zero, R.id.btn_un, R.id.btn_deux, R.id.btn_trois,
                R.id.btn_quatre, R.id.btn_cinq, R.id.btn_six, R.id.btn_sept,
                R.id.btn_huit, R.id.btn_neuf};

        for (int id : numberIds) {
            findViewById(id).setOnClickListener(v -> {
                String number = ((Button) v).getText().toString();
                onNumberClick(number);
            });
        }

        findViewById(R.id.btn_plus).setOnClickListener(v -> onOperatorClick("+"));
        findViewById(R.id.btn_moins).setOnClickListener(v -> onOperatorClick("-"));
        findViewById(R.id.btn_fois).setOnClickListener(v -> onOperatorClick("*"));
        findViewById(R.id.btn_div).setOnClickListener(v -> onOperatorClick("/"));
        findViewById(R.id.btn_egal).setOnClickListener(v -> onEqualsClick());
        findViewById(R.id.btn_c).setOnClickListener(v -> onClearClick());

        findViewById(R.id.btn_sin).setOnClickListener(v -> onScientificFunction("sin"));
        findViewById(R.id.btn_cos).setOnClickListener(v -> onScientificFunction("cos"));
        findViewById(R.id.btn_tan).setOnClickListener(v -> onScientificFunction("tan"));
        findViewById(R.id.btn_rad).setOnClickListener(v -> onScientificFunction("sqrt"));
    }

    private void onNumberClick(String number) {
        if (isOperatorPressed) {
            currentInput = "";
            isOperatorPressed = false;
        }
        currentInput += number;
        btnRes.setText(currentInput);
    }

    private void onOperatorClick(String op) {
        if (!currentInput.isEmpty()) {
            if (!isOperatorPressed) {
                if (!operator.isEmpty()) {
                    double secondValue = Double.parseDouble(currentInput);
                    double result = calculateResult(firstValue, secondValue, operator);
                    if (result != Double.POSITIVE_INFINITY && result != Double.NEGATIVE_INFINITY) {
                        displayResult(result);
                        firstValue = result;
                    }
                } else {
                    firstValue = Double.parseDouble(currentInput);
                }
            }
            operator = op;
            isOperatorPressed = true;
            btnRes.setText(btnRes.getText() + " " + op);
        }
    }

    private void onEqualsClick() {
        if (!currentInput.isEmpty() && !operator.isEmpty() && !isOperatorPressed) {
            double secondValue = Double.parseDouble(currentInput);
            double result = calculateResult(firstValue, secondValue, operator);

            if (result == Double.POSITIVE_INFINITY || result == Double.NEGATIVE_INFINITY) return;

            displayResult(result);
            operator = "";
            firstValue = 0;
            isOperatorPressed = true;
        }
    }

    private void onClearClick() {
        currentInput = "";
        operator = "";
        firstValue = 0;
        isOperatorPressed = false;
        btnRes.setText("0");
    }

    private void onScientificFunction(String function) {
        if (currentInput.isEmpty()) {
            Toast.makeText(this, "Entrez un nombre", Toast.LENGTH_SHORT).show();
            return;
        }

        double value = Double.parseDouble(currentInput);
        double result = 0;

        switch (function) {
            case "sin": result = Math.sin(value); break;
            case "cos": result = Math.cos(value); break;
            case "tan": result = Math.tan(value); break;
            case "sqrt":
                if (value < 0) {
                    Toast.makeText(this, "Erreur: nombre négatif", Toast.LENGTH_SHORT).show();
                    return;
                }
                result = Math.sqrt(value);
                break;
        }

        displayResult(result);
        isOperatorPressed = true;
    }

    private double calculateResult(double first, double second, String op) {
        switch (op) {
            case "+": return first + second;
            case "-": return first - second;
            case "*": return first * second;
            case "/":
                if (second == 0) {
                    Toast.makeText(this, "Division par zéro", Toast.LENGTH_SHORT).show();
                    return Double.POSITIVE_INFINITY;
                }
                return first / second;
            default: return 0;
        }
    }

    private void displayResult(double result) {
        String display = (result == (long) result) ?
                String.valueOf((long) result) :
                String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");

        btnRes.setText(display);
        currentInput = String.valueOf(result);
    }
}