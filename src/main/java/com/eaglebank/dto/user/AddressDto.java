package com.eaglebank.dto.user;

import jakarta.validation.constraints.NotBlank;

public record AddressDto(
        @NotBlank(message = "line1 is required") String line1,
        String line2,
        String line3,
        @NotBlank(message = "town is required") String town,
        @NotBlank(message = "county is required") String county,
        @NotBlank(message = "postcode is required") String postcode
) {
}
