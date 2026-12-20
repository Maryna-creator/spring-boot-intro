package mate.academy.service.cart;

import lombok.RequiredArgsConstructor;
import mate.academy.dto.cart.ShoppingCartDto;
import mate.academy.dto.cartitem.AddToCartRequestDto;
import mate.academy.dto.cartitem.UpdateCartItemRequestDto;
import mate.academy.exception.EntityNotFoundException;
import mate.academy.mapper.CartItemMapper;
import mate.academy.mapper.ShoppingCartMapper;
import mate.academy.model.Book;
import mate.academy.model.CartItem;
import mate.academy.model.ShoppingCart;
import mate.academy.model.User;
import mate.academy.repository.book.BookRepository;
import mate.academy.repository.cart.CartItemRepository;
import mate.academy.repository.cart.ShoppingCartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final CartItemRepository cartItemRepository;
    private final ShoppingCartMapper shoppingCartMapper;
    private final CartItemMapper cartItemMapper;
    private final BookRepository bookRepository;

    @Override
    public void create(User user) {
        ShoppingCart cart = new ShoppingCart();
        cart.setUser(user);
        shoppingCartRepository.save(cart);
    }

    @Override
    public ShoppingCartDto getCart(Long userId) {
        ShoppingCart cart = findShoppingCartByUserId(userId);
        return shoppingCartMapper.toDto(cart);
    }

    @Override
    public ShoppingCartDto addCartItems(Long userId, AddToCartRequestDto dto) {
        ShoppingCart cart = findShoppingCartByUserId(userId);
        Book book = bookRepository.findById(dto.bookId()).orElseThrow(
                () -> new EntityNotFoundException("Can not find book by id: " + dto.bookId())
        );
        cart.getCartItems().stream()
                .filter(item -> item.getBook().getId().equals(book.getId()))
                .findFirst()
                .ifPresentOrElse(
                        existingItem -> existingItem.setQuantity(existingItem.getQuantity()
                                + dto.quantity()),
                        () -> {
                            CartItem newItem = cartItemMapper.toModel(dto);
                            newItem.setBook(book);
                            newItem.setShoppingCart(cart);
                            cart.getCartItems().add(newItem);
                        });
        return shoppingCartMapper.toDto(shoppingCartRepository.save(cart));
    }

    @Override
    public ShoppingCartDto update(Long userId, Long cartItemId, UpdateCartItemRequestDto dto) {
        ShoppingCart cart = findShoppingCartByUserId(userId);
        CartItem cartItem = findCartItemInCart(cartItemId, cart.getId(), userId);
        cartItemMapper.updateCartItemFromDto(dto, cartItem);
        cartItemRepository.save(cartItem);
        return shoppingCartMapper.toDto(cart);
    }

    @Override
    public void deleteCartItem(Long userId, Long cartItemId) {
        ShoppingCart cart = findShoppingCartByUserId(userId);
        CartItem cartItem = findCartItemInCart(cartItemId, cart.getId(), userId);
        cart.getCartItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
    }

    private ShoppingCart findShoppingCartByUserId(Long userId) {
        return shoppingCartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Shopping cart not found by user id: " + userId));
    }

    private CartItem findCartItemInCart(Long cartItemId, Long shoppingCartId, Long userId) {
        return cartItemRepository.findByIdAndShoppingCartId(cartItemId, shoppingCartId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Cart item not found with id: " + cartItemId
                                + " for user id: " + userId));
    }
}
