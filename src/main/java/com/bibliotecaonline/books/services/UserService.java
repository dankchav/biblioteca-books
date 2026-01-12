package com.bibliotecaonline.books.services;

import com.bibliotecaonline.books.dto.CreateUserRequest;
import com.bibliotecaonline.books.dto.UserDTO;
import com.bibliotecaonline.books.model.User;
import com.bibliotecaonline.books.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserDTO createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(request.getPassword());
        User saved = userRepository.save(user);
        UserDTO dto = new UserDTO();
        dto.setId(saved.getId());
        dto.setEmail(saved.getEmail());
        dto.setName(saved.getName());
        dto.setPassword(saved.getPassword());
        return dto;
    }

}