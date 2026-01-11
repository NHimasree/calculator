import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class Calculator extends JFrame implements ActionListener {

    JTextField tf;

    public Calculator() {
        setTitle("Calculator");
        setSize(350, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tf = new JTextField();
        tf.setBounds(30, 30, 280, 50);
        tf.setFont(new Font("Arial", Font.BOLD, 24));
        add(tf);

        JPanel panel = new JPanel();
        panel.setBounds(30, 100, 280, 280);
        panel.setLayout(new GridLayout(5, 4, 10, 10));
        add(panel);

        String buttons[] = {
            "C", "←", "(", ")",
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+"
        };

        for (String b : buttons) {
            JButton btn = new JButton(b);
            btn.setFont(new Font("Arial", Font.BOLD, 20));
            btn.addActionListener(this);
            panel.add(btn);
        }

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String text = e.getActionCommand();
        String expr = tf.getText();

        if (text.matches("[0-9]") || text.equals(".") || text.equals("(") || text.equals(")")) {
            tf.setText(expr + text);
        } else if ("+-*/".contains(text)) {
            if (!expr.isEmpty() && !"+-*/".contains("" + expr.charAt(expr.length() - 1))) {
                tf.setText(expr + text);
            }
        } else if (text.equals("=")) {
            try {
                double result = evaluate(expr);
                if (result == (long) result)
                    tf.setText(String.valueOf((long) result));
                else
                    tf.setText(String.valueOf(result));
            } catch (Exception ex) {
                tf.setText("Error");
            }
        } else if (text.equals("C")) {
            tf.setText("");
        } else if (text.equals("←")) {
            if (!expr.isEmpty())
                tf.setText(expr.substring(0, expr.length() - 1));
        }
    }

    // Custom evaluator for + - * / without parentheses
    public double evaluate(String expr) {
        Stack<Double> numbers = new Stack<>();
        Stack<Character> ops = new Stack<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);

            if (c == ' ') { i++; continue; }

            // Number (handle decimals)
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                numbers.push(Double.parseDouble(sb.toString()));
                continue;
            }

            // Operator
            if ("+-*/".contains("" + c)) {
                while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(c)) {
                    double b = numbers.pop();
                    double a = numbers.pop();
                    char op = ops.pop();
                    numbers.push(applyOp(a, b, op));
                }
                ops.push(c);
            }
            i++;
        }

        while (!ops.isEmpty()) {
            double b = numbers.pop();
            double a = numbers.pop();
            char op = ops.pop();
            numbers.push(applyOp(a, b, op));
        }

        return numbers.pop();
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private double applyOp(double a, double b, char op) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return a / b;
        }
        return 0;
    }

    public static void main(String[] args) {
        new Calculator();
    }
}
