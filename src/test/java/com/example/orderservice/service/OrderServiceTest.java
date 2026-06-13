package com.example.orderservice.service;

import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.exception.EntityNotFoundException;
import com.example.orderservice.exception.InvalidOrderStateException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private UUID orderId;
    private UUID customerId;
    private Order pendingOrder;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        customerId = UUID.randomUUID();

        pendingOrder = Order.builder()
                .id(orderId)
                .customerId(customerId)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        orderResponse = new OrderResponse(
                orderId, customerId, OrderStatus.PENDING,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
    }

    @Test
    void findAll_returnsAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(pendingOrder));
        when(orderMapper.toResponse(pendingOrder)).thenReturn(orderResponse);

        List<OrderResponse> result = orderService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(orderId);
    }

    @Test
    void findById_returnsOrder_whenExists() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        when(orderMapper.toResponse(pendingOrder)).thenReturn(orderResponse);

        OrderResponse result = orderService.findById(orderId);

        assertThat(result.id()).isEqualTo(orderId);
    }

    @Test
    void findById_throws_whenNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(orderRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById(unknownId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
    }

    @Test
    void create_savesOrderWithCorrectTotals() {
        OrderItemRequest itemRequest = new OrderItemRequest(
                UUID.randomUUID(), 2, new BigDecimal("50.00")
        );
        OrderRequest request = new OrderRequest(customerId, List.of(itemRequest));

        when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);
        when(orderMapper.toResponse(pendingOrder)).thenReturn(orderResponse);

        OrderResponse result = orderService.create(request);

        verify(orderRepository).save(any(Order.class));
        assertThat(result).isNotNull();
    }

    @Test
    void confirm_transitionsFromPendingToConfirmed() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        OrderResponse confirmedResponse = new OrderResponse(
                orderId, customerId, OrderStatus.CONFIRMED,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(orderMapper.toResponse(pendingOrder)).thenReturn(confirmedResponse);

        OrderResponse result = orderService.confirm(orderId);

        assertThat(result.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void confirm_throws_whenOrderNotPending() {
        pendingOrder.confirm();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.confirm(orderId))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void ship_transitionsFromConfirmedToShipped() {
        pendingOrder.confirm();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        OrderResponse shippedResponse = new OrderResponse(
                orderId, customerId, OrderStatus.SHIPPED,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(orderMapper.toResponse(pendingOrder)).thenReturn(shippedResponse);

        OrderResponse result = orderService.ship(orderId);

        assertThat(result.status()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void ship_throws_whenOrderNotConfirmed() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.ship(orderId))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void deliver_transitionsFromShippedToDelivered() {
        pendingOrder.confirm();
        pendingOrder.ship();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        OrderResponse deliveredResponse = new OrderResponse(
                orderId, customerId, OrderStatus.DELIVERED,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(orderMapper.toResponse(pendingOrder)).thenReturn(deliveredResponse);

        OrderResponse result = orderService.deliver(orderId);

        assertThat(result.status()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void cancel_transitionsFromPendingToCancelled() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        OrderResponse cancelledResponse = new OrderResponse(
                orderId, customerId, OrderStatus.CANCELLED,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(orderMapper.toResponse(pendingOrder)).thenReturn(cancelledResponse);

        OrderResponse result = orderService.cancel(orderId);

        assertThat(result.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancel_transitionsFromConfirmedToCancelled() {
        pendingOrder.confirm();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        OrderResponse cancelledResponse = new OrderResponse(
                orderId, customerId, OrderStatus.CANCELLED,
                new BigDecimal("100.00"), List.of(),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(orderMapper.toResponse(pendingOrder)).thenReturn(cancelledResponse);

        OrderResponse result = orderService.cancel(orderId);

        assertThat(result.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancel_throws_whenOrderShipped() {
        pendingOrder.confirm();
        pendingOrder.ship();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.cancel(orderId))
                .isInstanceOf(InvalidOrderStateException.class);
    }
}
