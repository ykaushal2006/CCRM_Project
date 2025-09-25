package edu.ccrm.service.impl;

import edu.ccrm.config.AppConfig;
import edu.ccrm.domain.Course;
import edu.ccrm.domain.CourseCode;
import edu.ccrm.domain.Enrollment;
import edu.ccrm.domain.Student;
import edu.ccrm.exceptions.DuplicateEnrollmentException;
import edu.ccrm.exceptions.MaxCreditLimitExceededException;
import edu.ccrm.service.EnrollmentService;

import java.util.Optional;

public class SimpleEnrollmentService implements EnrollmentService {
    private final AppConfig cfg = AppConfig.getInstance();

    @Override
    public Enrollment enroll(Student s, Course c) throws DuplicateEnrollmentException, MaxCreditLimitExceededException {
        assert s != null && c != null;
        CourseCode code = c.getCode();
        if (s.getEnrollment(code).isPresent()) {
            throw new DuplicateEnrollmentException("Student already enrolled in " + code);
        }

        int currentCredits = s.getEnrollments().stream().mapToInt(e -> e.getCourse().getCredits()).sum();
        if (currentCredits + c.getCredits() > cfg.getMaxCreditsPerSemester()) {
            throw new MaxCreditLimitExceededException("Adding course exceeds max credits: " + cfg.getMaxCreditsPerSemester());
        }

        Enrollment e = new Enrollment(c);
        s.enroll(e);
        return e;
    }

    @Override
    public void unenroll(Student s, CourseCode code) {
        s.unenroll(code);
    }

    @Override
    public void recordMarks(Student s, CourseCode code, double marks) {
        Optional<Enrollment> e = s.getEnrollment(code);
        if (e.isEmpty()) throw new IllegalStateException("Not enrolled");
        e.get().recordMarks(marks);
    }

    @Override
    public Optional<Enrollment> getEnrollment(Student s, CourseCode code) {
        return s.getEnrollment(code);
    }
}
