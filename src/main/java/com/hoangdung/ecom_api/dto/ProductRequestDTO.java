package com.hoangdung.ecom_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequestDTO {
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private Long categoryId; // Chú ý: Chỉ cần nhận ID của Category, rất gọn gàng!
}