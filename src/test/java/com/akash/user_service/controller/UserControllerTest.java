package com.akash.user_service.controller;

import com.akash.user_service.dto.UserProfile;
import com.akash.user_service.dto.UserRequestDTO;
import com.akash.user_service.dto.UserResponseDTO;
import com.akash.user_service.exception.EmailAlreadyExistsException;
import com.akash.user_service.exception.UserNotFoundException;
import com.akash.user_service.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Web slice: controller + validation + GlobalExceptionHandler; the service is mocked. */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private static final String VALID_BODY =
            "{\"name\":\"Akash\",\"email\":\"akash@example.com\",\"phone\":\"9999999999\",\"age\":22,\"monthlyIncome\":50000}";

    private static UserResponseDTO sampleUser() {
        return new UserResponseDTO(1L, "Akash", "akash@example.com", "9999999999", 22, new BigDecimal("50000"));
    }

    @Test
    void createUser_returns201() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(sampleUser());

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("akash@example.com"));
    }

    @Test
    void createUser_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"A\",\"email\":\"not-an-email\",\"age\":22,\"monthlyIncome\":50000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_under18_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"A\",\"email\":\"a@example.com\",\"age\":17,\"monthlyIncome\":50000}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_zeroIncome_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"A\",\"email\":\"a@example.com\",\"age\":22,\"monthlyIncome\":0}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_missingBody_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_duplicateEmail_returns409() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenThrow(new EmailAlreadyExistsException("Email already exists: akash@example.com"));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getUser_returns200() throws Exception {
        when(userService.getUserById(1L)).thenReturn(sampleUser());

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Akash"));
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        when(userService.getUserById(9L)).thenThrow(new UserNotFoundException("User not found with ID: 9"));

        mockMvc.perform(get("/api/users/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getUser_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/users/abc")).andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void getAllUsers_returnsList() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void updateUser_returns200() throws Exception {
        when(userService.updateUser(any(Long.class), any(UserRequestDTO.class))).thenReturn(sampleUser());

        mockMvc.perform(put("/api/users/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/api/users/1")).andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_notFound_returns404() throws Exception {
        doThrow(new UserNotFoundException("User not found with ID: 9")).when(userService).deleteUser(9L);

        mockMvc.perform(delete("/api/users/9")).andExpect(status().isNotFound());
    }

    @Test
    void getProfile_returnsOnlyAgeAndIncome() throws Exception {
        when(userService.getUserProfile(1L)).thenReturn(new UserProfile(1L, 22, new BigDecimal("50000")));

        mockMvc.perform(get("/api/users/1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.age").value(22))
                .andExpect(jsonPath("$.email").doesNotExist());
    }
}
