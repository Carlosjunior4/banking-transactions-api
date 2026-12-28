package br.com.transacoes.transaction;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionService service;
    public TransactionController(TransactionService service) { this.service = service; }

    @PostMapping("/accounts/{accountId}/deposits")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse deposit(@PathVariable UUID accountId, @Valid @RequestBody AmountRequest request) {
        return TransactionResponse.from(service.deposit(accountId, request.amount()));
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request) {
        return TransactionResponse.from(service.transfer(request.sourceAccountId(), request.destinationAccountId(), request.amount()));
    }

    @GetMapping("/accounts/{accountId}/transactions")
    public List<TransactionResponse> history(@PathVariable UUID accountId) {
        return service.history(accountId).stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/accounts/{accountId}/statement")
    public Statement statement(@PathVariable UUID accountId,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        var entries = service.statement(accountId, page, size).map(TransactionResponse::from);
        return new Statement(entries.getContent(), page, size, entries.hasNext());
    }

    public record Statement(List<TransactionResponse> entries, int page, int size, boolean hasNext) { }

    public record AmountRequest(@NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount) { }
    public record TransferRequest(@NotNull UUID sourceAccountId, @NotNull UUID destinationAccountId,
                                  @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount) { }
    public record TransactionResponse(UUID id, UUID sourceAccountId, UUID destinationAccountId, TransactionType type, BigDecimal amount, OffsetDateTime createdAt) {
        static TransactionResponse from(BankTransaction transaction) {
            return new TransactionResponse(transaction.getId(), transaction.getSourceAccount() == null ? null : transaction.getSourceAccount().getId(), transaction.getDestinationAccount().getId(), transaction.getType(), transaction.getAmount(), transaction.getCreatedAt());
        }
    }
}
