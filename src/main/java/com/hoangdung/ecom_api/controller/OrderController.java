package com.hoangdung.ecom_api.controller;

import com.hoangdung.ecom_api.dto.OrderRequestDTO;
import com.hoangdung.ecom_api.entity.Order;
import com.hoangdung.ecom_api.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService; // Gọi Bếp trưởng ra

    // API tạo đơn hàng mới
    @PostMapping
    public Order placeOrder(@RequestBody OrderRequestDTO requestDTO) {
        // Ném nguyên gói dữ liệu (DTO) cho Bếp trưởng xử lý và trả về Hóa đơn
        return orderService.createOrder(requestDTO);
    }
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }
}