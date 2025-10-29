// dto/LoginRequest.java
package com.roboadvisor.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}