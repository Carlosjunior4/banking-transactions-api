package br.com.transacoes.transaction;

import br.com.transacoes.account.Account;
import br.com.transacoes.account.AccountRepository;
import br.com.transacoes.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {
    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;

    public TransactionService(AccountRepository accounts, BankTransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @Transactional
    public BankTransaction deposit(UUID destinationId, BigDecimal amount) {
        validateAmount(amount);
        Account destination = lockedAccount(destinationId);
        destination.credit(amount);
        return transactions.save(BankTransaction.deposit(destination, amount));
    }

    @Transactional
    public BankTransaction transfer(UUID sourceId, UUID destinationId, BigDecimal amount) {
        validateAmount(amount);
        if (sourceId.equals(destinationId)) throw new IllegalArgumentException("Contas de origem e destino devem ser diferentes");
        List<UUID> orderedIds = List.of(sourceId, destinationId).stream().sorted(Comparator.naturalOrder()).toList();
        Account first = lockedAccount(orderedIds.get(0));
        Account second = lockedAccount(orderedIds.get(1));
        Account source = first.getId().equals(sourceId) ? first : second;
        Account destination = first.getId().equals(destinationId) ? first : second;
        if (source.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Saldo insuficiente");
        source.debit(amount);
        destination.credit(amount);
        return transactions.save(BankTransaction.transfer(source, destination, amount));
    }

    @Transactional(readOnly = true)
    public List<BankTransaction> history(UUID accountId) {
        lockedAccountRead(accountId);
        return transactions.findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(accountId, accountId);
    }

    private Account lockedAccount(UUID id) { return accounts.findLockedById(id).orElseThrow(() -> new NotFoundException("Conta nao encontrada")); }
    private void lockedAccountRead(UUID id) { if (!accounts.existsById(id)) throw new NotFoundException("Conta nao encontrada"); }
    private void validateAmount(BigDecimal amount) { if (amount == null || amount.signum() <= 0 || amount.scale() > 2) throw new IllegalArgumentException("O valor deve ser positivo e ter no maximo duas casas decimais"); }
}
