package mate.academy.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mate.academy.dto.order.CreateOrderRequestDto;
import mate.academy.dto.order.OrderResponseDto;
import mate.academy.dto.order.UpdateOrderStatusRequestDto;
import mate.academy.dto.orderitem.OrderItemResponseDto;
import mate.academy.model.User;
import mate.academy.service.order.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Orders management",
        description = "Endpoints for managing orders and order items")
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create a new order",
            description = "Create an order from the current user's shopping cart")
    @PostMapping
    public OrderResponseDto createOrder(
            @Parameter(hidden = true) Authentication authentication,
            @RequestBody @Valid CreateOrderRequestDto requestDto) {
        Long userId = extractUserId(authentication);
        return orderService.create(userId, requestDto);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get order history",
            description = "Retrieves a paginated list of orders for the current user")
    public Page<OrderResponseDto> getOrders(
            @Parameter(hidden = true) Authentication authentication,
            Pageable pageable) {
        Long userId = extractUserId(authentication);
        return orderService.findAllByUserId(userId, pageable);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update order status",
            description = "Updates the status of an existing order")
    public OrderResponseDto updateOrderStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateOrderStatusRequestDto requestDto) {
        return orderService.updateOrderStatus(id, requestDto);
    }

    @GetMapping("/{orderId}/items")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get order items",
            description = "Retrieves all order items for a specific order of the current user")
    public Page<OrderItemResponseDto> getOrderItems(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long orderId, Pageable pageable) {
        Long userId = extractUserId(authentication);
        return orderService.getOrderItems(orderId, userId, pageable);
    }

    @GetMapping("/{orderId}/items/{itemId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get order item by id",
            description = "Retrieves a specific item from an order of the current user")
    public OrderItemResponseDto getOrderItemById(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long orderId,
            @PathVariable Long itemId) {
        Long userId = extractUserId(authentication);
        return orderService.getOrderItemById(orderId, itemId, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Soft delete order",
            description = "Marks an order as deleted by id")
    public void deleteById(@PathVariable Long id) {
        orderService.deleteById(id);
    }

    private Long extractUserId(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return user.getId();
    }
}
