package com.akash.user_service.mapper;

import com.akash.user_service.dto.UserProfile;
import com.akash.user_service.dto.UserRequestDTO;
import com.akash.user_service.dto.UserResponseDTO;
import com.akash.user_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    User toEntity(UserRequestDTO dto);

    UserResponseDTO toResponse(User user);

    List<UserResponseDTO> toResponseList(List<User> users);

    @Mapping(target = "userId", source = "id")
    UserProfile toProfile(UserResponseDTO user);

    void updateEntity(UserRequestDTO dto, @MappingTarget User user);

}
