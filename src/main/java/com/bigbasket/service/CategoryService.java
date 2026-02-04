package com.bigbasket.service;

import com.bigbasket.dao.CategoryRepository;
import com.bigbasket.modal.Category;
import com.bigbasket.util.CategoryRequestDTO;
import com.bigbasket.util.CategoryResponseDTO;
import com.bigbasket.util.CategoryWithSubDTO;
import com.bigbasket.util.SubCategoryResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<CategoryWithSubDTO> getAllCategoriesWithSubCategories() {
        return categoryRepository.findAll().stream().map(cat -> {
            CategoryWithSubDTO dto = new CategoryWithSubDTO();
            dto.setId(cat.getId());
            dto.setName(cat.getName());

            List<SubCategoryResponseDTO> subs = cat.getSubCategories().stream().map(sub -> {
                SubCategoryResponseDTO s = new SubCategoryResponseDTO();
                s.setId(sub.getId());
                s.setName(sub.getName());
                return s;
            }).toList();

            dto.setSubCategories(subs);
            return dto;
        }).toList();
    }
    public CategoryResponseDTO createCategory(CategoryRequestDTO dto) {

        if (categoryRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("Category already exists");
        }

        Category category = new Category();
        category.setName(dto.getName());

        Category saved = categoryRepository.save(category);

        CategoryResponseDTO response = new CategoryResponseDTO();
        response.setId(saved.getId());
        response.setName(saved.getName());

        return response;
    }

    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(cat -> {
            CategoryResponseDTO dto = new CategoryResponseDTO();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            return dto;
        }).toList();
    }
}

