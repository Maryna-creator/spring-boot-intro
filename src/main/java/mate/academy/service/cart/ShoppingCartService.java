package mate.academy.service.cart;

import mate.academy.dto.cart.ShoppingCartDto;
import mate.academy.dto.item.AddToCartRequestDto;
import mate.academy.dto.item.UpdateCartItemRequestDto;
import mate.academy.model.User;

public interface ShoppingCartService {

    void create(User user);

    ShoppingCartDto getCart(Long userId);

    ShoppingCartDto addCartItems(Long userId, AddToCartRequestDto dto);

    ShoppingCartDto update(Long userId, Long cartItemId, UpdateCartItemRequestDto dto);

    void deleteCartItem(Long userId, Long cartItemId);
}
