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
    private String expression = "";
    private boolean justCalculated = false;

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
        btnRes.setText("0");
        setupButtons();
    }

    private void setupButtons() {
        int[] numberIds = {R.id.btn_zero, R.id.btn_un, R.id.btn_deux, R.id.btn_trois,
                R.id.btn_quatre, R.id.btn_cinq, R.id.btn_six, R.id.btn_sept,
                R.id.btn_huit, R.id.btn_neuf};

        for (int id : numberIds) {
            findViewById(id).setOnClickListener(v -> {
                String number = ((Button) v).getText().toString();
                addToExpression(number);
            });
        }

        findViewById(R.id.btn_plus).setOnClickListener(v -> addToExpression(" + "));
        findViewById(R.id.btn_moins).setOnClickListener(v -> addToExpression(" - "));
        findViewById(R.id.btn_fois).setOnClickListener(v -> addToExpression(" * "));
        findViewById(R.id.btn_div).setOnClickListener(v -> addToExpression(" / "));
        findViewById(R.id.btn_egal).setOnClickListener(v -> calculateExpression());
        findViewById(R.id.btn_c).setOnClickListener(v -> clearExpression());

        findViewById(R.id.btn_sin).setOnClickListener(v -> applyFunction("sin"));
        findViewById(R.id.btn_cos).setOnClickListener(v -> applyFunction("cos"));
        findViewById(R.id.btn_tan).setOnClickListener(v -> applyFunction("tan"));
        findViewById(R.id.btn_rad).setOnClickListener(v -> applyFunction("sqrt"));
    }

    private void addToExpression(String input) {
        if (justCalculated && !input.contains(" ")) {
            expression = "";
            justCalculated = false;
        }

        expression += input;
        btnRes.setText(expression.isEmpty() ? "0" : expression);
    }

    private void clearExpression() {
        expression = "";
        justCalculated = false;
        btnRes.setText("0");
    }

    private void calculateExpression() {
        if (expression.isEmpty()) return;

        try {
            double result = evaluateExpression(expression);
            String resultText = (result == (long) result) ?
                    String.valueOf((long) result) :
                    String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");

            btnRes.setText(resultText);
            expression = resultText;
            justCalculated = true;
        } catch (Exception e) {
            Toast.makeText(this, "Erreur dans l'expression", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyFunction(String function) {
        if (expression.isEmpty()) {
            Toast.makeText(this, "Entrez un nombre", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double value = Double.parseDouble(expression.trim());
            double result = 0;

            switch (function) {
                case "sin": result = Math.sin(Math.toRadians(value)); break;
                case "cos": result = Math.cos(Math.toRadians(value)); break;
                case "tan": result = Math.tan(Math.toRadians(value)); break;
                case "sqrt":
                    if (value < 0) {
                        Toast.makeText(this, "Erreur: nombre négatif", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    result = Math.sqrt(value);
                    break;
            }

            String resultText = (result == (long) result) ?
                    String.valueOf((long) result) :
                    String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");

            btnRes.setText(resultText);
            expression = resultText;
            justCalculated = true;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Expression invalide pour cette fonction", Toast.LENGTH_SHORT).show();
        }
    }

    private double evaluateExpression(String expr) {
        expr = expr.replaceAll(" ", "");

        String[] parts = expr.split("(?=[+\\-*/])|(?<=[+\\-*/])");
        if (parts.length < 3) throw new IllegalArgumentException("Expression incomplète");

        double result = Double.parseDouble(parts[0]);

        for (int i = 1; i < parts.length; i += 2) {
            String operator = parts[i];
            double operand = Double.parseDouble(parts[i + 1]);

            switch (operator) {
                case "+": result += operand; break;
                case "-": result -= operand; break;
                case "*": result *= operand; break;
                case "/":
                    if (operand == 0) throw new ArithmeticException("Division par zéro");
                    result /= operand;
                    break;
                default: throw new IllegalArgumentException("Opérateur invalide");
            }
        }

        return result;
    }
}