package com.bigbasket.service;

import com.bigbasket.dao.ProductImageRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional
public class ProductService {
    @Autowired
    private SubCategoryRepository subCategoryRepository;
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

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
            SubCategory subCategory = subCategoryRepository.findByName(subCategoryDTO.getSubCategoryName())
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
        subCategory.setName(dto.getSubCategoryName());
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
    public void uploadImages(Integer productId, MultipartFile[] files) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

        try {
            for (MultipartFile file : files) {
                ProductImage image = new ProductImage();
                image.setImage(file.getBytes());
                image.setImageName(file.getOriginalFilename());
                image.setImageType(file.getContentType());
                image.setProduct(product);

                product.getImages().add(image);
            }

            productRepository.save(product);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image");
        }
    }


    public ProductResponseDTO createProduct(ProductRequestDTO dto) {
        SubCategory subCategory = subCategoryRepository.findById(dto.getSubCategoryId()).orElseThrow(() -> new ResourceNotFoundException("SubCategory Record is not Found"));
        Product product=new Product();
        product.setName(dto.getName());
        product.setProductDescription(dto.getDescription());
        product.setCurrentPrice(dto.getPrice());
        product.setMrpPrice(dto.getMrp());
        product.setSubCategory(subCategory);

        Brand brand=new Brand();
        brand.setName(dto.getBrand());
        brand.setProduct(product);
        product.setBrand(brand);

        Warranty warranty=new Warranty();
        warranty.setDescription(dto.getWarranty());
        warranty.setProduct(product);
        product.setWarranty(warranty);
        productRepository.save(product);
        ProductResponseDTO productResponseDTO=new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setName(product.getName());
        productResponseDTO.setMrp(product.getMrpPrice());
        productResponseDTO.setPrice(product.getCurrentPrice());
        return productResponseDTO;

    }

    public List<ProductResponseDTO> getProductsBySubCategory(Integer subCategoryId) {
        return productRepository.findBySubCategoryId(subCategoryId)
                .stream()
                .map(p -> {
                    ProductResponseDTO dto = new ProductResponseDTO();
                    dto.setId(p.getId());
                    dto.setName(p.getName());
                    dto.setPrice(p.getCurrentPrice());
                    dto.setMrp(p.getMrpPrice());

                    dto.setImageUrls(loadImages(p));
                    return dto;
                }).toList();
    }
    private List<String> loadImages(Product product){
        return productImageRepository.findByProductId(product.getId()).stream().map(image -> {
            String url = new String("/image/" + image.getId());
            return url;

        }).toList();
    }

    public ProductResponseDTO getProductById(Integer id) {
        return productRepository.findById(id).stream().map(product -> {
            ProductResponseDTO dto = new ProductResponseDTO();
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setPrice(product.getCurrentPrice());
            dto.setMrp(product.getMrpPrice());
            dto.setDescription(product.getProductDescription());
            dto.setBrand(product.getBrand() != null ? product.getBrand().getName() : "");
            dto.setWarranty(product.getWarranty() != null ? product.getWarranty().getDescription() : "");
            dto.setImageUrls(loadImages(product));

            return dto;
        }).findAny().get();

    }
}
