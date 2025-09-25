package edu.ccrm.service;

import edu.ccrm.domain.Student;

import java.util.List;
import java.util.Optional;

public interface StudentService extends Searchable<Student> {
    Student addStudent(Student s);
    List<Student> listAll();
    Optional<Student> findByRegNo(String regNo);
    void deactivateStudent(String regNo);
}
