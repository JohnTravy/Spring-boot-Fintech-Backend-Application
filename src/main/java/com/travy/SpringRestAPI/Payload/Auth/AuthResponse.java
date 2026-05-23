package com.travy.SpringRestAPI.Payload.Auth;

import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private UserDetails user;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class UserDetails {
        private UUID id;
        private String fullName;
        private String email;
        private String phoneNumber;
        private Set<String> roles;
        private Integer accountStatus;
    }
}