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

    public void credit(BigDecimal amount) { balance = balance.add(amount); }
    public void debit(BigDecimal amount) { balance = balance.subtract(amount); }
    public UUID getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public String getDocument() { return document; }
    public BigDecimal getBalance() { return balance; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
