package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;

    public Student create(Student student) {
        Assert.notNull(student, "Student must not be null");
        log.info("Creating new student");
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Student with email " + student.getEmail() + " already exists");
        }
        return studentRepository.save(student);
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        Assert.notNull(id, "Student id must not be null");
        return studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id " + id));
    }

    public Student update(Long id, Student student) {
        Assert.notNull(id, "Student id must not be null");
        Assert.notNull(student, "Student must not be null");
        Student existing = findById(id);
        if (studentRepository.existsByEmailAndIdNot(student.getEmail(), id)) {
            throw new IllegalArgumentException("Student with email " + student.getEmail() + " already exists");
        }
        existing.setFirstName(student.getFirstName());
        existing.setLastName(student.getLastName());
        existing.setEmail(student.getEmail());
        return studentRepository.save(existing);
    }

    public void delete(Long id) {
        Assert.notNull(id, "Student id must not be null");
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException("Student not found with id " + id);
        }
        studentRepository.deleteById(id);
    }
}
