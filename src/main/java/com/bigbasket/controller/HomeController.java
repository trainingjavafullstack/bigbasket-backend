package com.bigbasket.controller;

import com.bigbasket.service.HomeService;
import com.bigbasket.util.ProductResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    @Autowired
    private HomeService homeService;

    @GetMapping("/products")
    public List<ProductResponseDTO> getHomeProducts() {
        return homeService.getHomeProducts();
    }
}

