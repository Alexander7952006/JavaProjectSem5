package com.example.student.controller;

import com.example.student.dto.user.UserRequest;
import com.example.student.dto.user.UserResponse;
import com.example.student.dto.user.UserResponseList;
import com.example.student.model.Role;
import com.example.student.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private UserController controller;

    @BeforeEach
    void setUp() {
        controller = new UserController(userService);
    }

    @Test
    void getAllUsers() {
        UserResponseList expected = new UserResponseList(List.of(), 0);
        when(userService.findAll()).thenReturn(expected);

        assertSame(expected, controller.getAllUsers());
    }

    @Test
    void save() {
        UserRequest request = new UserRequest("a@b.c", "p", Set.of(Role.ADMIN));
        UserResponse expected = new UserResponse(1L, "a@b.c", Set.of(Role.ADMIN));
        when(userService.save(request)).thenReturn(expected);

        assertSame(expected, controller.save(request));
    }

}
