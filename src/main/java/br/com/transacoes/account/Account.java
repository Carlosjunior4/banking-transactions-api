package br.com.transacoes.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private UUID id;
    @Column(name = "owner_name", nullable = false, length = 120)
    private String ownerName;
    @Column(nullable = false, unique = true, length = 14)
    private String document;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
    @Version
    private long version;

    protected Account() { }

    public Account(String ownerName, String document) {
        this.id = UUID.randomUUID();
        this.ownerName = ownerName;
        this.document = document;
        this.balance = BigDecimal.ZERO.setScale(2);
        this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    private static final BigDecimal MAX_BALANCE = new BigDecimal("99999999999999999.99");

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Informe um valor positivo com até 17 dígitos inteiros e duas casas decimais");
        }
    }

    public void credit(BigDecimal amount) {
        validateAmount(amount);
        BigDecimal next = balance.add(amount);
        if (next.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("O saldo ultrapassaria o limite da conta");
        }
        balance = next;
    }

    public void debit(BigDecimal amount) {
        validateAmount(amount);
        if (balance.compareTo(amount) < 0) throw new IllegalArgumentException("Saldo insuficiente");
        balance = balance.subtract(amount);
    }

    public UUID getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public String getDocument() { return document; }
    public BigDecimal getBalance() { return balance; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
