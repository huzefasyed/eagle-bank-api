package com.eaglebank.controller;

import com.eaglebank.dto.user.AddressDto;
import com.eaglebank.dto.user.CreateUserRequest;
import com.eaglebank.dto.user.UserResponse;
import com.eaglebank.exception.ForbiddenException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.service.JwtService;
import com.eaglebank.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private UserService userService;
    @MockBean private JwtService jwtService;

    @Test
    void createUserReturns201WithUserBody() throws Exception {
        UserResponse response = sampleResponse("usr-1");
        when(userService.createUser(any())).thenReturn(response);

        CreateUserRequest body = new CreateUserRequest(
                "Alice Example",
                new AddressDto("1 High Street", null, null, "Leeds", "West Yorkshire", "LS1 1AA"),
                "+447700900123",
                "alice@example.com",
                "correctHorseBatteryStaple"
        );

        mockMvc.perform(post("/v1/users")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("usr-1"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createUserReturns400WhenRequiredFieldsMissing() throws Exception {
        String body = """
                { "name": "" }
                """;

        mockMvc.perform(post("/v1/users")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @WithMockUser(username = "usr-1")
    void fetchUserReturns200ForOwner() throws Exception {
        when(userService.fetchUser(eq("usr-1"), eq("usr-1"))).thenReturn(sampleResponse("usr-1"));

        mockMvc.perform(get("/v1/users/usr-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("usr-1"));
    }

    @Test
    @WithMockUser(username = "usr-1")
    void fetchUserReturns403WhenAccessingAnotherUser() throws Exception {
        when(userService.fetchUser(eq("usr-2"), eq("usr-1")))
                .thenThrow(new ForbiddenException("You are not allowed to access this user"));

        mockMvc.perform(get("/v1/users/usr-2"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You are not allowed to access this user"));
    }

    @Test
    @WithMockUser(username = "usr-1")
    void fetchUserReturns404WhenUserDoesNotExist() throws Exception {
        when(userService.fetchUser(eq("usr-missing"), eq("usr-1")))
                .thenThrow(new ResourceNotFoundException("User not found: usr-missing"));

        mockMvc.perform(get("/v1/users/usr-missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: usr-missing"));
    }

    private static UserResponse sampleResponse(String id) {
        return new UserResponse(
                id,
                "Alice Example",
                new AddressDto("1 High Street", null, null, "Leeds", "West Yorkshire", "LS1 1AA"),
                "+447700900123",
                "alice@example.com",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );
    }
}
