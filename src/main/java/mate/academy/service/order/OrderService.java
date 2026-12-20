package mate.academy.service.order;

import mate.academy.dto.order.CreateOrderRequestDto;
import mate.academy.dto.order.OrderResponseDto;
import mate.academy.dto.order.UpdateOrderStatusRequestDto;
import mate.academy.dto.orderitem.OrderItemResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponseDto create(Long userId, CreateOrderRequestDto requestDto);

    Page<OrderResponseDto> findAllByUserId(Long userId, Pageable pageable);

    OrderResponseDto updateOrderStatus(Long orderId, UpdateOrderStatusRequestDto requestDto);

    Page<OrderItemResponseDto> getOrderItems(Long orderId, Long userId, Pageable pageable);

    OrderItemResponseDto getOrderItemById(Long orderId, Long itemId, Long userId);

    void deleteById(Long id);
}
