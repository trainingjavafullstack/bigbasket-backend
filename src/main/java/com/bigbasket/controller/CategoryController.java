package com.bigbasket.controller;

import com.bigbasket.service.CategoryService;
import com.bigbasket.util.CategoryRequestDTO;
import com.bigbasket.util.CategoryResponseDTO;
import com.bigbasket.util.CategoryWithSubDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryWithSubDTO>> getAllCategoriesWithSubCategories() {
        return ResponseEntity.ok(categoryService.getAllCategoriesWithSubCategories());
    }
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(
            @RequestBody CategoryRequestDTO dto) {
        return ResponseEntity.ok(categoryService.createCategory(dto));
    }

    /*@GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> getCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }*/
}

