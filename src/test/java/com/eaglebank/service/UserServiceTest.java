package com.eaglebank.service;

import com.eaglebank.domain.Address;
import com.eaglebank.domain.User;
import com.eaglebank.dto.user.AddressDto;
import com.eaglebank.dto.user.CreateUserRequest;
import com.eaglebank.dto.user.UpdateUserRequest;
import com.eaglebank.dto.user.UserResponse;
import com.eaglebank.exception.ConflictException;
import com.eaglebank.exception.ForbiddenException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.repository.AccountRepository;
import com.eaglebank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private IdGenerator idGenerator;

    @InjectMocks private UserService userService;

    private CreateUserRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateUserRequest(
                "Alice Example",
                new AddressDto("1 High Street", null, null, "Leeds", "West Yorkshire", "LS1 1AA"),
                "+447700900123",
                "alice@example.com",
                "correctHorseBatteryStaple"
        );
    }

    @Test
    void createUserPersistsHashedPasswordAndReturnsResponse() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(idGenerator.newUserId()).thenReturn("usr-abc123");
        when(passwordEncoder.encode("correctHorseBatteryStaple")).thenReturn("hashed");

        UserResponse response = userService.createUser(validRequest);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getId()).isEqualTo("usr-abc123");
        assertThat(saved.getEmail()).isEqualTo("alice@example.com");
        assertThat(saved.getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getCreatedTimestamp()).isNotNull();
        assertThat(response.id()).isEqualTo("usr-abc123");
        assertThat(response.email()).isEqualTo("alice@example.com");
    }

    @Test
    void createUserThrowsConflictWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(validRequest))
                .isInstanceOf(ConflictException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void fetchUserReturnsUserWhenOwner() {
        when(userRepository.findById("usr-1")).thenReturn(Optional.of(buildUser("usr-1")));

        UserResponse response = userService.fetchUser("usr-1", "usr-1");

        assertThat(response.id()).isEqualTo("usr-1");
    }

    @Test
    void fetchUserThrowsForbiddenWhenAccessingAnotherUser() {
        when(userRepository.findById("usr-1")).thenReturn(Optional.of(buildUser("usr-1")));

        assertThatThrownBy(() -> userService.fetchUser("usr-1", "usr-2"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void fetchUserThrowsNotFoundWhenUserMissing() {
        when(userRepository.findById("usr-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.fetchUser("usr-missing", "usr-missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateUserUpdatesProvidedFieldsOnly() {
        User existing = buildUser("usr-1");
        when(userRepository.findById("usr-1")).thenReturn(Optional.of(existing));

        UpdateUserRequest patch = new UpdateUserRequest("Alice Updated", null, null, null);

        UserResponse response = userService.updateUser("usr-1", patch, "usr-1");

        assertThat(response.name()).isEqualTo("Alice Updated");
        assertThat(response.email()).isEqualTo("alice@example.com");
        verify(userRepository).save(existing);
    }

    @Test
    void deleteUserSucceedsWhenUserHasNoAccounts() {
        when(userRepository.findById("usr-1")).thenReturn(Optional.of(buildUser("usr-1")));
        when(accountRepository.existsByOwnerUserId("usr-1")).thenReturn(false);

        userService.deleteUser("usr-1", "usr-1");

        verify(userRepository).deleteById("usr-1");
    }

    @Test
    void deleteUserThrowsConflictWhenUserHasAccounts() {
        when(userRepository.findById("usr-1")).thenReturn(Optional.of(buildUser("usr-1")));
        when(accountRepository.existsByOwnerUserId("usr-1")).thenReturn(true);

        assertThatThrownBy(() -> userService.deleteUser("usr-1", "usr-1"))
                .isInstanceOf(ConflictException.class);

        verify(userRepository, never()).deleteById(any());
    }

    private User buildUser(String id) {
        return User.builder()
                .id(id)
                .name("Alice Example")
                .email("alice@example.com")
                .phoneNumber("+447700900123")
                .passwordHash("hashed")
                .address(Address.builder()
                        .line1("1 High Street").town("Leeds")
                        .county("West Yorkshire").postcode("LS1 1AA").build())
                .createdTimestamp(OffsetDateTime.now())
                .updatedTimestamp(OffsetDateTime.now())
                .build();
    }
}
