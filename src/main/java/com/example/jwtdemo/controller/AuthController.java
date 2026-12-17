package com.example.jwtdemo.controller;

import com.example.jwtdemo.dto.AuthResponse;
import com.example.jwtdemo.dto.LoginRequest;
import com.example.jwtdemo.dto.RegisterRequest;
import com.example.jwtdemo.security.JwtService;
import com.example.jwtdemo.user.InMemoryUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final InMemoryUserService userService;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          InMemoryUserService userService,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        // The server picks the role. Never accept it from the client.
        if (!userService.create(request.username(), request.password(), "USER")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        return tokenFor(userService.loadUserByUsername(request.username()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        // Throws AuthenticationException if the username or password is wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return tokenFor((UserDetails) authentication.getPrincipal());
    }

    private AuthResponse tokenFor(UserDetails user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.expiresInSeconds());
    }
}
