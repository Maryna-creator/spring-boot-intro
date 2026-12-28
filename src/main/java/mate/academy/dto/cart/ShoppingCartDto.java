package mate.academy.dto.cart;

import java.util.Set;
import lombok.Data;
import lombok.experimental.Accessors;
import mate.academy.dto.cartitem.CartItemResponseDto;

@Data
@Accessors(chain = true)
public class ShoppingCartDto {
    private Long id;
    private Long userId;
    private Set<CartItemResponseDto> cartItems;
}
