import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;

public final class StudentFileHandler {
    private final Path file;
    private final Path backup;

    public StudentFileHandler(Path file, Path backup) {
        this.file = file;
        this.backup = backup;
    }

    public List<Student> load() throws IOException {
        List<Student> students = new ArrayList<>();
        if (!Files.exists(file)) {
            return students;
        }

        Set<String> ids = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile()))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (lineNumber == 1) {
                    String header = line.trim();
                    if (header.equalsIgnoreCase("id,name,course,mark,dateAdded")
                            || header.equalsIgnoreCase("id,name,age,course")) {
                        continue;
                    }
                }

                try {
                    StringTokenizer fields = new StringTokenizer(line, ",");
                    if (fields.countTokens() != 5) {
                        throw new IllegalArgumentException("Expected 5 comma-separated fields.");
                    }
                    String id = fields.nextToken();
                    String name = fields.nextToken();
                    String course = fields.nextToken();
                    double mark = Double.parseDouble(fields.nextToken());
                    long addedAtMillis = Long.parseLong(fields.nextToken());
                    Student student = new Student(id, name, course, mark, new Date(addedAtMillis));
                    if (!ids.add(student.getId())) {
                        throw new IllegalArgumentException("Duplicate student ID: " + student.getId());
                    }
                    students.add(student);
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid record at line " + lineNumber + " in " + file
                            + ": " + exception.getMessage(), exception);
                }
            }
        }
        return students;
    }

    public void save(List<Student> students) throws IOException {
        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temporaryFile = Files.createTempFile(parent, "students-", ".tmp");
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(temporaryFile.toFile()))) {
                for (Student student : students) {
                    writer.write(student.getId());
                    writer.write(',');
                    writer.write(student.getName());
                    writer.write(',');
                    writer.write(student.getCourse());
                    writer.write(',');
                    writer.write(Double.toString(student.getMark()));
                    writer.write(',');
                    writer.write(Long.toString(student.getDateAdded().getTime()));
                    writer.newLine();
                }
            }

            if (Files.exists(file)) {
                copyUsingByteStreams(file, backup);
            }

            try {
                Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static void copyUsingByteStreams(Path source, Path destination) throws IOException {
        Path parent = destination.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (FileInputStream input = new FileInputStream(source.toFile());
             FileOutputStream output = new FileOutputStream(destination.toFile())) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        }
    }
}
