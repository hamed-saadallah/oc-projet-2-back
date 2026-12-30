package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class StudentServiceTest {
    private static final Long ID = 1L;
    private static final String FIRST_NAME = "Jane";
    private static final String LAST_NAME = "Smith";
    private static final String EMAIL = "jane.smith@example.com";

    @Mock
    private StudentRepository studentRepository;
    @InjectMocks
    private StudentService studentService;

    @Test
    public void test_create_null_student_throws_IllegalArgumentException() {
        // GIVEN

        // THEN
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> studentService.create(null));
    }

    @Test
    public void test_create_already_exist_email_throws_IllegalArgumentException() {
        // GIVEN
        Student student = buildStudent();
        when(studentRepository.existsByEmail(EMAIL)).thenReturn(true);

        // THEN
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> studentService.create(student));
        verify(studentRepository, never()).save(any());
    }

    @Test
    public void test_create_student() {
        // GIVEN
        Student student = buildStudent();
        when(studentRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(studentRepository.save(student)).thenReturn(student);

        // WHEN
        Student created = studentService.create(student);

        // THEN
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());
        assertThat(studentCaptor.getValue()).isEqualTo(student);
        assertThat(created).isEqualTo(student);
    }

    @Test
    public void test_findAll_returns_students() {
        // GIVEN
        Student student = buildStudent();
        when(studentRepository.findAll()).thenReturn(List.of(student));

        // WHEN
        List<Student> students = studentService.findAll();

        // THEN
        assertThat(students).containsExactly(student);
    }

    @Test
    public void test_findById_success() {
        // GIVEN
        Student student = buildStudent();
        student.setId(ID);
        when(studentRepository.findById(ID)).thenReturn(Optional.of(student));

        // WHEN
        Student found = studentService.findById(ID);

        // THEN
        assertThat(found).isEqualTo(student);
    }

    @Test
    public void test_findById_not_found_throws_EntityNotFoundException() {
        // GIVEN
        when(studentRepository.findById(ID)).thenReturn(Optional.empty());

        // THEN
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> studentService.findById(ID));
    }

    @Test
    public void test_update_student() {
        // GIVEN
        Student existing = buildStudent();
        existing.setId(ID);
        Student changes = new Student();
        changes.setFirstName("Updated");
        changes.setLastName("Name");
        changes.setEmail("updated@example.com");
        when(studentRepository.findById(ID)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmailAndIdNot("updated@example.com", ID)).thenReturn(false);
        when(studentRepository.save(existing)).thenReturn(existing);

        // WHEN
        Student updated = studentService.update(ID, changes);

        // THEN
        assertThat(updated.getFirstName()).isEqualTo("Updated");
        assertThat(updated.getLastName()).isEqualTo("Name");
        assertThat(updated.getEmail()).isEqualTo("updated@example.com");
        verify(studentRepository).save(existing);
    }

    @Test
    public void test_update_duplicate_email_throws_IllegalArgumentException() {
        // GIVEN
        Student existing = buildStudent();
        existing.setId(ID);
        Student changes = new Student();
        changes.setFirstName(FIRST_NAME);
        changes.setLastName(LAST_NAME);
        changes.setEmail("other@example.com");
        when(studentRepository.findById(ID)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmailAndIdNot("other@example.com", ID)).thenReturn(true);

        // THEN
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> studentService.update(ID, changes));
        verify(studentRepository, never()).save(any());
    }

    @Test
    public void test_update_not_found_throws_EntityNotFoundException() {
        // GIVEN
        Student changes = buildStudent();
        when(studentRepository.findById(ID)).thenReturn(Optional.empty());

        // THEN
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> studentService.update(ID, changes));
    }

    @Test
    public void test_delete_student() {
        // GIVEN
        when(studentRepository.existsById(ID)).thenReturn(true);

        // WHEN
        studentService.delete(ID);

        // THEN
        verify(studentRepository).deleteById(ID);
    }

    @Test
    public void test_delete_not_found_throws_EntityNotFoundException() {
        // GIVEN
        when(studentRepository.existsById(ID)).thenReturn(false);

        // THEN
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> studentService.delete(ID));
        verify(studentRepository, never()).deleteById(any());
    }

    private Student buildStudent() {
        Student student = new Student();
        student.setFirstName(FIRST_NAME);
        student.setLastName(LAST_NAME);
        student.setEmail(EMAIL);
        return student;
    }
}
