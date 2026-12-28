package mate.academy.repository.cart;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import mate.academy.config.CustomMySqlContainer;
import mate.academy.model.CartItem;
import mate.academy.model.ShoppingCart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ShoppingCartRepositoryTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Test
    @DisplayName("Find shopping cart by existing user id with cart items and books")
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
    void findByUserId_existingUserId_returnsShoppingCartWithItems() {
        Optional<ShoppingCart> actual = shoppingCartRepository.findByUserId(2L);

        ShoppingCart cart = actual.orElseThrow();
        CartItem item = cart.getCartItems().iterator().next();

        assertAll("shoppingCart",
                () -> assertEquals(2L, cart.getId()),
                () -> assertEquals(1, cart.getCartItems().size()),
                () -> assertEquals(2L, item.getBook().getId()),
                () -> assertEquals(2, item.getQuantity())
        );
    }

    @Test
    @DisplayName("Return empty optional when shopping cart does not exist for user id")
    void findByUserId_nonExistingUserId_returnsEmptyOptional() {
        Optional<ShoppingCart> actual = shoppingCartRepository.findByUserId(999L);

        assertTrue(actual.isEmpty());
    }
}