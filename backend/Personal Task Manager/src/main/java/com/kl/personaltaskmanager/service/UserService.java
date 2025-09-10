package com.kl.personaltaskmanager.service;

import com.kl.personaltaskmanager.model.dto.ChangePasswordDTO;
import com.kl.personaltaskmanager.model.dto.UserCreateDTO;
import com.kl.personaltaskmanager.model.dto.UserDTO;

import java.util.List;

public interface UserService {

    UserDTO signup(UserCreateDTO userCreateDTO);

    UserDTO findByUsername(String username);

    List<UserDTO> getAllUsers();

    UserDTO getCurrentUser();

    UserDTO updateCurrentUser(UserDTO update);

    void changePassword(ChangePasswordDTO dto);
}
