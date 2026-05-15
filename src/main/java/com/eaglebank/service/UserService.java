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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator idGenerator;

    public UserService(UserRepository userRepository,
                       AccountRepository accountRepository,
                       PasswordEncoder passwordEncoder,
                       IdGenerator idGenerator) {

        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.idGenerator = idGenerator;
    }

    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("A user with this email already exists");
        }

        OffsetDateTime now = OffsetDateTime.now();
        User user = User.builder()
                .id(idGenerator.newUserId())
                .name(request.name())
                .address(toAddress(request.address()))
                .phoneNumber(request.phoneNumber())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();

        userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse fetchUser(String userId, String authenticatedUserId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        requireOwner(userId, authenticatedUserId);
        return toResponse(user);
    }

    public UserResponse updateUser(String userId, UpdateUserRequest request, String authenticatedUserId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        requireOwner(userId, authenticatedUserId);

        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.address() != null) {
            user.setAddress(toAddress(request.address()));
        }
        if (request.phoneNumber() != null) {
            user.setPhoneNumber(request.phoneNumber());
        }
        if (request.email() != null && !request.email().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new ConflictException("A user with this email already exists");
            }
            // Re-save with new email so the email index is rebuilt.
            userRepository.deleteById(user.getId());
            user.setEmail(request.email());
        }

        user.setUpdatedTimestamp(OffsetDateTime.now());
        userRepository.save(user);
        return toResponse(user);
    }

    public void deleteUser(String userId, String authenticatedUserId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        requireOwner(userId, authenticatedUserId);

        if (accountRepository.existsByOwnerUserId(user.getId())) {
            throw new ConflictException("User has bank accounts and cannot be deleted");
        }
        userRepository.deleteById(user.getId());
    }

    private void requireOwner(String userId, String authenticatedUserId) {

        if (!userId.equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to access this user");
        }
    }

    static Address toAddress(AddressDto dto) {

        return Address.builder()
                .line1(dto.line1())
                .line2(dto.line2())
                .line3(dto.line3())
                .town(dto.town())
                .county(dto.county())
                .postcode(dto.postcode())
                .build();
    }

    static UserResponse toResponse(User user) {

        Address a = user.getAddress();
        AddressDto address = new AddressDto(
                a.getLine1(), a.getLine2(), a.getLine3(),
                a.getTown(), a.getCounty(), a.getPostcode());
        return new UserResponse(
                user.getId(),
                user.getName(),
                address,
                user.getPhoneNumber(),
                user.getEmail(),
                user.getCreatedTimestamp(),
                user.getUpdatedTimestamp()
        );
    }
}
