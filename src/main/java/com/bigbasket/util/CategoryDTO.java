package com.bigbasket.util;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
@Data
public class CategoryDTO {
    private Integer id;

    @NotBlank(message = "Category name cannot be empty")
    @Size(min = 3, message = "Category name must be at least 3 characters")
    private String name;

    @NotEmpty(message = "Subcategories list cannot be empty")
    @Valid // Important to validate nested DTOs
    private List<SubCategoryDTO> subCategories;
}

