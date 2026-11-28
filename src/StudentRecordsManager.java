import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Stack;

public final class StudentRecordsManager {
    private final List<Student> students = new ArrayList<>();
    private final Stack<Student> additions = new Stack<>();
    private final StudentIDGenerator idGenerator = new StudentIDGenerator();
    private final StudentFileHandler fileHandler;
    private boolean dirty;

    public StudentRecordsManager(StudentFileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    public Student addStudent(String name, String course, double mark) {
        GregorianCalendar calendar = new GregorianCalendar();
        Date addedAt = calendar.getTime();
        Student student = new Student(idGenerator.generateUniqueId(students), name, course, mark, addedAt);
        students.add(student);
        additions.push(student);
        dirty = true;
        return student;
    }

    public Student undoLastAdded() {
        if (additions.empty()) {
            return null;
        }
        Student latest = additions.peek();
        students.remove(latest);
        additions.pop();
        dirty = true;
        return latest;
    }

    public void save() throws IOException {
        fileHandler.save(students);
        dirty = false;
    }

    public void load() throws IOException {
        List<Student> loaded = fileHandler.load();
        students.clear();
        students.addAll(loaded);
        additions.clear();
        dirty = false;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public Enumeration<Student> enumerateStudents() {
        return Collections.enumeration(students);
    }

    public boolean canUndo() {
        return !additions.empty();
    }

    public boolean isDirty() {
        return dirty;
    }

    public Student findByName(String query) {
        String normalized = query.trim().toLowerCase(java.util.Locale.ROOT);
        Enumeration<Student> records = enumerateStudents();
        while (records.hasMoreElements()) {
            Student student = records.nextElement();
            if (student.getName().toLowerCase(java.util.Locale.ROOT).contains(normalized)) {
                return student;
            }
        }
        return null;
    }
}
