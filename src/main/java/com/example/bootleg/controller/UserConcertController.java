package com.example.bootleg.controller;

import com.example.bootleg.dto.UserConcertRequestDto;
import com.example.bootleg.dto.UserConcertResponseDto;
import com.example.bootleg.service.UserConcertService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/attended-concerts")
@CrossOrigin(origins = "http://localhost:4200")
public class UserConcertController {

    private final UserConcertService userConcertService;

    public UserConcertController(UserConcertService userConcertService) {
        this.userConcertService = userConcertService;
    }

    @GetMapping
    public ResponseEntity<List<UserConcertResponseDto>> getMyAttendedConcerts(Authentication authentication) {
        // Se la richiesta arriva qui, Spring Security ha già validato il token/sessione
        return ResponseEntity.ok(userConcertService.getUserConcerts(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<UserConcertResponseDto> addOrUpdateUserConcert(
            @Valid @RequestBody UserConcertRequestDto request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(userConcertService.saveUserConcert(authentication.getName(), request));
    }

    @DeleteMapping("/{concertId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeUserConcert(
            @PathVariable Long concertId,
            Authentication authentication
    ) {
        userConcertService.deleteUserConcert(authentication.getName(), concertId);
    }
}