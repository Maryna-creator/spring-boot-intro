package mate.academy.dto.order;

import jakarta.validation.constraints.NotNull;
import mate.academy.model.Status;

public record UpdateOrderStatusRequestDto(@NotNull Status status) {
}
