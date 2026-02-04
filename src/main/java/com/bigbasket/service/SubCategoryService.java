package com.bigbasket.service;

import com.bigbasket.dao.CategoryRepository;
import com.bigbasket.dao.SubCategoryRepository;
import com.bigbasket.exception.ResourceNotFoundException;
import com.bigbasket.modal.Category;
import com.bigbasket.modal.SubCategory;
import com.bigbasket.util.SubCategoryRequestDTO;
import com.bigbasket.util.SubCategoryResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubCategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubCategoryRepository subCategoryRepository;

    public SubCategoryResponseDTO createSubCategory(SubCategoryRequestDTO dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        SubCategory sub = new SubCategory();
        sub.setName(dto.getName());
        sub.setCategory(category);

        SubCategory saved = subCategoryRepository.save(sub);

        SubCategoryResponseDTO response = new SubCategoryResponseDTO();
        response.setId(saved.getId());
        response.setName(saved.getName());

        return response;
    }

    public List<SubCategoryResponseDTO> getByCategory(Integer categoryId) {
        return subCategoryRepository.findByCategoryId(categoryId)
                .stream()
                .map(sub -> {
                    SubCategoryResponseDTO dto = new SubCategoryResponseDTO();
                    dto.setId(sub.getId());
                    dto.setName(sub.getName());
                    return dto;
                }).toList();
    }
}

