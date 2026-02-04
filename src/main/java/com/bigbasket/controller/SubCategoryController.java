package com.bigbasket.controller;

import com.bigbasket.service.SubCategoryService;
import com.bigbasket.util.SubCategoryRequestDTO;
import com.bigbasket.util.SubCategoryResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subcategories")
@CrossOrigin(origins = "http://localhost:5173")
public class SubCategoryController {

    @Autowired
    private SubCategoryService subCategoryService;

    @PostMapping
    public ResponseEntity<SubCategoryResponseDTO> createSubCategory(
            @RequestBody SubCategoryRequestDTO dto) {
        return ResponseEntity.ok(subCategoryService.createSubCategory(dto));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<SubCategoryResponseDTO>> getSubCategories(
            @PathVariable Integer categoryId) {
        return ResponseEntity.ok(subCategoryService.getByCategory(categoryId));
    }
}

