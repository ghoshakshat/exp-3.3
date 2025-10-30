// Mini Project: Online Student Management System Using Spring + Hibernate (Simulated for ByteXL)

import java.util.*;

// ---- Model Classes ----
class Course {
    private int courseId;
    private String courseName;
    private String duration;

    public Course(int courseId, String courseName, String duration) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.duration = duration;
    }

    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getDuration() { return duration; }

    public String toString() {
        return courseId + " | " + courseName + " | Duration: " + duration;
    }
}

class Student {
    private int studentId;
    private String name;
    private Course course;
    private double balance;

    public Student(int studentId, String name, Course course, double balance) {
        this.studentId = studentId;
        this.name = name;
        this.course = course;
        this.balance = balance;
    }

    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public Course getCourse() { return course; }
    public double getBalance() { return balance; }

    public void setName(String name) { this.name = name; }
    public void setCourse(Course course) { this.course = course; }
    public void setBalance(double balance) { this.balance = balance; }

    public String toString() {
        return studentId + " | " + name + " | " + course.getCourseName() + " | Balance: ₹" + balance;
    }
}

// ---- DAO Layer (Simulated Hibernate CRUD) ----
class StudentDAO {
    private List<Student> students = new ArrayList<>();

    public void addStudent(Student s) { students.add(s); }
    public List<Student> getAllStudents() { return students; }

    public Student findStudentById(int id) {
        for (Student s : students) {
            if (s.getStudentId() == id) return s;
        }
        return null;
    }

    public void updateStudent(Student s, String newName, Course newCourse) {
        s.setName(newName);
        s.setCourse(newCourse);
    }

    public void deleteStudent(int id) {
        students.removeIf(s -> s.getStudentId() == id);
    }
}

// ---- Service Layer (Simulated Transaction Management) ----
class FeeService {
    // Simulate @Transactional behaviour
    public boolean processPayment(Student s, double amount) {
        if (amount <= 0) return false;
        try {
            s.setBalance(s.getBalance() - amount);
            if (s.getBalance() < 0) throw new Exception("Insufficient funds!");
            return true;
        } catch (Exception e) {
            System.out.println("Transaction rolled back due to: " + e.getMessage());
            return false;
        }
    }

    public boolean refundAmount(Student s, double amount) {
        if (amount <= 0) return false;
        s.setBalance(s.getBalance() + amount);
        return true;
    }
}

// ---- Configuration Simulation (like @Configuration + @Bean) ----
class AppConfig {
    public Course course1() { return new Course(101, "Java Development", "3 Months"); }
    public Course course2() { return new Course(102, "Cybersecurity", "4 Months"); }
    public StudentDAO studentDAO() { return new StudentDAO(); }
    public FeeService feeService() { return new FeeService(); }
}

// ---- Main Controller / Application ----
public class OnlineStudentManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AppConfig config = new AppConfig();
        StudentDAO dao = config.studentDAO();
        FeeService feeService = config.feeService();

        System.out.println("=== Online Student Management System ===");

        boolean exit = false;
        while (!exit) {
            System.out.println("\n1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Update Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Fee Payment");
            System.out.println("6. Refund Fee");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Student ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.println("Choose Course: 1. Java  2. Cybersecurity");
                    int c = sc.nextInt();
                    Course course = (c == 1) ? config.course1() : config.course2();
                    System.out.print("Enter Initial Balance: ");
                    double bal = sc.nextDouble();
                    dao.addStudent(new Student(id, name, course, bal));
                    System.out.println("Student added successfully!");
                    break;

                case 2:
                    System.out.println("\n--- Student List ---");
                    for (Student s : dao.getAllStudents()) System.out.println(s);
                    break;

                case 3:
                    System.out.print("Enter Student ID to update: ");
                    int uid = sc.nextInt();
                    sc.nextLine();
                    Student stu = dao.findStudentById(uid);
                    if (stu != null) {
                        System.out.print("Enter New Name: ");
                        String newName = sc.nextLine();
                        System.out.println("Choose New Course: 1. Java  2. Cybersecurity");
                        int newC = sc.nextInt();
                        Course newCourse = (newC == 1) ? config.course1() : config.course2();
                        dao.updateStudent(stu, newName, newCourse);
                        System.out.println("Student updated successfully!");
                    } else System.out.println("Student not found!");
                    break;

                case 4:
                    System.out.print("Enter Student ID to delete: ");
                    int did = sc.nextInt();
                    dao.deleteStudent(did);
                    System.out.println("Student deleted successfully!");
                    break;

                case 5:
                    System.out.print("Enter Student ID: ");
                    int pid = sc.nextInt();
                    Student pStu = dao.findStudentById(pid);
                    if (pStu != null) {
                        System.out.print("Enter Payment Amount: ");
                        double amt = sc.nextDouble();
                        if (feeService.processPayment(pStu, amt))
                            System.out.println("Payment Successful!");
                    } else System.out.println("Student not found!");
                    break;

                case 6:
                    System.out.print("Enter Student ID: ");
                    int rid = sc.nextInt();
                    Student rStu = dao.findStudentById(rid);
                    if (rStu != null) {
                        System.out.print("Enter Refund Amount: ");
                        double amt = sc.nextDouble();
                        if (feeService.refundAmount(rStu, amt))
                            System.out.println("Refund Successful!");
                    } else System.out.println("Student not found!");
                    break;

                case 7:
                    exit = true;
                    System.out.println("Exiting System...");
                    break;

                default:
                    System.out.println("Invalid option!");
            }
        }
        sc.close();
    }
}
