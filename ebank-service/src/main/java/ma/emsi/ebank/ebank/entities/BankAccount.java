package ma.emsi.ebank.ebank.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.ebank.ebank.enums.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {
    @Id
    private String id;
    @Column(precision = 19, scale = 2)
    private BigDecimal balance;
    private Instant createdAt;
    @Enumerated(EnumType.STRING)
    private AccountType type;
    private Long customerId;
}
