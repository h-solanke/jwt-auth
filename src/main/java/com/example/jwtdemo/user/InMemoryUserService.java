package com.example.jwtdemo.user;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** A Map instead of a database, to keep the focus on security. Data is lost on restart. */
@Service
public class InMemoryUserService implements UserDetailsService {

    private record StoredUser(String username, String passwordHash, String role) {}

    private final Map<String, StoredUser> users = new ConcurrentHashMap<>();
    private final PasswordEncoder passwordEncoder;

    public InMemoryUserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        create("user", "password123", "USER");   // demo accounts only
        create("admin", "admin12345", "ADMIN");
    }

    /** Returns false if the username is taken. */
    public boolean create(String username, String rawPassword, String role) {
        StoredUser user = new StoredUser(username, passwordEncoder.encode(rawPassword), role);
        return users.putIfAbsent(username, user) == null;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        StoredUser stored = users.get(username);
        if (stored == null) {
            throw new UsernameNotFoundException("User not found");
        }
        // Build a new object each time: Spring may erase the password after login
        return User.withUsername(stored.username())
                .password(stored.passwordHash())
                .roles(stored.role())          // "ADMIN" becomes "ROLE_ADMIN"
                .build();
    }
}
