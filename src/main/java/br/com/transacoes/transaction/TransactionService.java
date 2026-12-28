package br.com.transacoes.transaction;

import br.com.transacoes.account.Account;
import br.com.transacoes.account.AccountRepository;
import br.com.transacoes.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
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
        Account.validateAmount(amount);
        Account destination = lockedAccount(destinationId);
        destination.credit(amount);
        return transactions.save(BankTransaction.deposit(destination, amount));
    }

    @Transactional
    public BankTransaction transfer(UUID sourceId, UUID destinationId, BigDecimal amount) {
        Account.validateAmount(amount);
        if (sourceId.equals(destinationId)) throw new IllegalArgumentException("Contas de origem e destino devem ser diferentes");
        List<UUID> orderedIds = List.of(sourceId, destinationId).stream().sorted(Comparator.naturalOrder()).toList();
        Account first = lockedAccount(orderedIds.get(0));
        Account second = lockedAccount(orderedIds.get(1));
        Account source = first.getId().equals(sourceId) ? first : second;
        Account destination = first.getId().equals(destinationId) ? first : second;
        if (source.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Saldo insuficiente");
        destination.credit(amount);
        source.debit(amount);
        return transactions.save(BankTransaction.transfer(source, destination, amount));
    }

    @Transactional(readOnly = true)
    public List<BankTransaction> history(UUID accountId) {
        lockedAccountRead(accountId);
        return transactions.findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(accountId, accountId);
    }

    @Transactional(readOnly = true)
    public Slice<BankTransaction> statement(UUID accountId, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Use página a partir de zero e tamanho entre 1 e 100");
        }
        lockedAccountRead(accountId);
        var order = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        return transactions.findBySourceAccountIdOrDestinationAccountId(
                accountId, accountId, PageRequest.of(page, size, order));
    }

    private Account lockedAccount(UUID id) { return accounts.findLockedById(id).orElseThrow(() -> new NotFoundException("Conta nao encontrada")); }
    private void lockedAccountRead(UUID id) { if (!accounts.existsById(id)) throw new NotFoundException("Conta nao encontrada"); }
}
