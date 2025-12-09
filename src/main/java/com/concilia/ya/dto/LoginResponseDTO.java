package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDTO {

    private String token;
    private Integer idUsuario;
    private String username;
    private String email;
    private String roles;
}
