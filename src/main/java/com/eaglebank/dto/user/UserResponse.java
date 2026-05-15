package com.eaglebank.dto.user;

import java.time.OffsetDateTime;

public record UserResponse(
        String id,
        String name,
        AddressDto address,
        String phoneNumber,
        String email,
        OffsetDateTime createdTimestamp,
        OffsetDateTime updatedTimestamp
) {
}
