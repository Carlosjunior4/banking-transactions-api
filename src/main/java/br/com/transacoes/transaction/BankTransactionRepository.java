package br.com.transacoes.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import java.util.List;
import java.util.UUID;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, UUID> {
    Slice<BankTransaction> findBySourceAccountIdOrDestinationAccountId(
            UUID sourceId, UUID destinationId, Pageable pageable);

    List<BankTransaction> findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(UUID sourceId, UUID destinationId);
}
