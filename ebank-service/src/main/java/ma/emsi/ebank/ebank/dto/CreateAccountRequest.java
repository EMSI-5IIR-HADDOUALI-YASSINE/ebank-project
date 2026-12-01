package ma.emsi.ebank.ebank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import ma.emsi.ebank.ebank.enums.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(@NotNull @PositiveOrZero BigDecimal initialBalance,
                                   @NotNull AccountType type,
                                   @NotNull Long customerId) { }
