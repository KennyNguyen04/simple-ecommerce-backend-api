package com.hoangdung.ecom_api.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tạm thời chúng ta lưu tên khách hàng (sau này học Security sẽ thay bằng User ID)
    private String customerName;

    private String customerPhone;
    private String customerAddress;

    private Double totalPrice;

    private String status; // Trạng thái: PENDING (Đang chờ), SHIPPED (Đã giao), CANCELLED (Đã hủy)

    private LocalDateTime createdAt; // Ngày giờ đặt hàng

    // Mối quan hệ 1-Nhiều: 1 Đơn hàng có nhiều Chi tiết đơn hàng
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems;
}