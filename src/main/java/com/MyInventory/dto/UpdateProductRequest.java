package com.myinventory.dto;

import jakarta.validation.constraints.Digits;

import lombok.Data;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;

@Data
public class UpdateProductRequest {

    @NotBlank(
            message = "El nombre es obligatorio"
    )
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres")
    private String name;

    @Size(
            max = 300,
            message = "La descripción no puede superar los 300 caracteres"
    )
    private String description;

    @NotNull(
            message = "El precio es obligatorio"
    )
    @Positive(
            message = "El precio debe ser mayor que cero"
    )
    @Digits(integer = 10, fraction = 2, message = "Formato de precio inválido")
    private BigDecimal price;

    @NotNull(
            message = "La categoría es obligatoria"
    )
    private Long categoryId;

    @NotNull(
            message = "El proveedor es obligatorio"
    )
    private Long supplierId;
}