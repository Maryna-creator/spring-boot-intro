package mate.academy.controller;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import mate.academy.config.CustomMySqlContainer;
import mate.academy.dto.cart.ShoppingCartDto;
import mate.academy.dto.cartitem.AddToCartRequestDto;
import mate.academy.dto.cartitem.CartItemResponseDto;
import mate.academy.dto.cartitem.UpdateCartItemRequestDto;
import mate.academy.security.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ShoppingCartControllerTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("Get shopping cart with cart items for authenticated user")
    @Sql(
            scripts = {
                    "classpath:database/books/add-default-books.sql",
                    "classpath:database/books/carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/carts/remove-shopping-cart.sql",
                    "classpath:database/books/remove-all-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getCart_authenticatedUser_returnsShoppingCartDto() throws Exception {
        String token = jwtUtil.generateToken("cart.user@example.com");

        MvcResult result = mockMvc.perform(get("/cart")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        ShoppingCartDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ShoppingCartDto.class
        );

        assertAll("shoppingCartDto",
                () -> assertEquals(2L, actual.getId()),
                () -> assertEquals(2L, actual.getUserId()),
                () -> assertEquals(1, actual.getCartItems().size())
        );
    }

    @Test
    @DisplayName("Add new book to shopping cart for authenticated user")
    @Sql(
            scripts = {
                    "classpath:database/books/add-default-books.sql",
                    "classpath:database/books/carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/carts/remove-shopping-cart.sql",
                    "classpath:database/books/remove-all-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void addCartItems_newBook_returnsUpdatedShoppingCartDto() throws Exception {
        AddToCartRequestDto requestDto = new AddToCartRequestDto(3L, 10);
        String token = jwtUtil.generateToken("cart.user@example.com");

        MvcResult result = mockMvc.perform(post("/cart")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andReturn();

        ShoppingCartDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ShoppingCartDto.class
        );

        CartItemResponseDto addedItem = actual.getCartItems().stream()
                .filter(item -> item.getBookId().equals(3L))
                .findFirst()
                .orElseThrow();

        assertAll("shoppingCartDtoAfterAdd",
                () -> assertEquals(2L, actual.getId()),
                () -> assertEquals(2L, actual.getUserId()),
                () -> assertEquals(2, actual.getCartItems().size()),
                () -> assertEquals(3L, addedItem.getBookId()),
                () -> assertEquals(10, addedItem.getQuantity())
        );
    }

    @Test
    @DisplayName("Update cart item quantity for authenticated user")
    @Sql(
            scripts = {
                    "classpath:database/books/add-default-books.sql",
                    "classpath:database/books/carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/carts/remove-shopping-cart.sql",
                    "classpath:database/books/remove-all-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateCartItems_existingCartItem_returnsUpdatedShoppingCartDto() throws Exception {
        UpdateCartItemRequestDto requestDto = new UpdateCartItemRequestDto(4);
        String token = jwtUtil.generateToken("cart.user@example.com");

        MvcResult result = mockMvc.perform(put("/cart/items/{cartItemId}", 1L)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andReturn();

        ShoppingCartDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ShoppingCartDto.class
        );

        CartItemResponseDto updatedItem = actual.getCartItems().stream()
                .filter(item -> item.getId().equals(1L))
                .findFirst()
                .orElseThrow();

        assertAll("shoppingCartDtoAfterUpdate",
                () -> assertEquals(2L, actual.getId()),
                () -> assertEquals(2L, actual.getUserId()),
                () -> assertEquals(1, actual.getCartItems().size()),
                () -> assertEquals(2L, updatedItem.getBookId()),
                () -> assertEquals(4, updatedItem.getQuantity())
        );
    }

    @Test
    @DisplayName("Delete cart item by id for authenticated user")
    @Sql(
            scripts = {
                    "classpath:database/books/add-default-books.sql",
                    "classpath:database/books/carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/carts/remove-shopping-cart.sql",
                    "classpath:database/books/remove-all-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void deleteBookByCartItemId_existingCartItem_returnsNoContent()
            throws Exception {
        String token = jwtUtil.generateToken("cart.user@example.com");

        mockMvc.perform(delete("/cart/items/{cartItemId}", 1L)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());
    }
}