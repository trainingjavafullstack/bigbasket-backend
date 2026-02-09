package com.bigbasket.util;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDTO {

    private List<CartItemDTO> items;
    private Double totalAmount;
}

