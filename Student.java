public class Student {
    private final int rollNumber;
    private final String name;
    private final String course;
    private final double marks;

    public Student(int rollNumber, String name, String course, double marks) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.course = course;
        this.marks = marks;
    }

    public int getRollNumber() {
        return rollNumber;
    }

    public void displayDetails() {
        System.out.println("Roll Number: " + rollNumber);
        System.out.println("Name: " + name);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
    }

    public String toFileLine() {
        return rollNumber + "\t" + name + "\t" + course + "\t" + marks;
    }
}