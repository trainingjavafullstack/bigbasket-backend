package com.bigbasket.dao;

import com.bigbasket.modal.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface SubCategoryRepository extends JpaRepository<SubCategory, Integer> {
    Optional<SubCategory> findByName(String subCategoryName);
    List<SubCategory> findByCategoryId(Integer categoryId);
}
