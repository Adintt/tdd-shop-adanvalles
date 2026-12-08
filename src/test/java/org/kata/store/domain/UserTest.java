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

    //Se han quitado los arranges para no hacer codigo redundante

    @Test
    void shouldCreateUserWithIdNameAndSurname() {

        // Act
        User user = new User(USER_ID, VALID_NAME, VALID_SURNAME);

        // Assert
        assertEquals(USER_ID, user.getId());
        assertEquals(VALID_NAME, user.getName());
        assertEquals(VALID_SURNAME, user.getSurname());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectEmptyName(String invalidName) {

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new User(USER_ID, invalidName, VALID_SURNAME)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("name"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectNullSurname(String invalidSurname) {

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new User(USER_ID, VALID_NAME, invalidSurname)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("surname"));
    }

}
