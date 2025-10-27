import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
class Account {
    private String name;
    private int accNumber;
    private double balance;
    public Account(String name, int accNumber) {
        this.name = name;
        this.accNumber = accNumber;
        this.balance = 0;
    }
    public synchronized void deposit(double amount) {
        balance += amount;
    }
    public synchronized boolean withdraw(double amount) {
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }
    public int getAccNumber() {
        return accNumber;
    }
    public double getBalance() {
        return balance;
    }
    public String getName() {
        return name;
    }
}
class Bank {
    private Map<Integer, Account> accounts = new HashMap<>();
    private int accCounter = 1000;

    public synchronized Account createAccount(String name) {
        Account acc = new Account(name, accCounter++);
        accounts.put(acc.getAccNumber(), acc);
        return acc;
    }
    public Account getAccount(int accNumber) {
        return accounts.get(accNumber);
    }
}
public class BankingSystemGUI extends JFrame {
    private Bank bank = new Bank();

    public BankingSystemGUI() {
        setTitle("Banking System");
        setSize(400, 300);
        setLayout(new GridLayout(5, 1));
        JButton createBtn = new JButton("Create Account");
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton balanceBtn = new JButton("Check Balance");
        createBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter Name:");
            Account acc = bank.createAccount(name);
            JOptionPane.showMessageDialog(this, "Account Created. Number: " + acc.getAccNumber());
        });
        depositBtn.addActionListener(e -> {
            int acc = Integer.parseInt(JOptionPane.showInputDialog("Enter Account Number:"));
            double amt = Double.parseDouble(JOptionPane.showInputDialog("Enter Amount:"));
            Account account = bank.getAccount(acc);
            if (account != null) {
                new Thread(() -> {
                    account.deposit(amt);
                }).start();
                JOptionPane.showMessageDialog(this, "Deposited.");
            } else {
                JOptionPane.showMessageDialog(this, "Account not found.");
            }
        });
        withdrawBtn.addActionListener(e -> {
            int acc = Integer.parseInt(JOptionPane.showInputDialog("Enter Account Number:"));
            double amt = Double.parseDouble(JOptionPane.showInputDialog("Enter Amount:"));
            Account account = bank.getAccount(acc);
            if (account != null) {
                new Thread(() -> {
                    boolean success = account.withdraw(amt);
                    SwingUtilities.invokeLater(() -> {
                        if (success) JOptionPane.showMessageDialog(this, "Withdrawn.");
                        else JOptionPane.showMessageDialog(this, "Insufficient Balance.");
                    });
                }).start();
            } else {
                JOptionPane.showMessageDialog(this, "Account not found.");
            }
        });
        balanceBtn.addActionListener(e -> {
            int acc = Integer.parseInt(JOptionPane.showInputDialog("Enter Account Number:"));
            Account account = bank.getAccount(acc);
            if (account != null) {
                JOptionPane.showMessageDialog(this, "Balance: " + account.getBalance());
            } else {
                JOptionPane.showMessageDialog(this, "Account not found.");
            }
        });
        add(createBtn);
        add(depositBtn);
        add(withdrawBtn);
        add(balanceBtn);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
    public static void main(String[] args) {
        new BankingSystemGUI();
    }
}

