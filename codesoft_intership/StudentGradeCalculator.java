import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// ===== Base class for student =====
class Student {
    protected String name;
    protected double[] marks;
    protected double total;
    protected double average;

    public Student(String name, double[] marks) {
        this.name = name;
        this.marks = marks;
    }

    public void calculateTotal() {
        total = 0;
        for (double mark : marks) {
            total += mark;
        }
    }

    public void calculateAverage() {
        average = total / marks.length;
    }
}

// ===== Subclass for result and grade =====
class Result extends Student {
    private String grade;

    public Result(String name, double[] marks) {
        super(name, marks);
    }

    public void calculateGrade() {
        if (average >= 90) grade = "A+";
        else if (average >= 80) grade = "A";
        else if (average >= 70) grade = "B";
        else if (average >= 60) grade = "C";
        else if (average >= 50) grade = "D";
        else grade = "Fail";
    }

    public String getGrade() {
        return grade;
    }
}

// ===== Main GUI class =====
public class StudentGradeCalculator extends JFrame implements ActionListener {

    private JTextField nameField;
    private JTextField[] subjectFields;
    private JButton calcButton, clearButton, exitButton;
    private JLabel totalLabel, avgLabel, gradeLabel;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public StudentGradeCalculator() {
        setTitle("🎓 Student Grade Calculator");
        setSize(750, 600);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ==== Heading ====
        JLabel headingLabel = new JLabel("STUDENT GRADE CALCULATOR", SwingConstants.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headingLabel.setForeground(new Color(25, 25, 112));
        add(headingLabel, BorderLayout.NORTH);

        // ==== Input Panel ====
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enter Marks (out of 100)"));
        inputPanel.setBackground(new Color(240, 248, 255));

        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        subjectFields = new JTextField[5];
        for (int i = 0; i < 5; i++) {
            inputPanel.add(new JLabel("Subject " + (i + 1) + ": "));
            subjectFields[i] = new JTextField();
            inputPanel.add(subjectFields[i]);
        }
        add(inputPanel, BorderLayout.WEST);

        // ==== Result Panel ====
        JPanel resultPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        resultPanel.setBorder(BorderFactory.createTitledBorder("Result Summary"));
        resultPanel.setBackground(new Color(255, 250, 240));

        totalLabel = new JLabel("Total Marks: --", SwingConstants.CENTER);
        avgLabel = new JLabel("Average Percentage: --", SwingConstants.CENTER);
        gradeLabel = new JLabel("Grade: --", SwingConstants.CENTER);

        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        avgLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        gradeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        resultPanel.add(totalLabel);
        resultPanel.add(avgLabel);
        resultPanel.add(gradeLabel);
        add(resultPanel, BorderLayout.CENTER);

        // ==== Table ====
        String[] columns = {"Student Name", "Total Marks", "Average %", "Grade"};
        tableModel = new DefaultTableModel(columns, 0);
        resultTable = new JTable(tableModel);
        resultTable.setFillsViewportHeight(true);
        resultTable.setRowHeight(25);
        resultTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        resultTable.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Student Results Record"));
        add(scrollPane, BorderLayout.EAST);

        // ==== Button Panel ====
        JPanel buttonPanel = new JPanel(new FlowLayout());
        calcButton = new JButton("Calculate");
        clearButton = new JButton("Clear");
        exitButton = new JButton("Exit");

        calcButton.addActionListener(this);
        clearButton.addActionListener(this);
        exitButton.addActionListener(this);

        calcButton.setBackground(new Color(60, 179, 113)); // green
        clearButton.setBackground(new Color(30, 144, 255)); // blue
        exitButton.setBackground(new Color(255, 69, 0)); // red

        calcButton.setForeground(Color.WHITE);
        clearButton.setForeground(Color.WHITE);
        exitButton.setForeground(Color.WHITE);

        buttonPanel.add(calcButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);
        add(buttonPanel, BorderLayout.PAGE_END);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calcButton) {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter the student's name.");
                    return;
                }

                double[] marks = new double[subjectFields.length];
                for (int i = 0; i < subjectFields.length; i++) {
                    marks[i] = Double.parseDouble(subjectFields[i].getText());
                    if (marks[i] < 0 || marks[i] > 100) {
                        JOptionPane.showMessageDialog(this, "Marks should be between 0 and 100!");
                        return;
                    }
                }

                Result result = new Result(name, marks);
                result.calculateTotal();
                result.calculateAverage();
                result.calculateGrade();

                totalLabel.setText("Total Marks: " + result.total);
                avgLabel.setText("Average Percentage: " + String.format("%.2f", result.average) + "%");
                gradeLabel.setText("Grade: " + result.getGrade());

                if (result.getGrade().equals("Fail"))
                    gradeLabel.setForeground(Color.RED);
                else
                    gradeLabel.setForeground(new Color(0, 128, 0));

                // Add data to table
                Object[] rowData = {name, result.total, String.format("%.2f", result.average), result.getGrade()};
                tableModel.addRow(rowData);

    } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric marks for all subjects.");
            }
        }

        if (e.getSource() == clearButton) {
            nameField.setText("");
            for (JTextField field : subjectFields) field.setText("");
            totalLabel.setText("Total Marks: --");
            avgLabel.setText("Average Percentage: --");
            gradeLabel.setText("Grade: --");
            gradeLabel.setForeground(Color.BLACK);
        }

        if (e.getSource() == exitButton) {
            JOptionPane.showMessageDialog(this, "Thanks for using the Student Grade Calculator!");
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGradeCalculator());
    }
}
