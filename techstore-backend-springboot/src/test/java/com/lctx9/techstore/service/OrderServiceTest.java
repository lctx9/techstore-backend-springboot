package com.lctx9.techstore.service;

import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.order.OrderStatus;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.service.order.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void validateStateTransition_InvalidTransition_ThrowsBadRequestException() {
        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        assertThrows(BadRequestException.class, () -> orderService.updateOrderStatusAdmin(1L, OrderStatus.CANCELLED));
        assertThrows(BadRequestException.class, () -> orderService.updateOrderStatusAdmin(1L, OrderStatus.SHIPPED));
        
        verify(orderRepository, never()).save(any(Order.class));
    }
}
