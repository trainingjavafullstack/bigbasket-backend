package com.bigbasket.controller;

import com.bigbasket.dao.CategoryRepository;
import com.bigbasket.dao.ProductImageRepository;
import com.bigbasket.dao.ProductRepository;
import com.bigbasket.dao.SubCategoryRepository;
import com.bigbasket.exception.ResourceNotFoundException;
import com.bigbasket.modal.Category;
import com.bigbasket.modal.Product;
import com.bigbasket.modal.ProductImage;
import com.bigbasket.service.ProductService;
import com.bigbasket.modal.SubCategory;
import com.bigbasket.util.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductService productService;
    @Autowired
    private SubCategoryRepository subCategoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ProductImageRepository productImageRepository;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @RequestBody ProductRequestDTO dto) {
        return ResponseEntity.ok(productService.createProduct(dto));
    }

    @GetMapping("/subcategory/{id}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsBySubCategory(
            @PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductsBySubCategory(id));
    }

    @PostMapping("/upload-images/{productId}")
    public ResponseEntity<String> uploadMultipleImages(
            @PathVariable Integer productId,
            @RequestParam("files") MultipartFile[] files
    ) {
        productService.uploadImages(productId, files);
        return ResponseEntity.ok("Image uploaded successfully");
    }

    @GetMapping("/image/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Integer imageId) {

        ProductImage productImage = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, productImage.getImageType())
                .body(productImage.getImage());
    }
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getProducts(){
        List<ProductResponseDTO> responseDTOList = productRepository.findAll().stream().map(product -> {
            ProductResponseDTO responseDTO = new ProductResponseDTO();
            responseDTO.setId(product.getId());
            responseDTO.setName(product.getName());
            return responseDTO;
        }).toList();
        return ResponseEntity.ok(responseDTOList);
    }
    @GetMapping("/product/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Integer id) {
        ProductResponseDTO productResponseDTO= productService.getProductById(id);
        return ResponseEntity.ok(productResponseDTO);
    }

    @PostMapping("/category")
    public ResponseEntity<Category> saveCategory(@Valid @RequestBody CategoryDTO dto) {

        Category savedCategory = categoryRepository.findByName(dto.getName())
                .map(existingCategory -> {
                    productService.updateCategory(existingCategory, dto);
                    return categoryRepository.save(existingCategory);
                })
                .orElseGet(() -> {
                    Category newCategory = productService.saveCategory(dto);
                    return categoryRepository.save(newCategory);
                });

        return ResponseEntity.ok(savedCategory);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> loadAllCategories(){
        return ResponseEntity.ok(categoryRepository.findAll());
    }
    @GetMapping("/category/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Integer id) {
        return categoryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/category/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Integer id) {
        return categoryRepository.findById(id).map(category -> {
            categoryRepository.delete(category);
            return ResponseEntity.ok("Category deleted successfully!");
        }).orElse(ResponseEntity.notFound().build());
    }
    /*@GetMapping("/subcategory/{id}")
    public ResponseEntity<SubCategory> getSubCategoryById(@PathVariable Integer id) {
        return subCategoryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }*/
    @DeleteMapping("/subcategory/{id}")
    public ResponseEntity<String> deleteSubCategory(@PathVariable Integer id) {

        return subCategoryRepository.findById(id).map(subCat -> {
            subCategoryRepository.delete(subCat);
            return ResponseEntity.ok("SubCategory deleted successfully!");
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Integer id) {
        return productRepository.findById(id).map(prod -> {
            productRepository.delete(prod);
            return ResponseEntity.ok("Product deleted successfully!");
        }).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/products")
    public Page<Product> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        return productService.getProducts(page, size, sortBy, sortDir);
    }
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> result = productService.searchProducts(name, subCategory, category, pageable);

        return ResponseEntity.ok(result);
    }








}
