package com.hoangdung.ecom_api.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class OrderRequestDTO {
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private List<OrderItemRequestDTO> items;
}