import java.util.Random;
import java.util.List;

public final class StudentIDGenerator {
    private final Random random = new Random();

    public String generateUniqueId(List<Student> students) {
        while (true) {
            String candidate = String.format(java.util.Locale.ROOT, "STU-%06d",
                    100000 + random.nextInt(900000));
            boolean alreadyUsed = false;
            for (Student student : students) {
                if (student.getId().equals(candidate)) {
                    alreadyUsed = true;
                    break;
                }
            }
            if (!alreadyUsed) {
                return candidate;
            }
        }
    }
}
