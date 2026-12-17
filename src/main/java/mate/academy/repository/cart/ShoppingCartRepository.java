package mate.academy.repository.cart;

import java.util.Optional;
import mate.academy.model.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {

    @Query("SELECT DISTINCT sh FROM ShoppingCart sh "
            + "LEFT JOIN FETCH sh.cartItems ci "
            + "LEFT JOIN FETCH ci.book "
            + "WHERE sh.user.id = :userId")
    Optional<ShoppingCart> findByUserId(@Param("userId")Long userId);
}
