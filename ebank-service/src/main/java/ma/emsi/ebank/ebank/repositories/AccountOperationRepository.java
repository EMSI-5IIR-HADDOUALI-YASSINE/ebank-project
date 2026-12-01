package ma.emsi.ebank.ebank.repositories;

import ma.emsi.ebank.ebank.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {
    List<AccountOperation> findByAccountIdOrderByDateDesc(String accountId);
}
