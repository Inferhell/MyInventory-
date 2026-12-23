package com.myinventory.dto;

import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(

        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(
                min = 8,
                message = "La contraseña debe tener al menos 8 caracteres"
        )
        String newPassword

) {}