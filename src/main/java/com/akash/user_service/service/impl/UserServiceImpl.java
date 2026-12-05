package com.akash.user_service.service.impl;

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

    public UserServiceImpl(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO requestDTO){

        if(userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDTO.getEmail());
        }

        User user = new User(requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhone(), requestDTO.getAge(), requestDTO.getMonthlyIncome());

        User savedUser = userRepository.save(user);

        return convertToResponseDTO(savedUser);
    }

    @Override
    public UserResponseDTO getUserById(Long id){

        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        return convertToResponseDTO(user);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        if (userRepository.existsByEmailAndIdNot(requestDTO.getEmail(), id)) {
            throw new EmailAlreadyExistsException("Email already exists: " + requestDTO.getEmail());
        }

        user.setName(requestDTO.getName());
        user.setEmail(requestDTO.getEmail());
        user.setPhone(requestDTO.getPhone());
        user.setAge(requestDTO.getAge());
        user.setMonthlyIncome(requestDTO.getMonthlyIncome());

        User updatedUser = userRepository.save(user);

        return convertToResponseDTO(updatedUser);

    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        userRepository.delete(user);
    }

    private UserResponseDTO convertToResponseDTO(User user){

        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getAge(), user.getMonthlyIncome());
    }

    @Override
    public UserProfile getUserProfile(Long userId) {

        UserResponseDTO user = getUserById(userId);

        return new UserProfile(user.getId(), user.getAge(), user.getMonthlyIncome());
    }
}
