package com.example.student;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

class StudentApplicationTest {

    @Test
    void main_startsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            StudentApplication.main(new String[]{});

            spring.verify(() -> SpringApplication.run(eq(StudentApplication.class), any(String[].class)), times(1));
        }
    }

    @Test
    void constructor_createsInstance() {
        assertNotNull(new StudentApplication());
    }
}
