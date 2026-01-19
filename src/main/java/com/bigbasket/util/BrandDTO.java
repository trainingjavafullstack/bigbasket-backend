package com.bigbasket.util;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BrandDTO {
    private Integer id;
    @NotBlank(message = "Brand name cannot be empty")
    private String name;
}
