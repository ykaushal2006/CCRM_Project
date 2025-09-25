package edu.ccrm.service;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.CourseCode;
import edu.ccrm.domain.Enrollment;
import edu.ccrm.domain.Student;
import edu.ccrm.exceptions.DuplicateEnrollmentException;
import edu.ccrm.exceptions.MaxCreditLimitExceededException;

import java.util.Optional;

public interface EnrollmentService {
    Enrollment enroll(Student s, Course c) throws DuplicateEnrollmentException, MaxCreditLimitExceededException;
    void unenroll(Student s, CourseCode code);
    void recordMarks(Student s, CourseCode code, double marks) throws IllegalStateException;
    Optional<Enrollment> getEnrollment(Student s, CourseCode code);
}
