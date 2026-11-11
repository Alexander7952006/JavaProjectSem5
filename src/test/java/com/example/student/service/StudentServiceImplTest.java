package com.example.student.service;

import com.example.student.dto.*;
import com.example.student.exception.EntityNotFoundException;
import com.example.student.mapper.StudentMapperImpl;
import com.example.student.model.Student;
import com.example.student.repository.StudentRepository;
import com.example.student.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new StudentServiceImpl(studentRepository, new StudentMapperImpl());
    }

    private Student student(Long id, String name, String surname) {
        Student s = new Student();
        s.setId(id);
        s.setName(name);
        s.setSurname(surname);
        s.setPhoneNumber("111");
        s.setEmail("old@example.com");
        return s;
    }

    @Test
    void save_returnsSavedStudent() {
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        StudentResponse response = service.save(new StudentRequest("Ivan", "Ivanov", "123", "i@example.com"));

        assertEquals(1L, response.getId());
        assertEquals("Ivan", response.getName());
        assertEquals("Ivanov", response.getSurname());
    }

    @Test
    void findAll_returnsListAndCount() {
        when(studentRepository.findAll()).thenReturn(List.of(
                student(1L, "Ivan", "Ivanov"),
                student(2L, "Petr", "Petrov")));

        StudentResponseList response = service.findAll();

        assertEquals(2, response.getTotalCount());
        assertEquals("Petr", response.getResponse().get(1).getName());
    }

    @Test
    void update_changesPhoneAndEmail() {
        Student existing = student(1L, "Ivan", "Ivanov");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        service.update(1L, new StudentUpdateRequest("999", "new@example.com"));

        assertEquals("999", existing.getPhoneNumber());
        assertEquals("new@example.com", existing.getEmail());
    }

    @Test
    void update_nullFieldsAreIgnored() {
        Student existing = student(1L, "Ivan", "Ivanov");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        service.update(1L, new StudentUpdateRequest(null, null));

        assertEquals("111", existing.getPhoneNumber());
        assertEquals("old@example.com", existing.getEmail());
    }

}
