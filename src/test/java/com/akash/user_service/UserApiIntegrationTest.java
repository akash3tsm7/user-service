package com.akash.user_service;

import com.akash.user_service.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Full integration test: real controller, validation, service, JPA and H2. Nothing is mocked. */
@SpringBootTest
@AutoConfigureMockMvc
class UserApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
    }

    private static String body(String name, String email) {
        return "{\"name\":\"" + name + "\",\"email\":\"" + email
                + "\",\"phone\":\"9999999999\",\"age\":22,\"monthlyIncome\":50000.00}";
    }

    private long createUser(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON).content(body(name, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }

    @Test
    void createThenGet() throws Exception {
        long id = createUser("Akash", "akash@example.com");

        mockMvc.perform(get("/api/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Akash"))
                .andExpect(jsonPath("$.email").value("akash@example.com"));
    }

    @Test
    void duplicateEmail_returns409() throws Exception {
        createUser("Akash", "akash@example.com");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Other", "akash@example.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void updateChangesData_andRejectsEmailOfAnotherUser() throws Exception {
        long id = createUser("Akash", "akash@example.com");
        createUser("Ravi", "ravi@example.com");

        mockMvc.perform(put("/api/users/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Akash K", "akash@example.com")))   // own email is fine
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Akash K"));

        mockMvc.perform(put("/api/users/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Akash K", "ravi@example.com")))    // someone else's email
                .andExpect(status().isConflict());
    }

    @Test
    void profileEndpoint_isWhatLoanApplicationConsumes() throws Exception {
        long id = createUser("Akash", "akash@example.com");

        mockMvc.perform(get("/api/users/" + id + "/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(id))
                .andExpect(jsonPath("$.age").value(22))
                .andExpect(jsonPath("$.monthlyIncome").value(50000.0));
    }

    @Test
    void deleteThenGet_returns404() throws Exception {
        long id = createUser("Akash", "akash@example.com");

        mockMvc.perform(delete("/api/users/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/users/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidPayload_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"age\":10,\"monthlyIncome\":-5}"))
                .andExpect(status().isBadRequest());
    }
}
