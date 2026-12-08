package org.kata.store.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

/*
 * TODO: Tests unitarios de UserService con Mockito.
 *
 * El UserRepository es una dependencia: aquí se sustituye por un mock, nunca por la implementación real.
 *
 * Ideas de tests:
 *   - shouldSaveNewUser                      -> verify(userRepository).save(...)
 *   - shouldRejectUserWithDuplicatedId       -> stub: when(...).thenReturn(true) + assertThrows
 *   - shouldNotSaveUserWithDuplicatedId      -> verify(userRepository, never()).save(any())
 *
 * Pista: puedes crear los mocks con mock(UserRepository.class) o con
 * @ExtendWith(MockitoExtension.class) y @Mock.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    private static final long USER_ID = 1L;
    private static final String VALID_NAME = "Pepito";
    private static final String VALID_SURNAME = "García";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldSaveNewUser() {
        // Arrange
        User user = createValidUser();
        when(userRepository.save(user)).thenReturn(user);

        // Act
        User savedUser = userService.save(user);

        // Assert
        assertEquals(user, savedUser);
        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectDuplicateUserWhenSaving() {
        // Arrange
        User user = createValidUser();
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.save(user)
        );

        // Assert
        assertTrue(exception.getMessage().contains("already exists"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullUserWhenSaving() {
        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.save(null)
        );

        // Assert
        assertTrue(exception.getMessage().toLowerCase().contains("user"));
        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldFindUserById() {
        // Arrange
        User expectedUser = createValidUser();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(expectedUser));

        // Act
        User foundUser = userService.findById(USER_ID);

        // Assert
        assertEquals(expectedUser, foundUser);
        verify(userRepository).findById(USER_ID);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.findById(USER_ID)
        );

        // Assert
        assertTrue(exception.getMessage().contains(String.valueOf(USER_ID)));
        verify(userRepository).findById(USER_ID);
    }

    private User createValidUser() {
        return new User(USER_ID, VALID_NAME, VALID_SURNAME);
    }
}
