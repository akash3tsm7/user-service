package com.akash.user_service.repository;

import com.akash.user_service.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** JPA slice against in-memory H2. */
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User newUser(String email) {
        return new User("Akash", email, "9999999999", 22, new BigDecimal("50000"));
    }

    @Test
    void savePersistsUserWithGeneratedId() {
        User saved = userRepository.saveAndFlush(newUser("akash@example.com"));

        assertNotNull(saved.getId());
    }

    @Test
    void existsByEmail() {
        userRepository.saveAndFlush(newUser("akash@example.com"));

        assertTrue(userRepository.existsByEmail("akash@example.com"));
        assertFalse(userRepository.existsByEmail("other@example.com"));
    }

    @Test
    void existsByEmailAndIdNot_ignoresTheUsersOwnRow() {
        User saved = userRepository.saveAndFlush(newUser("akash@example.com"));

        assertFalse(userRepository.existsByEmailAndIdNot("akash@example.com", saved.getId()));
        assertTrue(userRepository.existsByEmailAndIdNot("akash@example.com", saved.getId() + 1));
    }

    @Test
    void uniqueEmailConstraintIsEnforcedByTheDatabase() {
        userRepository.saveAndFlush(newUser("akash@example.com"));

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(newUser("akash@example.com")));
    }
}
