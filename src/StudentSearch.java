import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Enumeration;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public final class StudentSearch {
    private StudentSearch() {
    }

    public static void searchFromConsole(List<Student> students, Scanner scanner) {
        System.out.print("Enter a student name to search: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String query = scanner.nextLine().trim();
        if (query.isEmpty()) {
            System.out.println("Enter a name to search.");
            return;
        }

        boolean found = false;
        Enumeration<Student> records = Collections.enumeration(students);
        while (records.hasMoreElements()) {
            Student student = records.nextElement();
            if (student.getName().toLowerCase(java.util.Locale.ROOT)
                    .contains(query.toLowerCase(java.util.Locale.ROOT))) {
                printRecord(student);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No student found with a name matching \"" + query + "\".");
        }
    }

    public static void printRecord(Student student) {
        Date addedAt = student.getDateAdded();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(addedAt);
        System.out.println("ID: " + student.getId()
                + " | Name: " + student.getName()
                + " | Course: " + student.getCourse()
                + " | Mark: " + student.getMark()
                + " | Added: " + timestamp);
    }
}
