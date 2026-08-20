package br.com.transacoes.account;

import br.com.transacoes.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository repository;
    public AccountService(AccountRepository repository) { this.repository = repository; }

    @Transactional
    public Account create(String ownerName, String document) {
        if (repository.existsByDocument(document)) throw new IllegalArgumentException("Documento ja cadastrado");
        return repository.save(new Account(ownerName, document));
    }

    @Transactional(readOnly = true)
    public Account find(UUID id) { return repository.findById(id).orElseThrow(() -> new NotFoundException("Conta nao encontrada")); }
}
