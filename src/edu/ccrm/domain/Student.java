package edu.ccrm.domain;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Student domain
 */
public class Student extends Person {
    private String regNo;
    private boolean active;
    private final Map<CourseCode, Enrollment> enrollments = new LinkedHashMap<>();
    private LocalDate dob;

    public Student(String regNo, String fullName, String email, LocalDate dob) {
        super(fullName, email);
        this.regNo = regNo;
        this.active = true;
        this.dob = dob;
    }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }

    public Collection<Enrollment> getEnrollments() {
        return Collections.unmodifiableCollection(enrollments.values());
    }

    public void enroll(Enrollment e) {
        enrollments.put(e.getCourse().getCode(), e);
    }

    public void unenroll(CourseCode code) {
        enrollments.remove(code);
    }

    public Optional<Enrollment> getEnrollment(CourseCode code) {
        return Optional.ofNullable(enrollments.get(code));
    }

    public double computeGPA() {
        // Weighted average by credits
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : enrollments.values()) {
            if (e.getGrade() != null) {
                totalPoints += e.getGrade().getPoints() * e.getCourse().getCredits();
                totalCredits += e.getCourse().getCredits();
            }
        }
        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    @Override
    public String profileSummary() {
        return String.format("Student %s (%s) RegNo: %s Status:%s Enrolled:%d",
                fullName, id.substring(0,6), regNo, active ? "ACTIVE" : "INACTIVE", enrollments.size());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(profileSummary()).append("\n");
        sb.append("DOB: ").append(dob).append("\n");
        sb.append("Enrollments:\n");
        enrollments.values().forEach(e -> sb.append("  ").append(e).append("\n"));
        sb.append(String.format("GPA: %.2f", computeGPA()));
        return sb.toString();
    }
}
