package ma.emsi.ebank.ebank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(@NotBlank String sourceAccountId,
                              @NotBlank String destinationAccountId,
                              @NotNull @Positive BigDecimal amount) { }
