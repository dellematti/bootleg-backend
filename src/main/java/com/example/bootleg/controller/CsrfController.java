package com.example.bootleg.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsrfController {

    @GetMapping("/auth/csrf")
    public ResponseEntity<Void> csrf(CsrfToken csrfToken) {
        // accedere al token forza la sua risoluzione/generazione
        csrfToken.getToken();
        return ResponseEntity.ok().build();
    }
}
