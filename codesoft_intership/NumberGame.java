import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class NumberGame extends JFrame implements ActionListener {
    private int randomNumber, attemptsLeft, score = 0, round = 1, totalRoundsPlayed = 0, totalWins = 0;
    private JTextField guessField;
    private JButton guessButton, playAgainButton, exitButton;
    private JLabel messageLabel, attemptsLabel, scoreLabel, roundLabel, statsLabel;
    private JPanel mainPanel, buttonPanel;
    private Random rand = new Random();

    public NumberGame() {
        setTitle("🎯 Number Guessing Game");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10)); // ✅ single clean layout

        // 🎨 Main Content Panel
        mainPanel = new JPanel(new GridLayout(7, 1, 8, 8));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        Font labelFont = new Font("SansSerif", Font.BOLD, 16);
        Font buttonFont = new Font("SansSerif", Font.BOLD, 14);

        roundLabel = new JLabel("Round: " + round, SwingConstants.CENTER);
        roundLabel.setFont(labelFont);
        roundLabel.setForeground(new Color(30, 144, 255));

        messageLabel = new JLabel("Guess a number between 1 and 100", SwingConstants.CENTER);
        messageLabel.setFont(labelFont);
        messageLabel.setForeground(new Color(0, 102, 0));

        attemptsLabel = new JLabel("Attempts left: 7", SwingConstants.CENTER);
        attemptsLabel.setFont(labelFont);
        attemptsLabel.setForeground(Color.DARK_GRAY);

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(labelFont);
        scoreLabel.setForeground(new Color(128, 0, 128));

        statsLabel = new JLabel("Wins: 0 | Total Rounds: 0", SwingConstants.CENTER);
        statsLabel.setFont(labelFont);
        statsLabel.setForeground(Color.GRAY);

        guessField = new JTextField();
        guessField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        guessField.setHorizontalAlignment(JTextField.CENTER);

        guessButton = new JButton("🎯 Submit Guess");
        guessButton.setFont(buttonFont);
        guessButton.setBackground(new Color(50, 205, 50));
        guessButton.setForeground(Color.WHITE);
        guessButton.addActionListener(this);

        // Add components neatly to mainPanel
        mainPanel.add(roundLabel);
        mainPanel.add(messageLabel);
        mainPanel.add(guessField);
        mainPanel.add(guessButton);
        mainPanel.add(attemptsLabel);
        mainPanel.add(scoreLabel);
        mainPanel.add(statsLabel);

        // 🎛 Button Panel (bottom)
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(230, 230, 250));

        playAgainButton = new JButton("🔄 Play Again");
        exitButton = new JButton("🚪 Exit Game");

        playAgainButton.setFont(buttonFont);
        exitButton.setFont(buttonFont);

        playAgainButton.setBackground(new Color(30, 144, 255));
        playAgainButton.setForeground(Color.WHITE);
        exitButton.setBackground(new Color(255, 69, 0));
        exitButton.setForeground(Color.WHITE);

        playAgainButton.addActionListener(this);
        exitButton.addActionListener(this);

        buttonPanel.add(playAgainButton);
        buttonPanel.add(exitButton);

        // Add to JFrame
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        startNewRound();
        setVisible(true);
    }

    private void startNewRound() {
        randomNumber = rand.nextInt(100) + 1;
        attemptsLeft = 7;
        guessField.setText("");
        messageLabel.setText("Guess a number between 1 and 100");
        attemptsLabel.setText("Attempts left: " + attemptsLeft);
        roundLabel.setText("Round: " + round);
        guessButton.setEnabled(true);
        guessField.setEditable(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == guessButton) {
            try {
                int guess = Integer.parseInt(guessField.getText());
                attemptsLeft--;

                if (guess == randomNumber) {
                    messageLabel.setText("🎉 Correct! You guessed it!");
                    score += 10;
                    totalWins++;
                    endRound(true);
                } else if (guess < randomNumber) {
                    messageLabel.setText("📉 Too low! Try again.");
                    messageLabel.setForeground(new Color(255, 140, 0));
                } else {
                    messageLabel.setText("📈 Too high! Try again.");
                    messageLabel.setForeground(new Color(255, 69, 0));
                }

                attemptsLabel.setText("Attempts left: " + attemptsLeft);
                scoreLabel.setText("Score: " + score);

                if (attemptsLeft == 0 && guess != randomNumber) {
                    messageLabel.setText("❌ Out of attempts! Number was " + randomNumber);
                    messageLabel.setForeground(Color.RED);
                    endRound(false);
                }

            } catch (NumberFormatException ex) {
                messageLabel.setText("⚠️ Please enter a valid number!");
                messageLabel.setForeground(Color.RED);
            }
        }

        if (e.getSource() == playAgainButton) {
            round++;
            startNewRound();
        }

        if (e.getSource() == exitButton) {
            JOptionPane.showMessageDialog(this, 
                "Final Score: " + score + "\nRounds Played: " + totalRoundsPlayed +
                "\nWins: " + totalWins + "\nThanks for playing!");
            System.exit(0);
        }
    }

    private void endRound(boolean won) {
        guessButton.setEnabled(false);
        guessField.setEditable(false);
        totalRoundsPlayed++;
        statsLabel.setText("Wins: " + totalWins + " | Total Rounds: " + totalRoundsPlayed);
        JOptionPane.showMessageDialog(this, won ? "✅ You won this round!" : "❌ You lost this round!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NumberGame::new);
    }
}
