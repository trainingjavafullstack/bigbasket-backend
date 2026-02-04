package com.bigbasket.modal;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
@Getter
@Setter
public class Product implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;
    private String name;
    private String productDescription;
    private double currentPrice;
    private double mrpPrice;


    @OneToOne(mappedBy = "product",cascade = CascadeType.ALL)
    private Brand brand;
    @OneToOne(mappedBy = "product",cascade = CascadeType.ALL)
    private Warranty warranty;

    @ManyToOne
    @JoinColumn(name = "sub_category_id")
    @JsonBackReference
    private SubCategory subCategory;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

}
