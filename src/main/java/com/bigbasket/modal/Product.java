package com.bigbasket.modal;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;

@Entity
@Table
@Data
public class Product implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;
    private String name;
    private String productDescription;
    private double currentPrice;
    private double mrpPrice;
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] image;

    private String imageName;

    private String imageType;
    @OneToOne(mappedBy = "product",cascade = CascadeType.ALL)
    private Brand brand;
    @OneToOne(mappedBy = "product",cascade = CascadeType.ALL)
    private Warranty warranty;
    @ManyToOne
    @JoinColumn(name = "sub_category_id")
    @JsonBackReference
    private SubCategory subCategory;

}
