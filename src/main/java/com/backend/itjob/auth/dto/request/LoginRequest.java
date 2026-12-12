package com.backend.itjob.auth.dto.request;

import com.backend.itjob.auth.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;

    private boolean rememberMe;

    /** The login page used: each role signs in on its own page. Missing = the candidate page. */
    private Role role;
}
