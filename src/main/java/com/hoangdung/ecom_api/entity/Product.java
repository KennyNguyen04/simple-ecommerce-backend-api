package com.hoangdung.ecom_api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Double price;

    private Integer stock;

    // QUAN TRỌNG: Thiết lập mối quan hệ với bảng Category
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}