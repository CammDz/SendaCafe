package com.sendacafe.service;

import com.sendacafe.model.AppUser;
import com.sendacafe.model.Role;
import com.sendacafe.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AccountService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public void registerClient(String fullName, String username, String password, String confirmation) {
        createAccount(fullName, username, password, confirmation, Role.CLIENTE);
    }

    @Transactional
    public void createStaff(String fullName, String username, String password,
                            String confirmation, Role role) {
        if (role != Role.CAJERO && role != Role.BARISTA && role != Role.MESERO) {
            throw new IllegalArgumentException("El Administrador solo puede crear cuentas de Cajero, Barista o Mesero.");
        }
        createAccount(fullName, username, password, confirmation, role);
    }

    private void createAccount(String fullName, String username, String password,
                               String confirmation, Role role) {
        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanUsername = username == null ? "" : username.trim().toLowerCase(java.util.Locale.ROOT);
        if (cleanName.length() < 3 || cleanName.length() > 120) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 120 caracteres.");
        }
        if (!cleanUsername.matches("[a-z0-9._-]{3,60}")) {
            throw new IllegalArgumentException("El usuario debe tener entre 3 y 60 caracteres: letras minúsculas, números, punto, guion o guion bajo.");
        }
        if (users.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está ocupado. Elige otro.");
        }
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 72 caracteres.");
        }
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
        users.save(new AppUser(cleanUsername, encoder.encode(password), cleanName, role, true));
    }
}
