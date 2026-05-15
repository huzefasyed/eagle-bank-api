package com.eaglebank.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private Address address;
    private String phoneNumber;
    private String email;
    private String passwordHash;
    private OffsetDateTime createdTimestamp;
    private OffsetDateTime updatedTimestamp;
}
