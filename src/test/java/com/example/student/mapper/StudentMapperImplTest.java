package com.example.student.mapper;

import com.example.student.dto.*;
import com.example.student.model.Student;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentMapperImplTest {

    private final StudentMapperImpl mapper = new StudentMapperImpl();

    private Student student(long id, String name) {
        Student s = new Student();
        s.setId(id);
        s.setName(name);
        s.setSurname("Ivanov");
        s.setPhoneNumber("123");
        s.setEmail("i@example.com");
        return s;
    }

    @Test
    void requestToStudent() {
        Student s = mapper.requestToStudent(new StudentRequest("Ivan", "Ivanov", "123", "i@example.com"));

        assertEquals("Ivan", s.getName());
        assertEquals("Ivanov", s.getSurname());
        assertEquals("123", s.getPhoneNumber());
        assertEquals("i@example.com", s.getEmail());
    }

    @Test
    void studentToResponse() {
        StudentResponse r = mapper.studentToResponse(student(2L, "Petr"));

        assertEquals(2L, r.getId());
        assertEquals("Petr", r.getName());
        assertEquals("Ivanov", r.getSurname());
    }

    @Test
    void studentToStudentResponseForList() {
        StudentResponseForList r = mapper.studentToStudentResponseForList(student(3L, "Oleg"));

        assertEquals(3L, r.getId());
        assertEquals("Oleg", r.getName());
    }

    @Test
    void studentListToStudentResponseList() {
        StudentResponseList r = mapper.studentListToStudentResponseList(
                List.of(student(1L, "A"), student(2L, "B")));

        assertEquals(2, r.getTotalCount());
        assertEquals("B", r.getResponse().get(1).getName());
    }
}
