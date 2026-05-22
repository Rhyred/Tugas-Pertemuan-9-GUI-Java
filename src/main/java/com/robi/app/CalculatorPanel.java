package com.robi.app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CalculatorPanel extends JPanel {
    private final JTextField displayFormula;
    private final JTextField displayMain;

    private double result = 0.0;
    private String currentOperator = "";
    private boolean isOperatorPressed = false;
    private boolean startNewNumber = true;

    public CalculatorPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // Display panel container
        JPanel displayPanel = new JPanel();
        displayPanel.setLayout(new BoxLayout(displayPanel, BoxLayout.Y_AXIS));
        displayPanel.setBackground(Theme.INPUT_BG);
        displayPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BG_CARD, 1, true),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        // Small upper display for formula
        displayFormula = new JTextField();
        displayFormula.setEditable(false);
        displayFormula.setBackground(Theme.INPUT_BG);
        displayFormula.setForeground(Theme.TEXT_MUTED);
        displayFormula.setHorizontalAlignment(JTextField.RIGHT);
        displayFormula.setBorder(null);
        displayFormula.setFont(Theme.FONT_BODY);

        // Big display for current value
        displayMain = new JTextField("0");
        displayMain.setEditable(false);
        displayMain.setBackground(Theme.INPUT_BG);
        displayMain.setForeground(Theme.TEXT_PRIMARY);
        displayMain.setHorizontalAlignment(JTextField.RIGHT);
        displayMain.setBorder(null);
        displayMain.setFont(Theme.FONT_DIGITAL);

        displayPanel.add(displayFormula);
        displayPanel.add(Box.createVerticalStrut(5));
        displayPanel.add(displayMain);

        add(displayPanel, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 10, 10));
        buttonPanel.setBackground(Theme.BG_DARK);

        // Buttons layout
        String[] buttons = {
            "C", "⌫", "√", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        };

        for (String txt : buttons) {
            Color btnBg = Theme.BG_PANEL;
            Color btnFg = Theme.TEXT_PRIMARY;

            // Highlight buttons based on type
            if (txt.matches("[0-9.]")) {
                btnBg = Theme.BG_CARD;
            } else if (txt.equals("C") || txt.equals("⌫")) {
                btnBg = Theme.DANGER;
                btnFg = Theme.BG_DARK;
            } else if (txt.equals("=")) {
                btnBg = Theme.ACCENT;
                btnFg = Theme.BG_DARK;
            } else {
                // Operators (+, -, ×, ÷, √, ±)
                btnBg = Theme.OPERATOR;
                btnFg = Theme.BG_DARK;
            }

            Theme.RoundedButton btn = new Theme.RoundedButton(txt, btnBg, btnFg);
            btn.addActionListener(new ButtonClickListener());
            buttonPanel.add(btn);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();

            switch (command) {
                case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> handleDigit(command);
                case "." -> handleDecimal();
                case "C" -> handleClear();
                case "⌫" -> handleBackspace();
                case "±" -> handleSignChange();
                case "+", "-", "×", "÷" -> handleOperator(command);
                case "√" -> handleSquareRoot();
                case "=" -> handleEqual();
            }
        }
    }

    private void handleDigit(String digit) {
        if (startNewNumber) {
            displayMain.setText(digit);
            startNewNumber = false;
        } else {
            String current = displayMain.getText();
            if (current.equals("0")) {
                displayMain.setText(digit);
            } else {
                displayMain.setText(current + digit);
            }
        }
    }

    private void handleDecimal() {
        if (startNewNumber) {
            displayMain.setText("0.");
            startNewNumber = false;
            return;
        }
        String current = displayMain.getText();
        if (!current.contains(".")) {
            displayMain.setText(current + ".");
        }
    }

    private void handleClear() {
        result = 0.0;
        currentOperator = "";
        isOperatorPressed = false;
        startNewNumber = true;
        displayMain.setText("0");
        displayFormula.setText("");
    }

    private void handleBackspace() {
        if (startNewNumber) return;
        String current = displayMain.getText();
        if (current.length() <= 1 || current.equals("Error: Div by 0") || current.equals("Error: Negative Sqrt")) {
            displayMain.setText("0");
            startNewNumber = true;
        } else {
            displayMain.setText(current.substring(0, current.length() - 1));
        }
    }

    private void handleSignChange() {
        try {
            double val = Double.parseDouble(displayMain.getText());
            if (val != 0) {
                val = -val;
                displayMain.setText(formatNumber(val));
            }
        } catch (NumberFormatException ignored) {}
    }

    private void handleOperator(String operator) {
        try {
            double currentVal = Double.parseDouble(displayMain.getText());
            if (!currentOperator.isEmpty() && !isOperatorPressed) {
                calculate(currentVal);
                displayMain.setText(formatNumber(result));
            } else {
                result = currentVal;
            }
            currentOperator = operator;
            displayFormula.setText(formatNumber(result) + " " + currentOperator);
            isOperatorPressed = true;
            startNewNumber = true;
        } catch (NumberFormatException ignored) {}
    }

    private void handleSquareRoot() {
        try {
            double currentVal = Double.parseDouble(displayMain.getText());
            if (currentVal < 0) {
                displayMain.setText("Error: Negative Sqrt");
                startNewNumber = true;
                return;
            }
            double sqrtResult = Math.sqrt(currentVal);
            displayFormula.setText("√(" + formatNumber(currentVal) + ")");
            displayMain.setText(formatNumber(sqrtResult));
            startNewNumber = true;
        } catch (NumberFormatException ignored) {}
    }

    private void handleEqual() {
        if (currentOperator.isEmpty()) return;
        try {
            double currentVal = Double.parseDouble(displayMain.getText());
            displayFormula.setText(displayFormula.getText() + " " + formatNumber(currentVal) + " =");
            calculate(currentVal);
            displayMain.setText(formatNumber(result));
            currentOperator = "";
            startNewNumber = true;
        } catch (NumberFormatException ignored) {}
    }

    private void calculate(double secondOperand) {
        switch (currentOperator) {
            case "+" -> result += secondOperand;
            case "-" -> result -= secondOperand;
            case "×" -> result *= secondOperand;
            case "÷" -> {
                if (secondOperand == 0) {
                    displayMain.setText("Error: Div by 0");
                    result = 0.0;
                    currentOperator = "";
                    startNewNumber = true;
                    throw new ArithmeticException("Division by zero");
                }
                result /= secondOperand;
            }
        }
    }

    private String formatNumber(double d) {
        if (Double.isInfinite(d) || Double.isNaN(d)) {
            return "Error";
        }
        if (d == (long) d) {
            return String.format("%d", (long) d);
        } else {
            // Trim float points if too long to fit screen nicely
            String s = String.valueOf(d);
            if (s.length() > 14) {
                return String.format("%.8g", d);
            }
            return s;
        }
    }
}
