package edu.ccrm.service;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.CourseCode;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface CourseService extends Searchable<Course> {
    Course addCourse(Course c);
    List<Course> listAll();
    Optional<Course> findByCode(CourseCode code);
    Stream<Course> streamAll();
}
