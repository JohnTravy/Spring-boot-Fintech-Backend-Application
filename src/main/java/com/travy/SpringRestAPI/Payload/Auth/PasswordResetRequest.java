package com.travy.SpringRestAPI.Payload.Auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetRequest {
    private String email;
    private String otpCode;
    private String newPassword;
}