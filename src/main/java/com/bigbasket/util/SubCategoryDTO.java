package com.bigbasket.util;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
@Data
public class SubCategoryDTO {
    private Integer id;
    @NotBlank(message = "SubCategory name is required")
    private String subCategoryName;
    @NotEmpty(message = "Products list cannot be empty")
    @Valid
    private List<ProductDTO> products;

}
