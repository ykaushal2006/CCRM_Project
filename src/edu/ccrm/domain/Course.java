package edu.ccrm.domain;

import java.util.Objects;

/**
 * Course domain with Builder pattern and nested static class
 */
public class Course {
    private final CourseCode code;
    private final String title;
    private final int credits;
    private final Semester semester;
    private final String department;
    private Instructor instructor;
    private boolean active = true;

    private Course(Builder b) {
        this.code = b.code;
        this.title = b.title;
        this.credits = b.credits;
        this.semester = b.semester;
        this.department = b.department;
        this.instructor = b.instructor;
    }

    public CourseCode getCode() { return code; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public Instructor getInstructor() { return instructor; }
    public void setInstructor(Instructor i) { this.instructor = i; }
    public Semester getSemester() { return semester; }
    public String getDepartment() { return department; }
    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }

    @Override
    public String toString() {
        return String.format("%s - %s (%dcr) %s %s", code, title, credits,
                instructor == null ? "[No Instructor]" : "Instructor:"+instructor.getFullName(),
                active ? "" : "[INACTIVE]");
    }

    public static class Builder {
        private final CourseCode code;
        private String title;
        private int credits;
        private Semester semester;
        private String department;
        private Instructor instructor;

        public Builder(String code) {
            this.code = new CourseCode(code);
        }

        public Builder title(String t) { this.title = t; return this; }
        public Builder credits(int c) { this.credits = c; return this; }
        public Builder semester(Semester s) { this.semester = s; return this; }
        public Builder department(String d) { this.department = d; return this; }
        public Builder instructor(Instructor i) { this.instructor = i; return this; }

        public Course build() {
            Objects.requireNonNull(title, "title required");
            if (credits <= 0) throw new IllegalArgumentException("credits must be >0");
            return new Course(this);
        }
    }
}
