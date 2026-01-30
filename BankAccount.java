import java.util.ArrayList;
import java.time.LocalDateTime;

public class BankAccount {

    private String name;
    private String pin;
    private double balance;
    private double goal;
    private ArrayList<String> history;

    public BankAccount(String name, String pin, double goal) {
        this.name = name;
        this.pin = pin;
        this.goal = goal;
        this.balance = 0;
        history = new ArrayList<>();
        history.add("Account created on " + LocalDateTime.now());
    }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public void deposit(double amount) {
        balance += amount;
        history.add("Deposited ₹" + amount + " on " + LocalDateTime.now());
    }

    public boolean withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            history.add("Withdrawn ₹" + amount + " on " + LocalDateTime.now());
            return true;
        }
        return false;
    }

    public double getBalance() {
        return balance;
    }

    public double getGoal() {
        return goal;
    }

    public String getName() {
        return name;
    }

    public String getHealthStatus() {
        if (balance > 50000)
            return "Excellent 💎";
        else if (balance >= 10000)
            return "Stable ✅";
        else
            return "Low Balance ⚠️";
    }

    public String getHistory() {
        StringBuilder sb = new StringBuilder();
        for (String s : history) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }
}
