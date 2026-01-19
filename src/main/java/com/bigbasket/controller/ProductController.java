package com.bigbasket.controller;

import com.bigbasket.dao.CategoryRepository;
import com.bigbasket.dao.ProductRepository;
import com.bigbasket.dao.SubCategoryRepository;
import com.bigbasket.exception.ResourceNotFoundException;
import com.bigbasket.modal.Category;
import com.bigbasket.modal.Product;
import com.bigbasket.service.ProductService;
import com.bigbasket.modal.SubCategory;
import com.bigbasket.util.CategoryDTO;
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
@RequestMapping("/product")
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

    @PostMapping("/save/category")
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

    @GetMapping("/save/category")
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
    @GetMapping("/subcategory/{id}")
    public ResponseEntity<SubCategory> getSubCategoryById(@PathVariable Integer id) {
        return subCategoryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/subcategory/{id}")
    public ResponseEntity<String> deleteSubCategory(@PathVariable Integer id) {

        return subCategoryRepository.findById(id).map(subCat -> {
            subCategoryRepository.delete(subCat);
            return ResponseEntity.ok("SubCategory deleted successfully!");
        }).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
    @PostMapping("/upload-image/{productId}")
    public ResponseEntity<String> uploadImage(
            @PathVariable Integer productId,
            @RequestParam("file") MultipartFile file
    ) {
        productService.uploadImage(productId, file);
        return ResponseEntity.ok("Image uploaded successfully");
    }
    @GetMapping("/image/{productId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Integer productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, product.getImageType())
                .body(product.getImage());
    }







}
