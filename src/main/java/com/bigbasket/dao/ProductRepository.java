package com.bigbasket.dao;

import com.bigbasket.modal.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findBySubCategoryId(Integer subCategoryId);
    Page<Product> findAll(Pageable pageable);
    @Query("""
    SELECT p FROM Product p
    WHERE 
        (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:subCategory IS NULL OR LOWER(p.subCategory.name) LIKE LOWER(CONCAT('%', :subCategory, '%')))
        AND (:category IS NULL OR LOWER(p.subCategory.category.name) LIKE LOWER(CONCAT('%', :category, '%')))
""")
    Page<Product> searchProducts(
            @Param("name") String name,
            @Param("subCategory") String subCategory,
            @Param("category") String category,
            Pageable pageable
    );
    List<Product> findTop12ByOrderByIdDesc();
    @Query("SELECT p FROM Product p ORDER BY p.id DESC")
    List<Product> findLatestProducts(Pageable pageable);

}
