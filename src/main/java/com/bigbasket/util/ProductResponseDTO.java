package com.bigbasket.util;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProductResponseDTO {
    private Integer id;
    private String name;
    private Double price;
    private Double mrp;
    private List<String> imageUrls=new ArrayList<>();
    private String description;
    private String brand;
    private String warranty;
}

