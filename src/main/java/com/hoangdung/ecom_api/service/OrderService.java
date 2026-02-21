package com.hoangdung.ecom_api.service;

import com.hoangdung.ecom_api.dto.OrderItemRequestDTO;
import com.hoangdung.ecom_api.dto.OrderRequestDTO;
import com.hoangdung.ecom_api.entity.Order;
import com.hoangdung.ecom_api.entity.OrderItem;
import com.hoangdung.ecom_api.entity.Product;
import com.hoangdung.ecom_api.repository.OrderRepository;
import com.hoangdung.ecom_api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service // Đánh dấu đây là class xử lý logic nghiệp vụ
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // @Transactional đảm bảo: Thành công thì lưu tất cả, lỗi ở bất kỳ đâu thì Hoàn tác (Rollback) toàn bộ
    @Transactional
    public Order createOrder(OrderRequestDTO request) {
        // 1. Khởi tạo một Đơn hàng mới
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setCustomerAddress(request.getCustomerAddress());
        order.setStatus("PENDING"); // Trạng thái mặc định là đang chờ xử lý
        order.setCreatedAt(LocalDateTime.now());

        double totalPrice = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        // 2. Duyệt qua từng món hàng mà khách hàng muốn mua trong giỏ
        for (OrderItemRequestDTO itemRequest : request.getItems()) {

            // Tìm sản phẩm trong kho bằng ID
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm có ID: " + itemRequest.getProductId()));

            // Kiểm tra xem kho còn đủ hàng để bán không
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' không đủ số lượng trong kho!");
            }

            // 3. Trừ đi số lượng tồn kho và lưu lại cập nhật
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product);

            // 4. Tạo chi tiết đơn hàng (OrderItem)
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order); // Gắn chi tiết này vào hóa đơn tổng
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice()); // LƯU MỨC GIÁ HIỆN TẠI (BẤT DI BẤT DỊCH)

            // Cộng dồn vào tổng tiền của cả đơn hàng
            totalPrice += (product.getPrice() * itemRequest.getQuantity());

            // Thêm món hàng này vào danh sách
            orderItems.add(orderItem);
        }

        // 5. Cập nhật tổng tiền và danh sách món hàng cho hóa đơn tổng
        order.setTotalPrice(totalPrice);
        order.setOrderItems(orderItems);

        // 6. Lưu xuống DB. (Nhờ cấu hình CascadeType.ALL ở Entity Order, nó sẽ tự động lưu luôn các OrderItem)
        return orderRepository.save(order);
    }
    // Thêm hàm này vào dưới hàm createOrder
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}