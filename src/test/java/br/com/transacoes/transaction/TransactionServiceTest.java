package br.com.transacoes.transaction;

import br.com.transacoes.account.Account;
import br.com.transacoes.account.AccountRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final BankTransactionRepository history = mock(BankTransactionRepository.class);
    private final TransactionService service = new TransactionService(accounts, history);
    private final Account a = new Account("Ada", "11111111111");
    private final Account b = new Account("Grace", "22222222222");

    private void register(Account account) {
        when(accounts.findLockedById(account.getId())).thenReturn(Optional.of(account));
    }

    @Test
    void transferAllowsExactBalanceAndRecordsItOnce() {
        register(a);
        register(b);
        BigDecimal amount = new BigDecimal("10.25");
        a.credit(amount);
        b.credit(BigDecimal.ONE);

        service.transfer(a.getId(), b.getId(), amount);

        assertEquals(0, a.getBalance().signum());
        assertEquals(0, b.getBalance().compareTo(new BigDecimal("11.25")));
        verify(history).save(any(BankTransaction.class));
    }

    @Test
    void locksInUuidOrderEvenWhenSourceSortsLast() {
        register(a);
        register(b);
        Account source = a.getId().compareTo(b.getId()) > 0 ? a : b;
        Account target = source == a ? b : a;
        source.credit(BigDecimal.TEN);
        service.transfer(source.getId(), target.getId(), new BigDecimal("3.25"));
        var order = inOrder(accounts, history);
        order.verify(accounts).findLockedById(target.getId());
        order.verify(accounts).findLockedById(source.getId());
        order.verify(history).save(any(BankTransaction.class));
        assertEquals(0, source.getBalance().compareTo(new BigDecimal("6.75")));
        assertEquals(0, target.getBalance().compareTo(new BigDecimal("3.25")));
    }

    @Test
    void overdraftDoesNotMutateEitherAccount() {
        register(a);
        register(b);
        assertThrows(IllegalArgumentException.class, () -> service.transfer(a.getId(), b.getId(), BigDecimal.ONE));
        assertEquals(0, a.getBalance().signum());
        assertEquals(0, b.getBalance().signum());
        verifyNoInteractions(history);
    }

    @Test
    void rejectsInvalidRequestsBeforeLocking() {
        assertThrows(IllegalArgumentException.class, () -> service.deposit(a.getId(), new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> service.deposit(a.getId(), BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> service.transfer(a.getId(), a.getId(), BigDecimal.ONE));
        verifyNoInteractions(accounts, history);
    }
}
