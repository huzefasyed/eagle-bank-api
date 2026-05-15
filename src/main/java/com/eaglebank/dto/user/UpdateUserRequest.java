package com.eaglebank.dto.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record UpdateUserRequest(
        String name,
        @Valid AddressDto address,
        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "phoneNumber must be E.164 format")
        String phoneNumber,
        @Email(message = "email must be valid") String email
) {
}
