package com.liverpool.orders.order.application;

import com.liverpool.orders.notification.domain.NotificationPort;
import com.liverpool.orders.order.application.dto.CreateOrderRequest;
import com.liverpool.orders.order.application.dto.OrderSearchResult;
import com.liverpool.orders.order.application.dto.OrderSummaryResponse;
import com.liverpool.orders.order.domain.model.Order;
import com.liverpool.orders.order.domain.model.OrderItem;
import com.liverpool.orders.order.domain.model.OrderStatus;
import com.liverpool.orders.order.domain.port.OrderRepository;
import com.liverpool.orders.shared.dto.PagedResponse;
import com.liverpool.orders.shared.exception.OrderNotFoundException;
import com.liverpool.orders.shared.exception.UserNotFoundException;
import com.liverpool.orders.user.domain.model.User;
import com.liverpool.orders.user.domain.port.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final NotificationPort notificationPort;

    public OrderSummaryResponse create(CreateOrderRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.userId()));

        List<OrderItem> items = request.items().stream()
                .map(i -> new OrderItem(i.productCode(), i.productName(), i.quantity(), i.price()))
                .toList();

        BigDecimal total = items.stream()
                .map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order(null, user.id(), user.fullName(), user.email(),
                items, total, LocalDateTime.now(), OrderStatus.PENDING);

        Order saved = orderRepository.save(order);
        notificationPort.notifyOrderCreated(saved.id(), user.email(), total);

        return OrderSummaryResponse.from(saved);
    }

    public OrderSummaryResponse findById(String id) {
        return orderRepository.findById(id)
                .map(OrderSummaryResponse::from)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
    }

    public PagedResponse<OrderSearchResult> searchByProductName(String query, Pageable pageable) {
        return PagedResponse.of(
                orderRepository.searchByProductName(query, pageable).map(OrderSearchResult::from)
        );
    }
}
