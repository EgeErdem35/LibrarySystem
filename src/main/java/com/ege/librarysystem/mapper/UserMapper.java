package com.ege.librarysystem.mapper;

import com.ege.librarysystem.dto.response.UserResponse;
import com.ege.librarysystem.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
