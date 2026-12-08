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
    @Test
    void shouldCreateUserWithIdNameAndSurname() {
        // Arrange
        long userId = 1L;
        String name = "Pepito";
        String surname = "García";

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
        long userId = 1L;
        String surname = "García";

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new User(userId, invalidName, surname)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("name"));
    }

}
