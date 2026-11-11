package com.example.student.controller;

import com.example.student.dto.*;
import com.example.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    private StudentController controller;

    @BeforeEach
    void setUp() {
        controller = new StudentController(studentService);
    }

    @Test
    void findAll() {
        StudentResponseList expected = new StudentResponseList(List.of(), 0);
        when(studentService.findAll()).thenReturn(expected);

        assertSame(expected, controller.findAll());
    }

    @Test
    void findStudentById() {
        StudentFullResponse expected = new StudentFullResponse(1L, "Ivan", "Ivanov", "1", "a@b.c");
        when(studentService.findById(1L)).thenReturn(expected);

        assertSame(expected, controller.findStudentById(1L));
    }

    @Test
    void getFullInfoById() {
        StudentFullResponse expected = new StudentFullResponse(2L, "Petr", "Petrov", "2", "d@e.f");
        when(studentService.findById(2L)).thenReturn(expected);

        assertSame(expected, controller.getFullInfoById(2L));
    }

}
