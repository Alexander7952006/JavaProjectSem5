package com.example.student.mapper;

import com.example.student.dto.user.UserRequest;
import com.example.student.dto.user.UserResponse;
import com.example.student.dto.user.UserResponseList;
import com.example.student.model.Role;
import com.example.student.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserMapperImplTest {

    private final UserMapperImpl mapper = new UserMapperImpl();

    private User user(long id, String email) {
        return User.builder().id(id).email(email).password("p").roles(Set.of(Role.ADMIN)).build();
    }

    @Test
    void toResponse() {
        UserResponse r = mapper.toResponse(user(1L, "a@b.c"));

        assertEquals(1L, r.getId());
        assertEquals("a@b.c", r.getEmail());
        assertEquals(Set.of(Role.ADMIN), r.getRoles());
    }

    @Test
    void toEntity() {
        User u = mapper.toEntity(new UserRequest("a@b.c", "secret", Set.of(Role.TEACHER)));

        assertEquals("a@b.c", u.getEmail());
        assertEquals("secret", u.getPassword());
        assertEquals(Set.of(Role.TEACHER), u.getRoles());
    }

    @Test
    void toResponseList() {
        List<UserResponse> list = mapper.toResponseList(List.of(user(1L, "a@b.c"), user(2L, "d@e.f")));

        assertEquals(2, list.size());
        assertEquals("d@e.f", list.get(1).getEmail());
    }

}
