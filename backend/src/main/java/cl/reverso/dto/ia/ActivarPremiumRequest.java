package cl.reverso.dto.ia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActivarPremiumRequest(@NotBlank @Size(max = 60) String codigo) {
}
