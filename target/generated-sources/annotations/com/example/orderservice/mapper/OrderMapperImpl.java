package com.example.orderservice.mapper;

import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-13T08:58:47-0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25.0.3 (Oracle Corporation)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        UUID id = null;
        UUID customerId = null;
        OrderStatus status = null;
        BigDecimal totalAmount = null;
        List<OrderItemResponse> items = null;
        LocalDateTime createdAt = null;
        LocalDateTime updatedAt = null;

        id = order.getId();
        customerId = order.getCustomerId();
        status = order.getStatus();
        totalAmount = order.getTotalAmount();
        items = orderItemListToOrderItemResponseList( order.getItems() );
        createdAt = order.getCreatedAt();
        updatedAt = order.getUpdatedAt();

        OrderResponse orderResponse = new OrderResponse( id, customerId, status, totalAmount, items, createdAt, updatedAt );

        return orderResponse;
    }

    @Override
    public OrderItemResponse toItemResponse(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }

        UUID id = null;
        UUID productId = null;
        Integer quantity = null;
        BigDecimal unitPrice = null;
        BigDecimal totalPrice = null;

        id = orderItem.getId();
        productId = orderItem.getProductId();
        quantity = orderItem.getQuantity();
        unitPrice = orderItem.getUnitPrice();
        totalPrice = orderItem.getTotalPrice();

        OrderItemResponse orderItemResponse = new OrderItemResponse( id, productId, quantity, unitPrice, totalPrice );

        return orderItemResponse;
    }

    protected List<OrderItemResponse> orderItemListToOrderItemResponseList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderItemResponse> list1 = new ArrayList<OrderItemResponse>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( toItemResponse( orderItem ) );
        }

        return list1;
    }
}
