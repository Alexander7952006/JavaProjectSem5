package com.example.student.configuration;

import com.example.student.model.Student;
import com.example.student.model.User;
import com.example.student.repository.StudentRepository;
import com.example.student.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppInitializerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private StudentRepository studentRepository;

    @Test
    void init_emptyDatabase_createsUsersAndStudents() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        AppInitializer initializer = new AppInitializer(userRepository, passwordEncoder, studentRepository);

        initializer.init();

        verify(userRepository, times(3)).save(any(User.class));
        verify(studentRepository, times(5)).save(any(Student.class));
    }

    @Test
    void init_dataAlreadyExists_createsNothing() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(studentRepository.count()).thenReturn(5L);
        AppInitializer initializer = new AppInitializer(userRepository, passwordEncoder, studentRepository);

        initializer.init();

        verify(userRepository, never()).save(any(User.class));
        verify(studentRepository, never()).save(any(Student.class));
    }
}
