package mate.academy.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mate.academy.dto.cart.ShoppingCartDto;
import mate.academy.dto.cartitem.AddToCartRequestDto;
import mate.academy.dto.cartitem.UpdateCartItemRequestDto;
import mate.academy.model.User;
import mate.academy.service.cart.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Shopping Cart management",
        description = "Endpoints for managing Shopping Cart with Cart Items")
@RequiredArgsConstructor
@RestController
@RequestMapping("/cart")
public class ShoppingCartController {
    private final ShoppingCartService cartService;

    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get cart with cart items",
            description = "Get cart with cart items")
    @GetMapping
    public ShoppingCartDto getCart(@Parameter(hidden = true) Authentication authentication) {
        Long userId = extractUserId(authentication);
        return cartService.getCart(userId);
    }

    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Add book to shopping cart",
            description = "Adds a book with the specified quantity to the current user's cart"
    )
    @PostMapping
    public ShoppingCartDto addCartItems(
            @Parameter(hidden = true) Authentication authentication,
            @RequestBody @Valid AddToCartRequestDto requestDto) {
        Long userId = extractUserId(authentication);
        return cartService.addCartItems(userId, requestDto);
    }

    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Update a book by id",
            description = "Update a book by id with provided parameters")
    @PutMapping("/items/{cartItemId}")
    public ShoppingCartDto updateCartItems(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long cartItemId,
            @RequestBody @Valid UpdateCartItemRequestDto requestDto) {
        Long userId = extractUserId(authentication);
        return cartService.update(userId, cartItemId, requestDto);
    }

    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Remove cart item",
            description = "Removes a book item from the current user's shopping cart"
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/items/{cartItemId}")
    public void deleteBookByCartItemId(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long cartItemId) {
        Long userId = extractUserId(authentication);
        cartService.deleteCartItem(userId, cartItemId);
    }

    private Long extractUserId(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return user.getId();
    }
}
