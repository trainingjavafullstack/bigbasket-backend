package com.bigbasket.modal;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
@Entity
@Setter
@Getter
@Table
public class Warranty implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;
    private String description;
    @OneToOne
    @JoinColumn(name = "product_id")
    private  Product product;//9849298885

}
