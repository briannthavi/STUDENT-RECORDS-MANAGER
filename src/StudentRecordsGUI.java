import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class StudentRecordsGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(28, 48, 62);
    private static final Color TEAL = new Color(24, 112, 111);
    private static final Color CANVAS = new Color(246, 248, 247);

    private final StudentRecordsManager manager;
    private final JTextField nameField = new JTextField(22);
    private final JTextField courseField = new JTextField(22);
    private final JTextField markField = new JTextField(22);
    private final JTextArea recordsArea = new JTextArea();
    private final JLabel status = new JLabel("Add a student or load saved records.");

    public StudentRecordsGUI(StudentRecordsManager manager) {
        super("Student Records");
        this.manager = manager;
        buildWindow();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeWindow();
            }
        });
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(690, 540));
        setSize(780, 600);
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout(0, 0));

        JLabel heading = new JLabel("Student Records");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        heading.setOpaque(true);
        heading.setBackground(INK);
        add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(CANVAS);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        content.add(createForm(), BorderLayout.NORTH);

        recordsArea.setEditable(false);
        recordsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        recordsArea.setForeground(INK);
        recordsArea.setBackground(Color.WHITE);
        recordsArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(new JScrollPane(recordsArea), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CANVAS);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 24));
        status.setForeground(INK);
        footer.add(status, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        displayRecords();
        setLocationRelativeTo(null);
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CANVAS);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 6, 5, 10);
        constraints.anchor = GridBagConstraints.WEST;

        addFormRow(form, constraints, 0, "Student name", nameField);
        addFormRow(form, constraints, 1, "Course", courseField);
        addFormRow(form, constraints, 2, "Mark (0–100)", markField);

        JPanel buttons = new JPanel();
        buttons.setBackground(CANVAS);
        JButton addButton = createButton("Add", true);
        JButton saveButton = createButton("Save", false);
        JButton loadButton = createButton("Load", false);
        JButton displayButton = createButton("Display", false);
        JButton undoButton = createButton("Undo", false);

        addButton.addActionListener(event -> addStudent());
        saveButton.addActionListener(event -> saveRecords());
        loadButton.addActionListener(event -> loadRecords());
        displayButton.addActionListener(event -> {
            displayRecords();
            status.setText("Displayed all in-memory records.");
        });
        undoButton.addActionListener(event -> undoLastAddition());

        buttons.add(addButton);
        buttons.add(saveButton);
        buttons.add(loadButton);
        buttons.add(displayButton);
        buttons.add(undoButton);
        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(12, 2, 0, 0);
        form.add(buttons, constraints);
        return form;
    }

    private static void addFormRow(JPanel form, GridBagConstraints constraints,
                                   int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(INK);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 1;
        constraints.weightx = 0;
        form.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
    }

    private static JButton createButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFocusPainted(true);
        if (primary) {
            button.setBackground(TEAL);
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setBorderPainted(false);
        }
        return button;
    }

    private void addStudent() {
        try {
            double mark = Double.parseDouble(markField.getText().trim());
            Student student = manager.addStudent(
                    nameField.getText(), courseField.getText(), mark);
            clearFields();
            displayRecords();
            status.setText("Added " + student.getName() + " (" + student.getId() + ").");
        } catch (NumberFormatException exception) {
            showError("Enter a numeric mark between 0 and 100.");
            markField.requestFocusInWindow();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void saveRecords() {
        try {
            manager.save();
            status.setText("Saved records to data\\students.txt; previous file backed up to data\\students.bak.");
        } catch (IOException exception) {
            showError("Could not save student records: " + exception.getMessage());
        }
    }

    private void loadRecords() {
        try {
            manager.load();
            displayRecords();
            status.setText("Loaded " + manager.getStudents().size() + " record(s) from data\\students.txt.");
        } catch (IOException exception) {
            showError("Could not load student records: " + exception.getMessage());
        }
    }

    private void displayRecords() {
        StringBuilder text = new StringBuilder();
        List<Student> students = manager.getStudents();
        Enumeration<Student> records = Collections.enumeration(students);
        if (!records.hasMoreElements()) {
            recordsArea.setText("No student records yet. Add a student or load a saved file.");
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        while (records.hasMoreElements()) {
            Student student = records.nextElement();
            text.append("ID: ").append(student.getId()).append('\n')
                    .append("Name: ").append(student.getName()).append('\n')
                    .append("Course: ").append(student.getCourse()).append('\n')
                    .append("Mark: ").append(student.getMark()).append('\n')
                    .append("Added: ").append(dateFormat.format(student.getDateAdded())).append('\n')
                    .append("----------------------------------------------\n");
        }
        recordsArea.setText(text.toString());
        recordsArea.setCaretPosition(0);
    }

    private void undoLastAddition() {
        Student removed = manager.undoLastAdded();
        if (removed == null) {
            status.setText("There are no new additions to undo.");
            return;
        }
        displayRecords();
        status.setText("Removed the most recently added record (" + removed.getId()
                + "). Save to persist this undo.");
    }

    private void closeWindow() {
        if (!manager.isDirty()) {
            dispose();
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "There are unsaved changes. Save before closing?",
                "Unsaved records", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.save();
                dispose();
            } catch (IOException exception) {
                showError("Could not save student records: " + exception.getMessage());
            }
        } else if (choice == JOptionPane.NO_OPTION) {
            dispose();
        }
    }

    private void clearFields() {
        nameField.setText("");
        courseField.setText("");
        markField.setText("");
        nameField.requestFocusInWindow();
    }

    private void showError(String message) {
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "Student records", JOptionPane.ERROR_MESSAGE);
    }
}
