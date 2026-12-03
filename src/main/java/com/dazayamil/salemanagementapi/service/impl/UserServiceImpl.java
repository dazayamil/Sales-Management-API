package com.dazayamil.salemanagementapi.service.impl;

import com.dazayamil.salemanagementapi.dto.request.UserRequestDTO;
import com.dazayamil.salemanagementapi.dto.request.UserUpdateRequestDTO;
import com.dazayamil.salemanagementapi.dto.response.UserResponseDTO;
import com.dazayamil.salemanagementapi.exception.SelfModificationException;
import com.dazayamil.salemanagementapi.exception.UserNotFoundException;
import com.dazayamil.salemanagementapi.exception.UsernameAlreadyExistsException;
import com.dazayamil.salemanagementapi.mapper.UserMapper;
import com.dazayamil.salemanagementapi.model.entity.User;
import com.dazayamil.salemanagementapi.repository.UserRepository;
import com.dazayamil.salemanagementapi.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {
        // 1. Primero: ¿ya existe el username?
        if (userRepository.existsByUsername(dto.username())) {
            throw new UsernameAlreadyExistsException(dto.username());
        }

        // 2.hashear (BCrypt es lento a propósito)
        String hashedPassword = passwordEncoder.encode(dto.password());

        // 3. Construir con el HASH, nunca con dto.password()
        User user = User.builder()
                .username(dto.username())
                .password(hashedPassword)
                .role(dto.role())
                .build();

        User savedUser = userRepository.save(user);
        return userMapper.toResponseDTO(savedUser);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        List<User> users = userRepository.findAllByActiveTrue();
        return userMapper.toResponseDTOList(users);
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return userMapper.toResponseDTO(user);
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO dto) {
        // 1. Buscar al usuario activo, si no existe → 404
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        // Regla 1: nadie se edita a sí mismo
        if (isCurrentUser(user)) {
            throw new SelfModificationException();
        }

        // Regla 2: si el username cambió, no puede tenerlo otro
        if (!user.getUsername().equals(dto.username())
                && userRepository.existsByUsername(dto.username())) {
            throw new UsernameAlreadyExistsException(dto.username());
        }
        // 3. Actualizar solo username y role (el password no se toca)
        user.setUsername(dto.username());
        user.setRole(dto.role());
        // 4. Guardar y devolver el DTO
        User saved = userRepository.save(user);
        return userMapper.toResponseDTO(saved);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                        .orElseThrow(() -> new UserNotFoundException(id));
        if(isCurrentUser(user)){
            throw new SelfModificationException();
        }
        user.setActive(false);
        userRepository.save(user);
    }

    private boolean isCurrentUser(User user){
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        return user.getUsername().equals(currentUsername);
    }
}
