package com.bigbasket.util;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductDTO {
    private Integer id;

    @NotBlank(message = "Product name cannot be blank")
    private String name;

    @Size(max = 200, message = "Description cannot exceed 200 characters")
    private String productDescription;

    @NotNull(message = "MRP price is required")
    @Positive(message = "MRP price must be positive")
    private Double mrpPrice;

    @NotNull(message = "Current price is required")
    @Positive(message = "Current price must be positive")
    private Double currentPrice;

    @Valid
    @NotNull(message = "Brand details required")
    private BrandDTO brand;

    @Valid
    @NotNull(message = "Warranty details required")
    private WarrantyDTO warranty;
}

