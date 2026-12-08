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
import static org.mockito.Mockito.*;

/*
 * TODO: Tests unitarios de OrderService con Mockito.
 *
 * UserRepository y OrderRepository son dependencias: se sustituyen por dobles de prueba.
 *
 * Ideas de tests:
 *   - shouldCreateOrderInDraftForExistingUser      -> stub del usuario existente + verify del save
 *   - shouldRejectOrderForUnknownUser              -> stub: existe = false + assertThrows
 *   - shouldNotSaveOrderWhenUserDoesNotExist       -> verify(orderRepository, never()).save(any())
 *   - shouldRejectOrderWithInvalidPrice
 *   - shouldAdvanceOrderToNextStatus
 *   - shouldRejectInvalidStatusTransition
 *
 * Recuerda la diferencia:
 *   - Stub: la dependencia devuelve un valor fijo y compruebas el resultado (estado).
 *   - Mock: compruebas con verify que el servicio llamó a la dependencia (comportamiento).
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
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
        User user = new User(USER_ID, VALID_NAME, VALID_SURNAME);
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
        User user = new User(USER_ID, VALID_NAME, VALID_SURNAME);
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
        User expectedUser = new User(USER_ID, VALID_NAME, VALID_SURNAME);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(expectedUser));

        // Act
        User foundUser = userService.findById(USER_ID);

        // Assert
        assertEquals(expectedUser, foundUser);
        verify(userRepository).findById(USER_ID);
    }

}
