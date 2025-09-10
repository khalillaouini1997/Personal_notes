package com.kl.personaltaskmanager.service;

import com.kl.personaltaskmanager.exception.UserAlreadyExistsException;
import com.kl.personaltaskmanager.exception.UserNotFoundException;
import com.kl.personaltaskmanager.mapper.UserMapper;
import com.kl.personaltaskmanager.model.User;
import com.kl.personaltaskmanager.model.dto.ChangePasswordDTO;
import com.kl.personaltaskmanager.model.dto.UserCreateDTO;
import com.kl.personaltaskmanager.model.dto.UserDTO;
import com.kl.personaltaskmanager.repository.UserRepository;
import com.kl.personaltaskmanager.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserDTO signup(UserCreateDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists: " + dto.getUsername());
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())  // <-- add this line
                .password(passwordEncoder.encode(dto.getPassword()))
                .roles(Set.of("USER"))
                .build();

        return userMapper.toDTO(userRepository.save(user));
    }


    @Override
    public UserDTO findByUsername(String username) {
        return userMapper.toDTO(userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username)));
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDTO)
                .toList();
    }

    @Override
    public UserDTO getCurrentUser() {
        String username = SecurityUtils.getCurrentUsername();
        return findByUsername(username);
    }

    @Override
    public UserDTO updateCurrentUser(UserDTO update) {
        String username = SecurityUtils.getCurrentUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        if (update.getEmail() != null) {
            user.setEmail(update.getEmail());
        }
        return userMapper.toDTO(userRepository.save(user));
    }

    @Override
    public void changePassword(ChangePasswordDTO dto) {
        String username = SecurityUtils.getCurrentUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}
