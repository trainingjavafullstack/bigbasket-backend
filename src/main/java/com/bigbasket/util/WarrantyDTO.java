package com.bigbasket.util;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WarrantyDTO {
    private Integer id;
    @NotBlank(message = "Warranty description is required")
    private String description;
}
