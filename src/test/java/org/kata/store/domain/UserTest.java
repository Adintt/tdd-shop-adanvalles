package org.kata.store.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
        String name = "Ana";
        String surname = "García";

        // Act
        User user = new User(userId, name, surname);

        // Assert
        assertEquals(userId, user.getId());
        assertEquals(name, user.getName());
        assertEquals(surname, user.getSurname());
    }
}
