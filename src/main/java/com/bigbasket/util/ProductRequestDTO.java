package com.bigbasket.util;

import lombok.Data;

@Data
public class ProductRequestDTO {
    private String name;
    private String description;
    private double price;
    private double mrp;
    private String brand;
    private String warranty;
    private Integer subCategoryId;
}
