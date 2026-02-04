package com.bigbasket.modal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class ProductImage {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] image;

    private String imageName;
    private String imageType;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}

