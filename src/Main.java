import java.io.IOException;
import java.nio.file.Paths;
import java.util.Scanner;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {
    private static final String DATA_FILE = "data/students.txt";
    private static final String BACKUP_FILE = "data/students.bak";

    private Main() {
    }

    public static void main(String[] args) {
        StudentFileHandler fileHandler = new StudentFileHandler(
                Paths.get(DATA_FILE), Paths.get(BACKUP_FILE));
        StudentRecordsManager manager = new StudentRecordsManager(fileHandler);

        if (args.length > 0 && "--search".equals(args[0])) {
            runConsoleSearch(manager);
            return;
        }

        try {
            manager.load();
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(null,
                    "Could not load student records: " + exception.getMessage(),
                    "Student records", JOptionPane.ERROR_MESSAGE);
        }

        SwingUtilities.invokeLater(() -> new StudentRecordsGUI(manager).setVisible(true));
    }

    private static void runConsoleSearch(StudentRecordsManager manager) {
        try {
            manager.load();
            Scanner scanner = new Scanner(System.in);
            StudentSearch.searchFromConsole(manager.getStudents(), scanner);
        } catch (IOException exception) {
            System.err.println("Could not load student records: " + exception.getMessage());
        }
    }
}
