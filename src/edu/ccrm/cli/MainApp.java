package edu.ccrm.cli;

import edu.ccrm.config.AppConfig;
import edu.ccrm.domain.*;
import edu.ccrm.exceptions.DuplicateEnrollmentException;
import edu.ccrm.exceptions.MaxCreditLimitExceededException;
import edu.ccrm.io.BackupService;
import edu.ccrm.io.ImportExportService;
import edu.ccrm.service.EnrollmentService;
import edu.ccrm.service.StudentService;
import edu.ccrm.service.CourseService;
import edu.ccrm.service.impl.InMemoryCourseService;
import edu.ccrm.service.impl.InMemoryStudentService;
import edu.ccrm.service.impl.SimpleEnrollmentService;
import edu.ccrm.util.RecursionUtil;
import edu.ccrm.util.Validators;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main CLI Application
 */
public class MainApp {

    private final StudentService studentService = new InMemoryStudentService();
    private final CourseService courseService = new InMemoryCourseService();
    private final EnrollmentService enrollmentService = new SimpleEnrollmentService();
    private final ImportExportService ioService = new ImportExportService();
    private final BackupService backupService = new BackupService();
    private final AppConfig cfg = AppConfig.getInstance();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.seedDemoData();
        app.run();
    }

    private void seedDemoData() {
        Instructor ins = new Instructor("Dr. Ada Lovelace", "ada@uni.edu", "CS");
        Course c1 = new Course.Builder("CS101").title("Intro to CS").credits(4).semester(Semester.SPRING).department("CS").instructor(ins).build();
        Course c2 = new Course.Builder("MA101").title("Calculus I").credits(3).semester(Semester.SPRING).department("Math").build();
        courseService.addCourse(c1);
        courseService.addCourse(c2);

        Student s1 = new Student("REG001", "Alice Smith", "alice@uni.edu", LocalDate.of(2002,5,1));
        Student s2 = new Student("REG002", "Bob Kumar", "bob@uni.edu", LocalDate.of(2001,2,2));
        studentService.addStudent(s1);
        studentService.addStudent(s2);
    }

    private void run() {
        boolean exit = false;
        while (!exit) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": manageStudents(); break;
                case "2": manageCourses(); break;
                case "3": manageEnrollments(); break;
                case "4": importExport(); break;
                case "5": backupAndReports(); break;
                case "6": exit = true; break;
                default: System.out.println("Invalid option");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("\n=== CCRM Main Menu ===");
        System.out.println("1. Manage Students");
        System.out.println("2. Manage Courses");
        System.out.println("3. Manage Enrollments & Grades");
        System.out.println("4. Import/Export Data");
        System.out.println("5. Backup & Reports");
        System.out.println("6. Exit");
        System.out.print("Select: ");
    }

    // ---------- STUDENT CLI ----------
    private void manageStudents() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Students --");
            System.out.println("1. Add Student");
            System.out.println("2. List Students");
            System.out.println("3. Search Student");
            System.out.println("4. Deactivate Student");
            System.out.println("5. Back");
            System.out.print("Choice: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": addStudentCLI(); break;
                case "2": listStudentsCLI(); break;
                case "3": searchStudentCLI(); break;
                case "4": deactivateStudentCLI(); break;
                case "5": back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void addStudentCLI() {
        System.out.print("RegNo: "); String reg = scanner.nextLine().trim();
        System.out.print("Full name: "); String name = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        if (!Validators.isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }
        Student s = new Student(reg, name, email, LocalDate.now());
        studentService.addStudent(s);
        System.out.println("Added: " + s.profileSummary());
    }

    private void listStudentsCLI() {
        System.out.println("Students:");
        studentService.listAll().forEach(s -> System.out.println(" - " + s.profileSummary()));
    }

    private void searchStudentCLI() {
        System.out.print("Query (name/reg): ");
        String q = scanner.nextLine().trim();
        studentService.search(q).forEach(s -> {
            System.out.println(s);
            System.out.println("-----");
        });
    }

    private void deactivateStudentCLI() {
        System.out.print("RegNo to deactivate: ");
        String reg = scanner.nextLine().trim();
        studentService.deactivateStudent(reg);
        System.out.println("Deactivated if existed.");
    }

    // ---------- COURSES CLI ----------
    private void manageCourses() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Courses --");
            System.out.println("1. Add Course");
            System.out.println("2. List Courses");
            System.out.println("3. Search Courses");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": addCourseCLI(); break;
                case "2": listCoursesCLI(); break;
                case "3": searchCoursesCLI(); break;
                case "4": back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void addCourseCLI() {
        System.out.print("Code(e.g. CS101): "); String code = scanner.nextLine().trim();
        System.out.print("Title: "); String title = scanner.nextLine().trim();
        System.out.print("Credits: "); int credits = Validators.parseIntSafe(scanner.nextLine(), 3);
        System.out.print("Department: "); String dept = scanner.nextLine().trim();
        Course c = new Course.Builder(code).title(title).credits(credits).semester(Semester.SPRING).department(dept).build();
        courseService.addCourse(c);
        System.out.println("Added: " + c);
    }

    private void listCoursesCLI() {
        courseService.listAll().forEach(c -> System.out.println(" - " + c));
    }

    private void searchCoursesCLI() {
        System.out.print("Query: ");
        String q = scanner.nextLine().trim();
        courseService.search(q).forEach(System.out::println);
    }

    // ---------- ENROLLMENTS ----------
    private void manageEnrollments() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Enrollment --");
            System.out.println("1. Enroll student");
            System.out.println("2. Unenroll");
            System.out.println("3. Record Marks");
            System.out.println("4. Print Transcript");
            System.out.println("5. Back");
            System.out.print("Choice: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": enrollCLI(); break;
                case "2": unenrollCLI(); break;
                case "3": recordMarksCLI(); break;
                case "4": printTranscriptCLI(); break;
                case "5": back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void enrollCLI() {
        System.out.print("Student RegNo: "); String reg = scanner.nextLine().trim();
        System.out.print("Course Code: "); String code = scanner.nextLine().trim();
        var sOpt = studentService.findByRegNo(reg);
        var cOpt = courseService.findByCode(new CourseCode(code));
        if (sOpt.isEmpty() || cOpt.isEmpty()) {
            System.out.println("Student or Course not found.");
            return;
        }
        try {
            enrollmentService.enroll(sOpt.get(), cOpt.get());
            System.out.println("Enrolled.");
        } catch (DuplicateEnrollmentException | MaxCreditLimitExceededException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void unenrollCLI() {
        System.out.print("Student RegNo: "); String reg = scanner.nextLine().trim();
        System.out.print("Course Code: "); String code = scanner.nextLine().trim();
        var sOpt = studentService.findByRegNo(reg);
        if (sOpt.isPresent()) {
            enrollmentService.unenroll(sOpt.get(), new CourseCode(code));
            System.out.println("Unenrolled if existed.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private void recordMarksCLI() {
        System.out.print("Student RegNo: "); String reg = scanner.nextLine().trim();
        System.out.print("Course Code: "); String code = scanner.nextLine().trim();
        System.out.print("Marks (0-100): "); double marks = Double.parseDouble(scanner.nextLine().trim());
        var sOpt = studentService.findByRegNo(reg);
        if (sOpt.isPresent()) {
            try {
                enrollmentService.recordMarks(sOpt.get(), new CourseCode(code), marks);
                System.out.println("Recorded.");
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        } else {
            System.out.println("Student not found.");
        }
    }

    private void printTranscriptCLI() {
        System.out.print("RegNo: "); String reg = scanner.nextLine().trim();
        var sOpt = studentService.findByRegNo(reg);
        if (sOpt.isPresent()) {
            System.out.println(sOpt.get().toString());
        } else {
            System.out.println("Student not found.");
        }
    }

    // ---------- IMPORT/EXPORT ----------
    private void importExport() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Import/Export --");
            System.out.println("1. Export Data");
            System.out.println("2. Import Students");
            System.out.println("3. Import Courses");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": exportDataCLI(); break;
                case "2": importStudentsCLI(); break;
                case "3": importCoursesCLI(); break;
                case "4": back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void exportDataCLI() {
        Path folder = cfg.getDataFolder().resolve("exports");
        try {
            Path sFile = ioService.exportStudents(folder, studentService.listAll());
            Path cFile = ioService.exportCourses(folder, courseService.listAll());
            System.out.println("Exported to: " + folder);
            System.out.println("Files: " + sFile.getFileName() + ", " + cFile.getFileName());
        } catch (IOException ex) {
            System.out.println("Export failed: " + ex.getMessage());
        }
    }

    private void importStudentsCLI() {
        System.out.print("Path to students.csv: ");
        String p = scanner.nextLine().trim();
        try {
            var arr = ioService.importStudents(Path.of(p));
            arr.forEach(studentService::addStudent);
            System.out.println("Imported students: " + arr.size());
        } catch (IOException ex) {
            System.out.println("Import failed: " + ex.getMessage());
        }
    }

    private void importCoursesCLI() {
        System.out.print("Path to courses.csv: ");
        String p = scanner.nextLine().trim();
        try {
            var arr = ioService.importCourses(Path.of(p));
            arr.forEach(courseService::addCourse);
            System.out.println("Imported courses: " + arr.size());
        } catch (IOException ex) {
            System.out.println("Import failed: " + ex.getMessage());
        }
    }

    // ---------- BACKUP & REPORTS ----------
    private void backupAndReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Backup & Reports --");
            System.out.println("1. Backup export folder");
            System.out.println("2. Show backup size (recursive)");
            System.out.println("3. GPA Distribution (Stream)");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": backupCLI(); break;
                case "2": showBackupSizeCLI(); break;
                case "3": gpaDistributionCLI(); break;
                case "4": back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void backupCLI() {
        Path export = cfg.getDataFolder().resolve("exports");
        try {
            Path b = backupService.backupFolder(export);
            System.out.println("Backup created at: " + b);
        } catch (IOException ex) {
            System.out.println("Backup failed: " + ex.getMessage());
        }
    }

    private void showBackupSizeCLI() {
        Path backups = cfg.getDataFolder().resolve("backups");
        try {
            long size = RecursionUtil.directorySizeRecursive(backups);
            System.out.println("Total backup size (bytes): " + size);
        } catch (IOException ex) {
            System.out.println("Failed to compute size: " + ex.getMessage());
        }
    }

    private void gpaDistributionCLI() {
        var gpas = studentService.listAll().stream().mapToDouble(Student::computeGPA).boxed().collect(Collectors.toList());
        if (gpas.isEmpty()) {
            System.out.println("No students.");
            return;
        }
        double avg = gpas.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        System.out.printf("Students: %d, Average GPA: %.2f\n", gpas.size(), avg);
        // simple histogram
        Map<Integer, Long> bucket = gpas.stream()
                .collect(Collectors.groupingBy(g -> (int)Math.floor(g), Collectors.counting()));
        System.out.println("GPA buckets:");
        bucket.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));
    }
}
