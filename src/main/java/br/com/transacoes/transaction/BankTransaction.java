package br.com.transacoes.transaction;

import br.com.transacoes.account.Account;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class BankTransaction {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account_id")
    private Account destinationAccount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected BankTransaction() { }

    private BankTransaction(Account sourceAccount, Account destinationAccount, TransactionType type, BigDecimal amount) {
        this.id = UUID.randomUUID();
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.type = type;
        this.amount = amount;
        this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public static BankTransaction deposit(Account destination, BigDecimal amount) { return new BankTransaction(null, destination, TransactionType.DEPOSIT, amount); }
    public static BankTransaction transfer(Account source, Account destination, BigDecimal amount) { return new BankTransaction(source, destination, TransactionType.TRANSFER, amount); }
    public UUID getId() { return id; }
    public Account getSourceAccount() { return sourceAccount; }
    public Account getDestinationAccount() { return destinationAccount; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
