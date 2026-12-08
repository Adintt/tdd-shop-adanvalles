package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/*
 * TODO: Tests unitarios de User.
 *
 * Ideas de tests:
 *   - shouldCreateUserWithIdNameAndSurname
 *   - shouldRejectEmptyName
 *   - shouldRejectNullSurname
 *
 * Pista: assertThrows(...) te devuelve la excepción, así puedes comprobar también su mensaje.
 */
class UserTest {
    private static final long USER_ID = 1L;
    private static final String VALID_NAME = "Pepito";
    private static final String VALID_SURNAME = "Garcia";

    @Test
    void shouldCreateUserWithIdNameAndSurname() {
        // Arrange
        long userId = USER_ID;
        String name = VALID_NAME;
        String surname = VALID_SURNAME;

        // Act
        User user = new User(userId, name, surname);

        // Assert
        assertEquals(userId, user.getId());
        assertEquals(name, user.getName());
        assertEquals(surname, user.getSurname());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectEmptyName(String invalidName) {
        // Arrange
        long userId = USER_ID;
        String surname = VALID_SURNAME;

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new User(userId, invalidName, surname)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("name"));
    }

}
