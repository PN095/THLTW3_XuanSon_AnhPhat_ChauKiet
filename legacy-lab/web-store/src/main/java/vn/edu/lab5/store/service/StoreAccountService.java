package vn.edu.lab5.store.service;

import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.HttpClientErrorException;
import vn.edu.lab5.store.client.UserServiceClient;
import vn.edu.lab5.store.domain.StoreAccount;
import vn.edu.lab5.store.repository.StoreAccountRepository;

@Service
public class StoreAccountService {
    private final StoreAccountRepository accounts;
    private final UserServiceClient users;
    private final PasswordEncoder passwords;

    public StoreAccountService(StoreAccountRepository accounts, UserServiceClient users,
                               PasswordEncoder passwords) {
        this.accounts = accounts;
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public StoreAccount register(String name, String email, String phone, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (accounts.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email đã có tài khoản cửa hàng.");
        }

        UserServiceClient.Customer customer;
        try {
            customer = users.create(new UserServiceClient.CustomerInput(name.trim(), normalizedEmail, phone));
        } catch (HttpClientErrorException.Conflict exception) {
            customer = users.findAll().stream()
                    .filter(existing -> existing.email().equalsIgnoreCase(normalizedEmail))
                    .findFirst()
                    .orElseThrow(() -> exception);
        }
        return accounts.save(new StoreAccount(name.trim(), normalizedEmail,
                passwords.encode(rawPassword), customer.id(), StoreAccount.Role.USER));
    }

    @Transactional
    public StoreAccount ensureAdmin(String email, String password) {
        return accounts.findByEmailIgnoreCase(email).orElseGet(() -> {
            UserServiceClient.Customer customer;
            try {
                customer = users.create(new UserServiceClient.CustomerInput(
                        "Quản trị viên AutoDeutsch", email, "0900000000"));
            } catch (HttpClientErrorException.Conflict exception) {
                customer = users.findAll().stream()
                        .filter(existing -> existing.email().equalsIgnoreCase(email))
                        .findFirst()
                        .orElseThrow(() -> exception);
            }
            return accounts.save(new StoreAccount("Quản trị viên AutoDeutsch", email,
                    passwords.encode(password), customer.id(), StoreAccount.Role.ADMIN));
        });
    }
}
