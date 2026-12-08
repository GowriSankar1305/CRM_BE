package com.gowrisankar.crm.authservice.dto;

import lombok.Data;

@Data
public class KeyCloakUserDto {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
}
