import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// ---------------- Bank Account Class ----------------
class BankAccount {
    private String username;
    private String pin;
    private double balance;
    private List<String[]> history = new ArrayList<>();

    public BankAccount(String username, String pin, double initialBalance) {
        this.username = username;
        this.pin = pin;
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public String getUsername() {
        return username;
    }

    public String getPin() {
        return pin;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            addHistory("Withdraw", amount, "Success");
            return true;
        } else {
            addHistory("Withdraw", amount, "Failed (Insufficient Funds)");
            return false;
        }
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            addHistory("Deposit", amount, "Failed (Invalid Amount)");
            return false;
        }
        balance += amount;
        addHistory("Deposit", amount, "Success");
        return true;
    }

    private void addHistory(String type, double amount, String status) {
        String time = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
        history.add(new String[]{type, "₹" + amount, status, time, "₹" + balance});
    }

    public List<String[]> getHistory() {
        return history;
    }
}

// ---------------- ATM Interface Class ----------------
public class ATMInterface extends JFrame implements ActionListener {

    private static Map<String, BankAccount> accounts = new HashMap<>();
    private BankAccount currentUser;

    private JLabel userLabel, balanceLabel;
    private JButton withdrawButton, depositButton, checkBalanceButton, exitButton, historyBtn, logoutBtn;
    private JTable historyTable;
    private DefaultTableModel tableModel;

    public ATMInterface(BankAccount user) {
        this.currentUser = user;

        setTitle("🏦 ATM Interface");
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Title Label
        JLabel title = new JLabel("Welcome to Abhishek Bank ATM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(25, 25, 112));
        add(title, BorderLayout.NORTH);

        // Top Panel
        JPanel top = new JPanel(new GridLayout(2, 1));
        userLabel = new JLabel("Welcome, " + currentUser.getUsername(), SwingConstants.CENTER);
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        balanceLabel = new JLabel("Current Balance: ₹ " + String.format("%.2f", currentUser.getBalance()), SwingConstants.CENTER);
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        balanceLabel.setForeground(new Color(0, 102, 204));
        top.add(userLabel);
        top.add(balanceLabel);
        add(top, BorderLayout.NORTH);

        // Center Panel for buttons
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        withdrawButton = new JButton("Withdraw Money");
        depositButton = new JButton("Deposit Money");
        checkBalanceButton = new JButton("Check Balance");
        historyBtn = new JButton("Transaction History");
        logoutBtn = new JButton("Logout");
        exitButton = new JButton("Exit");

        Font btnFont = new Font("SansSerif", Font.BOLD, 16);
        JButton[] buttons = {withdrawButton, depositButton, checkBalanceButton, historyBtn, logoutBtn, exitButton};
        for (JButton b : buttons) {
            b.setFont(btnFont);
            b.setBackground(new Color(173, 216, 230));
            b.setFocusPainted(false);
            panel.add(b);
            b.addActionListener(this);
        }

        add(panel, BorderLayout.CENTER);

        // Table
        String[] cols = {"Type", "Amount", "Status", "Date & Time", "Balance"};
        tableModel = new DefaultTableModel(cols, 0);
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Transaction History"));
        add(scroll, BorderLayout.SOUTH);

        refreshHistoryTable();
    }

    private void refreshHistoryTable() {
        tableModel.setRowCount(0);
        for (String[] row : currentUser.getHistory()) {
            tableModel.addRow(row);
        }
    }

    private void updateBalanceLabel() {
        balanceLabel.setText("Current Balance: ₹ " + String.format("%.2f", currentUser.getBalance()));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == withdrawButton) {
            String amtStr = JOptionPane.showInputDialog(this, "Enter amount to withdraw:");
            if (amtStr == null) return;
            try {
                double amt = Double.parseDouble(amtStr);
                boolean ok = currentUser.withdraw(amt);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "✅ Withdrawal Successful: ₹" + amt);
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Insufficient funds or invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                }
                updateBalanceLabel();
                refreshHistoryTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        else if (src == depositButton) {
            String amtStr = JOptionPane.showInputDialog(this, "Enter amount to deposit:");
            if (amtStr == null)
             return;
            try {
                double amt = Double.parseDouble(amtStr);
                boolean ok = currentUser.deposit(amt);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "✅ Deposit Successful: ₹" + amt);
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                }
                updateBalanceLabel();
                refreshHistoryTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        else if (src == checkBalanceButton) {
            double bal = currentUser.getBalance();
            JOptionPane.showMessageDialog(this, "💰 Your balance is ₹" + String.format("%.2f", bal));
        }

        else if (src == historyBtn) {
            refreshHistoryTable();
            JOptionPane.showMessageDialog(this, "📜 Transaction history refreshed.");
        }

        else if (src == logoutBtn) {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        }

        else if (src == exitButton) {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
         if (choice == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, "Thank you for using Abhishek Bank ATM!");
                System.exit(0);
            }
        }
    }

    // ---------------- Login Frame ----------------
    public static class LoginFrame extends JFrame implements ActionListener {
        private JTextField usernameField;
        private JPasswordField pinField;
        private JButton loginButton;

        public LoginFrame() {
            setTitle("🏦 ATM Login");
            setSize(400, 250);
            setLayout(new GridLayout(4, 1, 10, 10));
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JLabel userLabel = new JLabel("Username:", SwingConstants.CENTER);
            usernameField = new JTextField();
            JLabel pinLabel = new JLabel("PIN:", SwingConstants.CENTER);
            pinField = new JPasswordField();
            loginButton = new JButton("Login");
            loginButton.addActionListener(this);

            add(userLabel);
            add(usernameField);
            add(pinLabel);
            add(pinField);
            add(loginButton);
            setVisible(true);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String user = usernameField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();

            if (user.isEmpty() || pin.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both username and PIN!");
                return;
            }

            BankAccount acc = accounts.get(user);
            if (acc != null && acc.getPin().equals(pin)) {
                JOptionPane.showMessageDialog(this, "✅ Login Successful! Welcome " + user);
                dispose();
                new ATMInterface(acc).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or PIN!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        // sample users
        accounts.put("abhishek", new BankAccount("abhishek", "1234", 10000.00));
        accounts.put("aryan", new BankAccount("aryan", "5678", 5000.00));
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
