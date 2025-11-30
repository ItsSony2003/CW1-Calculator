package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    private TextView resultText;
    private String currentInput = "";
    private double firstNumber = 0.0;
    private String operator = "";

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

        resultText = findViewById(R.id.result_textview);

        setNumericButtonClickListener();
        setOperatorButtonClickListener();

        // AC button: reset everything
        findViewById(R.id.button_ac).setOnClickListener(v -> {
            currentInput = "";
            firstNumber = 0.0;
            operator = "";
            resultText.setText("0");
        });

        // Initial display
        resultText.setText("0");
    }

    // Update display based on current state
    private void updateDisplay() {
        if (operator.isEmpty()) {
            if (currentInput.isEmpty()) {
                resultText.setText("0");
            } else {
                resultText.setText(currentInput);
            }
        } else {
            // Operator chosen -> show expression like "23+36"
            String firstPart  = formatNumber(firstNumber);
            String secondPart = currentInput.isEmpty() ? "" : currentInput;
            resultText.setText(firstPart + operator + secondPart);
        }
    }

    private void setNumericButtonClickListener() {
        View.OnClickListener listener = v -> {
            MaterialButton button = (MaterialButton) v;
            String value = button.getText().toString();

            // Handle decimal
            if (value.equals(".")) {
                // If already has decimal, ignore
                if (currentInput.contains(".")) {
                    return;
                }
                // Start with "0." if user presses "." first
                if (currentInput.isEmpty()) {
                    currentInput = "0.";
                } else {
                    currentInput += ".";
                }
            } else {
                // Digits 0–9
                currentInput += value;
            }

            updateDisplay();
        };

        findViewById(R.id.button_0).setOnClickListener(listener);
        findViewById(R.id.button_1).setOnClickListener(listener);
        findViewById(R.id.button_2).setOnClickListener(listener);
        findViewById(R.id.button_3).setOnClickListener(listener);
        findViewById(R.id.button_4).setOnClickListener(listener);
        findViewById(R.id.button_5).setOnClickListener(listener);
        findViewById(R.id.button_6).setOnClickListener(listener);
        findViewById(R.id.button_7).setOnClickListener(listener);
        findViewById(R.id.button_8).setOnClickListener(listener);
        findViewById(R.id.button_9).setOnClickListener(listener);
        findViewById(R.id.button_decimal).setOnClickListener(listener);
    }

    private void setOperatorButtonClickListener() {
        View.OnClickListener operatorListener = v -> {
            MaterialButton button = (MaterialButton) v;
            String newOperator = button.getText().toString();

            if (!currentInput.isEmpty()) {
                double secondNumber = Double.parseDouble(currentInput);

                if (operator.isEmpty()) {
                    // First operator pressed: just store the first number
                    firstNumber = secondNumber;
                } else {
                    // There is already a pending operator -> perform  firstNumber (op) secondNumber
                    Double chained = applyOperation(firstNumber, secondNumber, operator);
                    if (chained == null) {
                        // Error (e.g. divide by zero) already handled
                        return;
                    }
                    firstNumber = chained;
                }

                currentInput = "";
            } else {
                // No current input:
                // if there is no previous number and no operator, ignore
                if (operator.isEmpty() && firstNumber == 0.0) {
                    return;
                }
            }

            // Set new operator and show e.g. "56+"
            operator = newOperator;
            updateDisplay();
        };

        findViewById(R.id.button_plus).setOnClickListener(operatorListener);
        findViewById(R.id.button_minus).setOnClickListener(operatorListener);
        findViewById(R.id.button_multiply).setOnClickListener(operatorListener);
        findViewById(R.id.button_divide).setOnClickListener(operatorListener);

        // Equal button
        findViewById(R.id.button_equal).setOnClickListener(v -> {
            if (operator.isEmpty() || currentInput.isEmpty()) {
                return; // nothing to compute
            }

            double secondNumber = Double.parseDouble(currentInput);
            Double result = applyOperation(firstNumber, secondNumber, operator);
            if (result == null) {
                // Error already shown (e.g. divide by zero)
                return;
            }

            // Show final result
            String formatted = formatNumber(result);
            resultText.setText(formatted);

            // Keep result for next operation (chaining)
            firstNumber = result;
            currentInput = "";
            operator = "";
        });
    }

    // max 8 decimals, no trailing zeros
    private String formatNumber(double value) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(8, RoundingMode.HALF_UP);
        bd = bd.stripTrailingZeros();
        return bd.toPlainString();
    }

    // Perform firstNumber (op) secondNumber.
    // Returns null if error (e.g. divide by zero) and shows "Error" on screen.
    private Double applyOperation(double first, double second, String op) {
        double result;

        switch (op) {
            case "+":
                result = first + second;
                break;
            case "-":
                result = first - second;
                break;
            case "x":
                result = first * second;
                break;
            case "/":
                if (second == 0) {
                    resultText.setText("Error");
                    currentInput = "";
                    operator = "";
                    firstNumber = 0.0;
                    return null;
                }
                result = first / second;
                break;
            default:
                return null;
        }

        return result;
    }
}