package com.bigbasket.modal;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
@Entity
@Data
@Table
public class Brand implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;
    private String name;
    @OneToOne
    @JoinColumn(name = "product_id")
    private Product product;

}
