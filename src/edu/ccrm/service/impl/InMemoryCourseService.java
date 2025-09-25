package edu.ccrm.service.impl;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.CourseCode;
import edu.ccrm.service.CourseService;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class InMemoryCourseService implements CourseService {
    private final Map<CourseCode, Course> byCode = new LinkedHashMap<>();

    @Override
    public Course addCourse(Course c) {
        byCode.put(c.getCode(), c);
        return c;
    }

    @Override
    public List<Course> listAll() {
        return new ArrayList<>(byCode.values());
    }

    @Override
    public Optional<Course> findByCode(CourseCode code) {
        return Optional.ofNullable(byCode.get(code));
    }

    @Override
    public Stream<Course> streamAll() {
        return byCode.values().stream();
    }

    @Override
    public List<Course> search(String query) {
        String q = query.toLowerCase();
        return byCode.values().stream()
                .filter(c -> c.getTitle().toLowerCase().contains(q) ||
                        c.getCode().getCode().toLowerCase().contains(q) ||
                        c.getDepartment().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
