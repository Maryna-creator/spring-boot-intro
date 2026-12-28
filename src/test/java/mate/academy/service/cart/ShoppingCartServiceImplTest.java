package mate.academy.service.cart;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import mate.academy.dto.cart.ShoppingCartDto;
import mate.academy.dto.cartitem.AddToCartRequestDto;
import mate.academy.dto.cartitem.CartItemResponseDto;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceImplTest {

    @Mock
    private ShoppingCartRepository shoppingCartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ShoppingCartMapper shoppingCartMapper;

    @Mock
    private CartItemMapper cartItemMapper;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private ShoppingCartServiceImpl shoppingCartServiceImpl;

    @Test
    @DisplayName("Create shopping cart for valid user")
    void create_validUser_returnsShoppingCartDto() {
        User savedUser = new User();
        savedUser.setId(2L);
        savedUser.setEmail("cart.user@example.com");
        savedUser.setPassword("password");
        savedUser.setFirstName("Cart");
        savedUser.setLastName("User");

        ShoppingCart expectedCart = new ShoppingCart();
        expectedCart.setUser(savedUser);

        when(shoppingCartRepository.save(any(ShoppingCart.class)))
                .thenReturn(expectedCart);

        shoppingCartServiceImpl.create(savedUser);

        verify(shoppingCartRepository).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(shoppingCartRepository);
        verifyNoInteractions(cartItemRepository, shoppingCartMapper, cartItemMapper);
    }

    @Test
    @DisplayName("Get shopping cart for existing user")
    void getCart_existingUser_returnsShoppingCartDto() {
        Long userId = 2L;

        ShoppingCart cart = new ShoppingCart();
        cart.setId(userId);

        ShoppingCartDto expected = new ShoppingCartDto()
                .setId(cart.getId())
                .setUserId(userId)
                .setCartItems(Set.of());

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(shoppingCartMapper.toDto(cart)).thenReturn(expected);

        ShoppingCartDto actual = shoppingCartServiceImpl.getCart(userId);

        assertAll("shoppingCartDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getUserId(), actual.getUserId()),
                () -> assertEquals(expected.getCartItems(), actual.getCartItems())
        );
        verify(shoppingCartRepository).findByUserId(userId);
        verify(shoppingCartMapper).toDto(cart);
        verifyNoMoreInteractions(shoppingCartRepository, shoppingCartMapper);
        verifyNoInteractions(cartItemRepository, cartItemMapper);
    }

    @Test
    @DisplayName("Add new book to shopping cart returns updated ShoppingCartDto")
    void addCartItems_newBook_returnsShoppingCartDto() {
        Long userId = 2L;

        ShoppingCart cart = new ShoppingCart();
        cart.setId(userId);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("Clean Code");

        AddToCartRequestDto requestDto = new AddToCartRequestDto(10L, 2);

        CartItem mappedItem = new CartItem();
        mappedItem.setQuantity(requestDto.quantity());

        CartItemResponseDto itemDto = new CartItemResponseDto()
                .setId(5L)
                .setBookId(book.getId())
                .setBookTitle(book.getTitle())
                .setQuantity(requestDto.quantity());

        ShoppingCartDto expected = new ShoppingCartDto();
        expected.setId(cart.getId());
        expected.setUserId(userId);
        expected.setCartItems(Set.of(itemDto));

        when(bookRepository.findById(requestDto.bookId())).thenReturn(Optional.of(book));
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartItemMapper.toModel(requestDto)).thenReturn(mappedItem);
        when(shoppingCartRepository.save(cart)).thenReturn(cart);
        when(shoppingCartMapper.toDto(cart)).thenReturn(expected);

        ShoppingCartDto actual = shoppingCartServiceImpl.addCartItems(userId, requestDto);

        assertAll("shoppingCartDtoAfterAdd",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getUserId(), actual.getUserId()),
                () -> assertEquals(expected.getCartItems(), actual.getCartItems())
        );
        verify(bookRepository).findById(requestDto.bookId());
        verify(shoppingCartRepository).findByUserId(userId);
        verify(cartItemMapper).toModel(requestDto);
        verify(shoppingCartRepository).save(cart);
        verify(shoppingCartMapper).toDto(cart);
        verifyNoMoreInteractions(
                shoppingCartRepository,
                bookRepository,
                cartItemMapper,
                shoppingCartMapper
        );
    }

    @Test
    @DisplayName("Update cart item quantity returns updated ShoppingCartDto")
    void update_existingCartItem_returnsShoppingCartDto() {
        Long userId = 2L;
        Long cartItemId = 5L;

        ShoppingCart cart = new ShoppingCart();
        cart.setId(userId);

        CartItem cartItem = new CartItem();
        cartItem.setId(cartItemId);
        cartItem.setShoppingCart(cart);
        cartItem.setQuantity(1);

        UpdateCartItemRequestDto requestDto = new UpdateCartItemRequestDto(4);

        ShoppingCartDto expected = new ShoppingCartDto();
        expected.setId(cart.getId());
        expected.setUserId(userId);
        expected.setCartItems(Set.of());

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndShoppingCartId(cartItemId, cart.getId()))
                .thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(cartItem)).thenReturn(cartItem);
        when(shoppingCartMapper.toDto(cart)).thenReturn(expected);

        ShoppingCartDto actual = shoppingCartServiceImpl.update(userId, cartItemId, requestDto);

        assertAll("shoppingCartDtoAfterUpdate",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getUserId(), actual.getUserId()),
                () -> assertEquals(expected.getCartItems(), actual.getCartItems())
        );
        verify(shoppingCartRepository).findByUserId(userId);
        verify(cartItemRepository).findByIdAndShoppingCartId(cartItemId, cart.getId());
        verify(cartItemMapper).updateCartItemFromDto(requestDto, cartItem);
        verify(cartItemRepository).save(cartItem);
        verify(shoppingCartMapper).toDto(cart);
        verifyNoMoreInteractions(shoppingCartRepository, cartItemRepository, cartItemMapper, shoppingCartMapper);
    }

    @Test
    @DisplayName("Delete cart item by existing id")
    void deleteCartItem_existingId_deletesCartItem() {
        Long userId = 2L;
        Long cartItemId = 5L;

        ShoppingCart cart = new ShoppingCart();
        cart.setId(userId);

        CartItem cartItem = new CartItem();
        cartItem.setId(cartItemId);
        cartItem.setShoppingCart(cart);
        cart.getCartItems().add(cartItem);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndShoppingCartId(cartItemId, cart.getId()))
                .thenReturn(Optional.of(cartItem));

        shoppingCartServiceImpl.deleteCartItem(userId, cartItemId);

        assertFalse(cart.getCartItems().contains(cartItem));
        verify(shoppingCartRepository).findByUserId(userId);
        verify(cartItemRepository).findByIdAndShoppingCartId(cartItemId, cart.getId());
        verify(cartItemRepository).delete(cartItem);
        verifyNoMoreInteractions(shoppingCartRepository, cartItemRepository);
    }

    @Test
    @DisplayName("Throw EntityNotFoundException when shopping cart is not found on delete")
    void deleteCartItem_nonExistingUserCart_throwsEntityNotFoundException() {
        Long userId = 999L;
        Long cartItemId = 5L;

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> shoppingCartServiceImpl.deleteCartItem(userId, cartItemId)
        );

        verify(shoppingCartRepository).findByUserId(userId);
        verifyNoMoreInteractions(shoppingCartRepository);
        verifyNoInteractions(cartItemRepository, shoppingCartMapper, cartItemMapper);
    }
}