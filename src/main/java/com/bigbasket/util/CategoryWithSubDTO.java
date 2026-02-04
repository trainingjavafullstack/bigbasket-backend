package com.bigbasket.util;

import lombok.Data;

import java.util.List;
@Data
public class CategoryWithSubDTO {
    private Integer id;
    private String name;
    private List<SubCategoryResponseDTO> subCategories;
}
