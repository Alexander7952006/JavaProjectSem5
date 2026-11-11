package com.example.student.service;

import com.example.student.dto.user.UserRequest;
import com.example.student.dto.user.UserResponse;
import com.example.student.dto.user.UserResponseList;
import com.example.student.exception.EmailAlreadyExistsException;
import com.example.student.exception.EntityNotFoundException;
import com.example.student.mapper.UserMapperImpl;
import com.example.student.model.Role;
import com.example.student.model.User;
import com.example.student.repository.UserRepository;
import com.example.student.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, new UserMapperImpl(), passwordEncoder);
    }

    @Test
    void register_success_encodesPasswordAndSaves() {
        when(userRepository.existsByEmail("a@b.c")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");

        boolean result = service.register(new UserRequest("a@b.c", "pass", Set.of(Role.TEACHER)));

        assertTrue(result);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("encoded", captor.getValue().getPassword());
    }

    @Test
    void register_blankPassword_savedWithoutEncoding() {
        when(userRepository.existsByEmail("a@b.c")).thenReturn(false);

        boolean result = service.register(new UserRequest("a@b.c", " ", Set.of(Role.TEACHER)));

        assertTrue(result);
        verifyNoInteractions(passwordEncoder);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void findByEmail_found() {
        User user = User.builder().email("a@b.c").password("p").build();
        when(userRepository.findByEmail("a@b.c")).thenReturn(Optional.of(user));

        assertSame(user, service.findByEmail("a@b.c"));
    }

    @Test
    void save_success() {
        when(userRepository.existsByEmail("a@b.c")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        UserResponse response = service.save(new UserRequest("a@b.c", "pass", Set.of(Role.ADMIN)));

        assertEquals(7L, response.getId());
        assertEquals("a@b.c", response.getEmail());
        assertEquals(Set.of(Role.ADMIN), response.getRoles());
    }

    @Test
    void save_emailAlreadyExists_throws() {
        when(userRepository.existsByEmail("a@b.c")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> service.save(new UserRequest("a@b.c", "pass", Set.of(Role.ADMIN))));
    }

    @Test
    void updateUser_changesRoles() {
        User existing = User.builder().email("a@b.c").password("p").roles(Set.of(Role.TEACHER)).build();
        when(userRepository.findByEmail("a@b.c")).thenReturn(Optional.of(existing));

        service.updateUser(new UserRequest("a@b.c", null, Set.of(Role.ADMIN)));

        assertEquals(Set.of(Role.ADMIN), existing.getRoles());
    }

    @Test
    void deleteById_callsRepository() {
        service.deleteById(4L);

        verify(userRepository).deleteById(4L);
    }
}
