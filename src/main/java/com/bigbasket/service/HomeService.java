package com.bigbasket.service;

import com.bigbasket.dao.ProductRepository;
import com.bigbasket.modal.Product;
import com.bigbasket.util.ProductResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomeService {

    @Autowired
    private ProductRepository productRepository;

    public List<ProductResponseDTO> getHomeProducts() {
        return productRepository.findTop12ByOrderByIdDesc()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    private ProductResponseDTO mapToDTO(Product p) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setPrice(p.getCurrentPrice());
        dto.setMrp(p.getMrpPrice());
        dto.getImageUrls().add("/api/product/image/" + p.getId());
        return dto;
    }
    public List<ProductResponseDTO> getLatestProducts() {
        Pageable pageable = PageRequest.of(0, 12);
        return productRepository.findLatestProducts(pageable)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

}

