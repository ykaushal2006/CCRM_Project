package edu.ccrm.service.impl;

import edu.ccrm.domain.Student;
import edu.ccrm.service.StudentService;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryStudentService implements StudentService {
    private final Map<String, Student> byReg = new LinkedHashMap<>();

    @Override
    public Student addStudent(Student s) {
        byReg.put(s.getRegNo(), s);
        return s;
    }

    @Override
    public List<Student> listAll() {
        return new ArrayList<>(byReg.values());
    }

    @Override
    public Optional<Student> findByRegNo(String regNo) {
        return Optional.ofNullable(byReg.get(regNo));
    }

    @Override
    public void deactivateStudent(String regNo) {
        Student s = byReg.get(regNo);
        if (s != null) s.deactivate();
    }

    @Override
    public List<Student> search(String query) {
        String q = query.toLowerCase();
        return byReg.values().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(q) || s.getRegNo().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
