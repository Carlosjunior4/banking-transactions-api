package br.com.transacoes;

import br.com.transacoes.account.AccountService;
import br.com.transacoes.transaction.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TransacoesApplicationTests {
    @Test
    void committedTransferIsVisibleToReadOnlyQueries(@Autowired AccountService accounts,
                                                        @Autowired TransactionService transfers) {
        String suffix = String.format("%010d", java.util.concurrent.ThreadLocalRandom.current().nextLong(10000000000L));
        var from = accounts.create("Source", "1" + suffix);
        var to = accounts.create("Destination", "2" + suffix);
        transfers.deposit(from.getId(), BigDecimal.TEN);
        transfers.transfer(from.getId(), to.getId(), BigDecimal.ONE);
        assertThrows(IllegalArgumentException.class,
            () -> transfers.transfer(from.getId(), to.getId(), BigDecimal.TEN));
        assertEquals(0, accounts.find(from.getId()).getBalance().compareTo(BigDecimal.valueOf(9)));
        assertEquals(0, accounts.find(to.getId()).getBalance().compareTo(BigDecimal.ONE));
        assertEquals(2, transfers.history(from.getId()).size());
        assertEquals(1, transfers.history(to.getId()).size());
    }
}
