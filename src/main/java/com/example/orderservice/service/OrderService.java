package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.exception.EntityNotFoundException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final String ORDER_ENTITY = "Order";

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {
        return orderRepository.findById(id)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException(ORDER_ENTITY, id));
    }

    public OrderResponse create(OrderRequest request) {
        Order order = Order.builder()
                .customerId(request.customerId())
                .status(OrderStatus.PENDING)
                .build();

        List<OrderItem> items = request.items().stream()
                .map(itemRequest -> {
                    BigDecimal totalPrice = itemRequest.unitPrice()
                            .multiply(BigDecimal.valueOf(itemRequest.quantity()));
                    return OrderItem.builder()
                            .order(order)
                            .productId(itemRequest.productId())
                            .quantity(itemRequest.quantity())
                            .unitPrice(itemRequest.unitPrice())
                            .totalPrice(totalPrice)
                            .build();
                })
                .toList();

        order.getItems().addAll(items);
        order.setTotalAmount(
                items.stream()
                        .map(OrderItem::getTotalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        Order saved = orderRepository.save(order);
        log.info("Created order {} for customer {}", saved.getId(), saved.getCustomerId());
        return orderMapper.toResponse(saved);
    }

    public OrderResponse confirm(UUID id) {
        Order order = findOrderOrThrow(id);
        order.confirm();
        log.info("Confirmed order {}", id);
        return orderMapper.toResponse(order);
    }

    public OrderResponse ship(UUID id) {
        Order order = findOrderOrThrow(id);
        order.ship();
        log.info("Shipped order {}", id);
        return orderMapper.toResponse(order);
    }

    public OrderResponse deliver(UUID id) {
        Order order = findOrderOrThrow(id);
        order.deliver();
        log.info("Delivered order {}", id);
        return orderMapper.toResponse(order);
    }

    public OrderResponse cancel(UUID id) {
        Order order = findOrderOrThrow(id);
        order.cancel();
        log.info("Cancelled order {}", id);
        return orderMapper.toResponse(order);
    }

    private Order findOrderOrThrow(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ORDER_ENTITY, id));
    }
}
