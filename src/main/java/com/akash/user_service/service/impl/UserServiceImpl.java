package com.akash.user_service.service.impl;

import com.akash.user_service.mapper.UserMapper;
import com.akash.user_service.service.UserService;
import com.akash.user_service.dto.UserProfile;
import com.akash.user_service.dto.UserRequestDTO;
import com.akash.user_service.dto.UserResponseDTO;
import com.akash.user_service.entity.User;
import com.akash.user_service.exception.EmailAlreadyExistsException;
import com.akash.user_service.exception.UserNotFoundException;
import com.akash.user_service.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO requestDTO){

        if(userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDTO.getEmail());
        }

        User user = userMapper.toEntity(requestDTO);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponseDTO getUserById(Long id){

        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {

        return userMapper.toResponseList(userRepository.findAll());
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        if (userRepository.existsByEmailAndIdNot(requestDTO.getEmail(), id)) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDTO.getEmail());
        }

        userMapper.updateEntity(requestDTO, user);

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);

    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        userRepository.delete(user);
    }

    @Override
    public UserProfile getUserProfile(Long userId) {

        UserResponseDTO user = getUserById(userId);

        return userMapper.toProfile(user);
    }
}
