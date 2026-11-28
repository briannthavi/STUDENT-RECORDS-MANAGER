import java.util.Date;

public final class Student {
    private final String id;
    private final String name;
    private final String course;
    private final double mark;
    private final Date dateAdded;

    public Student(String id, String name, String course, double mark, Date dateAdded) {
        if (id == null || !id.matches("STU-\\d{6}")) {
            throw new IllegalArgumentException("Student ID must use the format STU-123456.");
        }
        this.name = validateText(name, "Student name");
        this.course = validateText(course, "Course");
        if (Double.isNaN(mark) || Double.isInfinite(mark) || mark < 0 || mark > 100) {
            throw new IllegalArgumentException("Mark must be a number from 0 to 100.");
        }
        if (dateAdded == null) {
            throw new IllegalArgumentException("Date added is required.");
        }

        this.id = id;
        this.mark = mark;
        this.dateAdded = new Date(dateAdded.getTime());
    }

    private static String validateText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.indexOf(',') >= 0 || trimmed.indexOf('\n') >= 0 || trimmed.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(label + " cannot contain commas or line breaks.");
        }
        return trimmed;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    public double getMark() {
        return mark;
    }

    public Date getDateAdded() {
        return new Date(dateAdded.getTime());
    }
}
