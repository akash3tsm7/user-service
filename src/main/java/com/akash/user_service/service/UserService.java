package com.akash.user_service.service;

import com.akash.user_service.dto.UserProfile;
import com.akash.user_service.dto.UserRequestDTO;
import com.akash.user_service.dto.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO requestDTO);

    UserResponseDTO getUserById(Long id);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO);

    void deleteUser(Long id);

    UserProfile getUserProfile(Long userId);
}
