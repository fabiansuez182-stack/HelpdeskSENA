package com.helpdesk.dto;

import com.helpdesk.enums.Rol;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private Long id;
    private String accessToken;
    private String refreshToken;
    private String email;
    private Rol rol;
}
