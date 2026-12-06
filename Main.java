import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path DATA_FILE = Path.of("students.tsv").toAbsolutePath();

    public static void main(String[] args) {
        ArrayList<Student> students;

        try {
            students = loadStudents();
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not load student records: " + e.getMessage());
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();

                if (!scanner.hasNextLine()) {
                    break;
                }

                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            addStudent(scanner, students);
                            break;
                        case "2":
                            viewStudents(students);
                            break;
                        case "3":
                            searchStudent(scanner, students);
                            break;
                        case "4":
                            updateStudent(scanner, students);
                            break;
                        case "5":
                            deleteStudent(scanner, students);
                            break;
                        case "0":
                            System.out.println("Program closed.");
                            return;
                        default:
                            System.out.println("Invalid choice. Enter a number from 0 to 5.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                } catch (IOException e) {
                    System.out.println("Could not save the change: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Student Management System ---");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addStudent(Scanner scanner, ArrayList<Student> students)
            throws IOException {
        int rollNumber = readRollNumber(scanner);

        if (findIndex(students, rollNumber) >= 0) {
            System.out.println("A student with this roll number already exists.");
            return;
        }

        Student student = readStudentDetails(scanner, rollNumber);
        ArrayList<Student> updatedStudents = new ArrayList<>(students);
        updatedStudents.add(student);

        saveChanges(students, updatedStudents);
        System.out.println("Student added successfully.");
    }

    private static void viewStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }

        System.out.println("Total students: " + students.size());

        for (Student student : students) {
            System.out.println();
            student.displayDetails();
        }
    }

    private static void searchStudent(Scanner scanner, List<Student> students) {
        int index = findIndex(students, readRollNumber(scanner));

        if (index < 0) {
            System.out.println("Student not found.");
            return;
        }

        students.get(index).displayDetails();
    }

    private static void updateStudent(Scanner scanner, ArrayList<Student> students)
            throws IOException {
        int rollNumber = readRollNumber(scanner);
        int index = findIndex(students, rollNumber);

        if (index < 0) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Enter the updated details.");
        Student updatedStudent = readStudentDetails(scanner, rollNumber);
        ArrayList<Student> updatedStudents = new ArrayList<>(students);
        updatedStudents.set(index, updatedStudent);

        saveChanges(students, updatedStudents);
        System.out.println("Student updated successfully.");
    }

    private static void deleteStudent(Scanner scanner, ArrayList<Student> students)
            throws IOException {
        int index = findIndex(students, readRollNumber(scanner));

        if (index < 0) {
            System.out.println("Student not found.");
            return;
        }

        String answer = readInput(scanner, "Delete this student? (y/n): ");

        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        ArrayList<Student> updatedStudents = new ArrayList<>(students);
        updatedStudents.remove(index);

        saveChanges(students, updatedStudents);
        System.out.println("Student deleted successfully.");
    }

    private static int findIndex(List<Student> students, int rollNumber) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getRollNumber() == rollNumber) {
                return i;
            }
        }

        return -1;
    }

    private static int readRollNumber(Scanner scanner) {
        return parseRollNumber(readInput(scanner, "Enter roll number: "));
    }

    private static Student readStudentDetails(Scanner scanner, int rollNumber) {
        String name = validateText(readInput(scanner, "Enter name: "), "Name");
        String course = validateText(readInput(scanner, "Enter course: "), "Course");
        double marks = parseMarks(readInput(scanner, "Enter marks (0-100): "));

        return new Student(rollNumber, name, course, marks);
    }

    private static String readInput(Scanner scanner, String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            throw new IllegalArgumentException("Input ended.");
        }

        return scanner.nextLine().strip();
    }

    private static int parseRollNumber(String input) {
        int rollNumber;

        try {
            rollNumber = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Roll number must be a positive whole number.");
        }

        if (rollNumber <= 0) {
            throw new IllegalArgumentException("Roll number must be a positive whole number.");
        }

        return rollNumber;
    }

    private static double parseMarks(String input) {
        double marks;

        try {
            marks = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Marks must be a number between 0 and 100.");
        }

        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be a number between 0 and 100.");
        }

        return marks;
    }

    private static String validateText(String value, String field) {
        if (value.isBlank() || value.contains("\t")) {
            throw new IllegalArgumentException(field + " must contain text without tabs.");
        }

        return value;
    }

    private static ArrayList<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        List<String> lines;

        try {
            lines = Files.readAllLines(DATA_FILE);
        } catch (NoSuchFileException e) {
            return students;
        }

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\t", -1);

            try {
                if (fields.length != 4) {
                    throw new IllegalArgumentException("Expected four fields.");
                }

                int rollNumber = parseRollNumber(fields[0]);
                String name = validateText(fields[1], "Name");
                String course = validateText(fields[2], "Course");
                double marks = parseMarks(fields[3]);

                if (findIndex(students, rollNumber) >= 0) {
                    throw new IllegalArgumentException("Duplicate roll number.");
                }

                students.add(new Student(rollNumber, name, course, marks));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Line " + (i + 1) + " in students.tsv. " + e.getMessage());
            }
        }

        return students;
    }

    private static void saveChanges(ArrayList<Student> students, List<Student> updatedStudents)
            throws IOException {
        List<String> lines = new ArrayList<>();

        for (Student student : updatedStudents) {
            lines.add(student.toFileLine());
        }

        Path tempFile = Files.createTempFile(DATA_FILE.getParent(), "students-", ".tmp");

        try {
            Files.write(tempFile, lines);
            Files.move(tempFile, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tempFile);
        }

        students.clear();
        students.addAll(updatedStudents);
    }
}