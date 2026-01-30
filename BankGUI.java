import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BankGUI extends JFrame implements ActionListener {

    JTextField nameField, amountField, goalField;
    JPasswordField pinField;
    JButton createBtn, depositBtn, withdrawBtn, balanceBtn, historyBtn;
    JLabel output;
    JProgressBar goalBar;

    BankAccount account;

    int pinAttempts = 0;
    boolean locked = false;

    BankGUI() {
        setTitle("Smart Bank Management System");
        setSize(540, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        nameField = new JTextField();
        pinField = new JPasswordField();
        goalField = new JTextField();
        amountField = new JTextField();

        form.add(new JLabel("Account Holder Name"));
        form.add(nameField);

        form.add(new JLabel("4-digit PIN"));
        form.add(pinField);

        form.add(new JLabel("Savings Goal"));
        form.add(goalField);

        form.add(new JLabel("Amount"));
        form.add(amountField);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));

        createBtn = new JButton("Create Account");
        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        balanceBtn = new JButton("Check Balance");
        historyBtn = new JButton("Transaction History");

        style(createBtn, new Color(52, 152, 219));
        style(depositBtn, new Color(46, 204, 113));
        style(withdrawBtn, new Color(231, 76, 60));
        style(balanceBtn, new Color(155, 89, 182));
        style(historyBtn, new Color(127, 140, 141));

        buttons.add(createBtn);
        buttons.add(depositBtn);
        buttons.add(withdrawBtn);
        buttons.add(balanceBtn);

        goalBar = new JProgressBar(0, 100);
        goalBar.setStringPainted(true);

        output = new JLabel("No account created", JLabel.CENTER);
        output.setFont(new Font("Arial", Font.BOLD, 13));

        main.add(form);
        main.add(Box.createVerticalStrut(15));
        main.add(buttons);
        main.add(Box.createVerticalStrut(10));
        main.add(goalBar);
        main.add(Box.createVerticalStrut(10));
        main.add(historyBtn);
        main.add(Box.createVerticalStrut(10));
        main.add(output);

        add(main);

        createBtn.addActionListener(this);
        depositBtn.addActionListener(this);
        withdrawBtn.addActionListener(this);
        balanceBtn.addActionListener(this);
        historyBtn.addActionListener(this);

        setVisible(true);
    }

    private void style(JButton btn, Color c) {
        btn.setBackground(c);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private boolean validateAmount() {
        try {
            double amt = Double.parseDouble(amountField.getText());
            if (amt <= 0) {
                output.setText("Enter valid positive amount");
                return false;
            }
            return true;
        } catch (Exception e) {
            output.setText("Invalid amount input");
            return false;
        }
    }

    private boolean verifyPin() {
        if (locked) {
            output.setText("Account locked due to security");
            return false;
        }

        String entered = JOptionPane.showInputDialog(this, "Enter PIN");
        if (!account.checkPin(entered)) {
            pinAttempts++;
            if (pinAttempts >= 3) {
                locked = true;
                output.setText("Account locked after 3 wrong PIN attempts");
            } else {
                output.setText("Wrong PIN (" + pinAttempts + "/3)");
            }
            return false;
        }

        pinAttempts = 0;
        return true;
    }

    private void updateGoalBar() {
        int progress = (int)((account.getBalance() / account.getGoal()) * 100);
        goalBar.setValue(Math.min(progress, 100));
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == createBtn) {
            account = new BankAccount(
                    nameField.getText(),
                    new String(pinField.getPassword()),
                    Double.parseDouble(goalField.getText())
            );
            output.setText("Account created for " + account.getName());
            goalBar.setValue(0);
            pinAttempts = 0;
            locked = false;
            return;
        }

        if (account == null) {
            output.setText("Create account first");
            return;
        }

        if (!verifyPin()) return;
        if (!validateAmount() && e.getSource() != balanceBtn) return;

        double amt = amountField.getText().isEmpty() ? 0 :
                Double.parseDouble(amountField.getText());

        if (e.getSource() == depositBtn) {
            account.deposit(amt);
            updateGoalBar();
            output.setText("Deposited ₹" + amt);
        }

        if (e.getSource() == withdrawBtn) {
            if (amt > account.getBalance() / 2) {
                JOptionPane.showMessageDialog(this, "Large withdrawal alert ⚠️");
            }
            if (account.withdraw(amt)) {
                updateGoalBar();
                output.setText("Withdrawn ₹" + amt);
            } else {
                output.setText("Insufficient balance");
            }
        }

        if (e.getSource() == balanceBtn) {
            output.setText("Balance: ₹" + account.getBalance() +
                    " | Status: " + account.getHealthStatus());
        }

        if (e.getSource() == historyBtn) {
            JOptionPane.showMessageDialog(this,
                    account.getHistory(),
                    "Transaction History",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new BankGUI();
    }
}

