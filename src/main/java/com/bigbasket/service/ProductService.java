package com.bigbasket.service;

import com.bigbasket.dao.ProductRepository;
import com.bigbasket.dao.SubCategoryRepository;
import com.bigbasket.exception.ResourceNotFoundException;
import com.bigbasket.modal.*;
import com.bigbasket.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class ProductService {
    @Autowired
    private SubCategoryRepository subCategoryRepository;
    @Autowired
    private ProductRepository productRepository;

    public Category saveCategory(CategoryDTO dto) {

        Category category = new Category();
        category.setName(dto.getName());
        for(SubCategoryDTO subCategoryDTO: dto.getSubCategories()){
            SubCategory newSubCategory = createNewSubCategory(subCategoryDTO);
            processProducts(newSubCategory,subCategoryDTO.getProducts());
            newSubCategory.setCategory(category);
        }
        return category;
    }

    public void updateCategory(Category existingCategory, CategoryDTO dto) {
        for (SubCategoryDTO subCategoryDTO : dto.getSubCategories()) {
            SubCategory subCategory = subCategoryRepository.findBySubCategoryName(subCategoryDTO.getSubCategoryName())
                    .orElseGet(() -> createNewSubCategory(subCategoryDTO));
            processProducts(subCategory, subCategoryDTO.getProducts());
            existingCategory.getSubCategories().add(subCategory);
            subCategory.setCategory(existingCategory);
        }


    }

    private void processProducts(SubCategory subCategory, List<ProductDTO> productsDTO) {

        for (ProductDTO dto : productsDTO) {

            Product product = dto.getId() != null
                    ? productRepository.findById(dto.getId()).orElse(new Product())
                    : new Product();

            product.setName(dto.getName());
            product.setProductDescription(dto.getProductDescription());
            product.setMrpPrice(dto.getMrpPrice());
            product.setCurrentPrice(dto.getCurrentPrice());
            product.setSubCategory(subCategory);

            mapBrand(product, dto.getBrand());
            mapWarranty(product, dto.getWarranty());

            subCategory.getProducts().add(product);
        }
    }

    private SubCategory createNewSubCategory(SubCategoryDTO dto) {
        SubCategory subCategory = new SubCategory();
        subCategory.setSubCategoryName(dto.getSubCategoryName());
        return subCategory;
    }

    private void mapBrand(Product product, BrandDTO brandDTO) {
        Brand brand = product.getBrand() == null ? new Brand() : product.getBrand();
        brand.setName(brandDTO.getName());
        brand.setProduct(product);
        product.setBrand(brand);
    }

    private void mapWarranty(Product product, WarrantyDTO warrantyDTO) {
        Warranty warranty = product.getWarranty() == null ? new Warranty() : product.getWarranty();
        warranty.setDescription(warrantyDTO.getDescription());
        warranty.setProduct(product);
        product.setWarranty(warranty);
    }
    public Page<Product> getProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.findAll(pageable);
    }
    public Page<Product> searchProducts(String name, String subCategory, String category, Pageable pageable) {
        return productRepository.searchProducts(
                name == null || name.isBlank() ? null : name,
                subCategory == null || subCategory.isBlank() ? null : subCategory,
                category == null || category.isBlank() ? null : category,
                pageable
        );
    }
    public void uploadImage(Integer productId, MultipartFile file) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

        try {
            product.setImage(file.getBytes());
            product.setImageName(file.getOriginalFilename());
            product.setImageType(file.getContentType());

            productRepository.save(product);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image");
        }
    }


}
