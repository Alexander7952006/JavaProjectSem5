package com.example.student.service.impl;

import com.example.student.dto.user.UserRequest;
import com.example.student.dto.user.UserResponse;
import com.example.student.dto.user.UserResponseList;
import com.example.student.exception.EmailAlreadyExistsException;
import com.example.student.exception.EntityNotFoundException;
import com.example.student.mapper.UserMapper;
import com.example.student.model.User;
import com.example.student.repository.UserRepository;
import com.example.student.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean register(UserRequest userRequest) {
        User user = userMapper.toEntity(userRequest);
        if (user == null || user.getEmail() == null) {
            log.warn("Регистрация отклонена: не указан email");
            return false;
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("Регистрация отклонена: email {} уже занят", user.getEmail());
            return false;
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userRepository.save(user);
        log.info("Зарегистрирован пользователь {}", user.getEmail());
        return true;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(
                        ()->new EntityNotFoundException(
                                MessageFormat.format("User with email {0} not found!", email)));
    }

    @Transactional(readOnly = true)
    @Override
    public UserResponseList findAll() {
        log.debug("Запрос списка пользователей");
        return userMapper.toListResponse(userRepository.findAll());
    }

    @Transactional
    @Override
    public UserResponse save(UserRequest userRequest) {
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            log.warn("Пользователь не создан: email {} уже занят", userRequest.getEmail());
            throw new EmailAlreadyExistsException(
                    MessageFormat.format("Email {0} is already exists", userRequest.getEmail()));
        } else {
            User user = new User();
            user.setEmail(userRequest.getEmail());
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
            user.setRoles(userRequest.getRoles());
            User saved = userRepository.save(user);
            log.info("Создан пользователь {} с ролями {}", saved.getEmail(), saved.getRoles());
            return userMapper.toResponse(saved);
        }
    }

    @Transactional
    @Override
    public UserResponse updateUser(UserRequest userRequest) {
        User existedUser = findByEmail(userRequest.getEmail());
        existedUser.setEmail(userRequest.getEmail());
        existedUser.setRoles(userRequest.getRoles());
        log.info("Изменены роли пользователя {}: {}", existedUser.getEmail(), userRequest.getRoles());
        return null;
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
        log.info("Удалён пользователь id={}", id);
    }
}
