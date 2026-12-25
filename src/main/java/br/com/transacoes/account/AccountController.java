package br.com.transacoes.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
        return AccountResponse.from(service.create(request.ownerName(), request.document()));
    }

    @GetMapping("/{id}")
    public AccountResponse find(@PathVariable UUID id) { return AccountResponse.from(service.find(id)); }

    public record CreateAccountRequest(@NotBlank @jakarta.validation.constraints.Size(max = 120) String ownerName,
                                       @NotBlank @Pattern(regexp = "\\d{11}|\\d{14}") String document) { }
    public record AccountResponse(UUID id, String ownerName, String document, BigDecimal balance, OffsetDateTime createdAt) {
        static AccountResponse from(Account account) { return new AccountResponse(account.getId(), account.getOwnerName(), account.getDocument(), account.getBalance(), account.getCreatedAt()); }
    }
}
