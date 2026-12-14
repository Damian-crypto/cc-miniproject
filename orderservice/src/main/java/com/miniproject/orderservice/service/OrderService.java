package com.miniproject.orderservice.service;

import com.miniproject.orderservice.dto.CreateOrderItemRequest;
import com.miniproject.orderservice.dto.CreateOrderRequest;
import com.miniproject.orderservice.dto.OrderResponse;
import com.miniproject.orderservice.dto.UpdateOrderStatusRequest;
import com.miniproject.orderservice.exception.InvalidOrderStateException;
import com.miniproject.orderservice.exception.ResourceNotFoundException;
import com.miniproject.orderservice.model.CustomerOrder;
import com.miniproject.orderservice.model.OrderItem;
import com.miniproject.orderservice.model.OrderStatus;
import com.miniproject.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<OrderStatus> TERMINAL_STATUSES = EnumSet.of(
            OrderStatus.DELIVERED,
            OrderStatus.CANCELLED
    );

    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        CustomerOrder order = CustomerOrder.builder()
                .userId(request.userId())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderItemRequest itemRequest : request.items()) {
            OrderItem item = OrderItem.builder()
                    .sku(itemRequest.sku())
                    .productName(itemRequest.productName())
                    .quantity(itemRequest.quantity())
                    .unitPrice(itemRequest.unitPrice())
                    .build();
            order.addItem(item);
            total = total.add(itemRequest.unitPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }
        order.setTotalAmount(total);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        return OrderResponse.from(findOrderById(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        CustomerOrder order = findOrderById(id);
        if (TERMINAL_STATUSES.contains(order.getStatus())) {
            throw new InvalidOrderStateException(
                    "Cannot update status of order in terminal state: " + order.getStatus()
            );
        }
        order.setStatus(request.status());
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        CustomerOrder order = findOrderById(id);
        if (TERMINAL_STATUSES.contains(order.getStatus())) {
            throw new InvalidOrderStateException(
                    "Cannot cancel order in terminal state: " + order.getStatus()
            );
        }
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public void deleteOrder(Long id) {
        CustomerOrder order = findOrderById(id);
        orderRepository.delete(order);
    }

    private CustomerOrder findOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }
}
