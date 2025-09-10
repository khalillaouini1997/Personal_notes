package com.kl.personaltaskmanager.mapper;

import com.kl.personaltaskmanager.model.User;
import com.kl.personaltaskmanager.model.dto.UserCreateDTO;
import com.kl.personaltaskmanager.model.dto.UserDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDTO(User user);
    User toEntity(UserCreateDTO dto);
}