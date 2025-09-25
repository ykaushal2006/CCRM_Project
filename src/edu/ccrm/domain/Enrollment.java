package edu.ccrm.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Enrollment {
    private final Course course;
    private final LocalDate enrolledOn;
    private Grade grade = null;
    private Double marks = null; // percentage

    public Enrollment(Course course) {
        this.course = Objects.requireNonNull(course);
        this.enrolledOn = LocalDate.now();
    }

    public Course getCourse() { return course; }
    public LocalDate getEnrolledOn() { return enrolledOn; }
    public Grade getGrade() { return grade; }
    public Double getMarks() { return marks; }

    public void recordMarks(double marks) {
        this.marks = marks;
        this.grade = Grade.fromScore(marks);
    }

    @Override
    public String toString() {
        return String.format("%s [%dcr] Enrolled:%s Grade:%s Marks:%s",
                course.getCode(), course.getCredits(), enrolledOn, grade == null ? "N/A" : grade,
                marks == null ? "N/A" : String.format("%.1f", marks));
    }
}
