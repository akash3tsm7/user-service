package com.akash.user_service.service.impl;

import com.akash.user_service.dto.UserProfile;
import com.akash.user_service.dto.UserRequestDTO;
import com.akash.user_service.dto.UserResponseDTO;
import com.akash.user_service.entity.User;
import com.akash.user_service.exception.EmailAlreadyExistsException;
import com.akash.user_service.exception.UserNotFoundException;
import com.akash.user_service.mapper.UserMapper;
import com.akash.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, Mappers.getMapper(UserMapper.class));
    }

    private static UserRequestDTO request(String name, String email) {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName(name);
        dto.setEmail(email);
        dto.setPhone("9999999999");
        dto.setAge(22);
        dto.setMonthlyIncome(new BigDecimal("50000"));
        return dto;
    }

    private static User existingUser() {
        return new User("Akash", "akash@example.com", "9999999999", 22, new BigDecimal("50000"));
    }

    @Test
    void createUser_savesAndReturnsDto() {
        when(userRepository.existsByEmail("akash@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO response = userService.createUser(request("Akash", "akash@example.com"));

        assertEquals("Akash", response.getName());
        assertEquals("akash@example.com", response.getEmail());
        assertEquals(22, response.getAge());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateEmail_throwsAndDoesNotSave() {
        when(userRepository.existsByEmail("akash@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.createUser(request("Akash", "akash@example.com")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_notFound() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(5L));
    }

    @Test
    void getAllUsers_mapsEveryUser() {
        when(userRepository.findAll()).thenReturn(List.of(existingUser(),
                new User("Ravi", "ravi@example.com", null, 30, new BigDecimal("40000"))));

        List<UserResponseDTO> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertEquals("Ravi", users.get(1).getName());
    }

    @Test
    void updateUser_changesFields() {
        User existing = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailAndIdNot("new@example.com", 1L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO response = userService.updateUser(1L, request("New Name", "new@example.com"));

        assertEquals("New Name", response.getName());
        assertEquals("new@example.com", response.getEmail());
    }

    @Test
    void updateUser_emailTakenByAnotherUser_throwsAndDoesNotSave() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));
        when(userRepository.existsByEmailAndIdNot("taken@example.com", 1L)).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.updateUser(1L, request("Akash", "taken@example.com")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_notFound() {
        when(userRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(9L, request("A", "a@example.com")));
    }

    @Test
    void deleteUser_deletesExistingUser() {
        User existing = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.deleteUser(1L);

        verify(userRepository).delete(existing);
    }

    @Test
    void deleteUser_notFound_doesNotDelete() {
        when(userRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(9L));

        verify(userRepository, never()).delete(any());
    }

    @Test
    void getUserProfile_exposesOnlyAgeAndIncome() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));

        UserProfile profile = userService.getUserProfile(1L);

        assertEquals(22, profile.age());
        assertEquals(0, new BigDecimal("50000").compareTo(profile.monthlyIncome()));
    }

    @Test
    void getUserProfile_notFound() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserProfile(7L));
    }
}
