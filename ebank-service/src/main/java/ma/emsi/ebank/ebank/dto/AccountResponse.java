package ma.emsi.ebank.ebank.dto;

import ma.emsi.ebank.ebank.enums.AccountType;
import ma.emsi.ebank.ebank.model.Customer;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(String id, BigDecimal balance, Instant createdAt,
                              AccountType type, Customer customer) { }
