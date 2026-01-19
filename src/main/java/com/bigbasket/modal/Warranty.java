package com.bigbasket.modal;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
@Entity
@Data
@Table
public class Warranty implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;
    private String description;
    @OneToOne
    @JoinColumn(name = "product_id")
    private  Product product;

}
