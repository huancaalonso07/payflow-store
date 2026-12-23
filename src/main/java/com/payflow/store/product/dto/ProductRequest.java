package com.payflow.store.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(

        @NotNull(message = "La categoria es obligatoria")
        UUID categoryId,

        @NotBlank(message = "El SKU es obligatorio")
        @Size(max = 50, message = "El SKU no puede superar los 50 carateres")
        String sku,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El  nombre no puede superar los 150 caracteres")
        String name,

        String description,

        @NotNull(message = "El precio es oblioatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal price,

        @Pattern(regexp = "[A-Z]{3}", message = "La moneda debe tener tres letras mayusculas")
        String currency
) {
}
