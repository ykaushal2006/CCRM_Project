package edu.ccrm.io;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.CourseCode;
import edu.ccrm.domain.Student;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Simple CSV-like import/export using NIO.2 and Streams.
 * Format:
 * students.csv: regNo,fullName,email,dob(yyyy-MM-dd)
 * courses.csv: code,title,credits,semester,department
 */
public class ImportExportService {

    public Path exportStudents(Path folder, List<Student> students) throws IOException {
        Files.createDirectories(folder);
        Path file = folder.resolve("students.csv");
        List<String> lines = students.stream()
                .map(s -> String.join(",", s.getRegNo(), escape(s.getFullName()), s.getEmail(), s.getCreatedAt().toString()))
                .collect(Collectors.toList());
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }

    public Path exportCourses(Path folder, List<Course> courses) throws IOException {
        Files.createDirectories(folder);
        Path file = folder.resolve("courses.csv");
        List<String> lines = courses.stream()
                .map(c -> String.join(",", c.getCode().getCode(), escape(c.getTitle()), String.valueOf(c.getCredits()), c.getSemester().name(), c.getDepartment()))
                .collect(Collectors.toList());
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }

    public List<Student> importStudents(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file)) {
            return lines.map(line -> {
                String[] parts = line.split(",", -1);
                String reg = parts[0];
                String name = unescape(parts[1]);
                String email = parts[2];
                LocalDate created = LocalDate.parse(parts[3]);
                // created used as createdAt; using same date for dob as placeholder
                Student s = new Student(reg, name, email, created);
                return s;
            }).collect(Collectors.toList());
        }
    }

    public List<Course> importCourses(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file)) {
            return lines.map(line -> {
                String[] parts = line.split(",", -1);
                String code = parts[0];
                String title = unescape(parts[1]);
                int credits = Integer.parseInt(parts[2]);
                Course c = new Course.Builder(code)
                        .title(title)
                        .credits(credits)
                        .semester(java.time.LocalDate.now().getMonthValue() <= 5 ? edu.ccrm.domain.Semester.SPRING : edu.ccrm.domain.Semester.FALL)
                        .department(parts[4])
                        .build();
                return c;
            }).collect(Collectors.toList());
        }
    }

    private String escape(String s) { return s.replace(",", "\\,"); }
    private String unescape(String s) { return s.replace("\\,", ","); }
}
