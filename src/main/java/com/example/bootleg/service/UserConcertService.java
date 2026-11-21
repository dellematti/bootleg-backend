package com.example.bootleg.service;

import com.example.bootleg.dto.UserConcertRequestDto;
import com.example.bootleg.dto.UserConcertResponseDto;
import com.example.bootleg.exception.BadRequestException;
import com.example.bootleg.exception.NotFoundException;
import com.example.bootleg.model.AppUser;
import com.example.bootleg.model.Concert;
import com.example.bootleg.model.UserConcert;
import com.example.bootleg.repository.ConcertRepository;
import com.example.bootleg.repository.UserConcertRepository;
import com.example.bootleg.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserConcertService {

    private final UserRepository userRepository;
    private final ConcertRepository concertRepository;
    private final UserConcertRepository userConcertRepository;

    public UserConcertService(UserRepository userRepository,
                              ConcertRepository concertRepository,
                              UserConcertRepository userConcertRepository) {
        this.userRepository = userRepository;
        this.concertRepository = concertRepository;
        this.userConcertRepository = userConcertRepository;
    }

    @Transactional(readOnly = true)
    public List<UserConcertResponseDto> getUserConcerts(String username) {
        AppUser user = findUser(username);
        return userConcertRepository.findByUser(user).stream()
                .map(this::toDto)
                .toList();
    }

    public UserConcertResponseDto saveUserConcert(String username, UserConcertRequestDto request) {
        AppUser user = findUser(username);
        Concert concert = findConcert(request.getConcertId());

        UserConcert userConcert = userConcertRepository.findByUserAndConcert(user, concert)
                .orElseGet(() -> createUserConcert(user, concert));

        // 1. Gestione Rating (permette l'annullamento se arriva null)
        if (request.getRating() != null) {
            int r = request.getRating();
            if (r < 1 || r > 5) {
                throw new BadRequestException("Il voto deve essere compreso tra 1 e 5");
            }
            userConcert.setRating(r);
        } else {
            userConcert.setRating(null); // Consente la rimozione del voto
        }

        // 2. Gestione Recensione (pulisce o azzera)
        if (request.getReview() != null && !request.getReview().isBlank()) {
            userConcert.setReview(request.getReview().trim());
        } else {
            userConcert.setReview(null); // Consente la rimozione del testo
        }

        // 3. Logica di Business "Attended" (Stile Letterboxd)
        boolean haContenuti = userConcert.getRating() != null || userConcert.getReview() != null;

        if (haContenuti) {
            userConcert.setAttended(true); // Regola ferrea: se valuti, ci sei stato
        } else if (request.getAttended() != null) {
            userConcert.setAttended(request.getAttended()); // Altrimenti segui l'esplicito del client
        }

        userConcert.setReviewedAt(LocalDateTime.now());

        return toDto(userConcertRepository.save(userConcert));
    }

    public void deleteUserConcert(String username, Long concertId) {
        AppUser user = findUser(username);
        Concert concert = findConcert(concertId);
        userConcertRepository.findByUserAndConcert(user, concert)
                .ifPresent(userConcertRepository::delete);
    }

    private AppUser findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Utente non trovato"));
    }

    private Concert findConcert(Long concertId) {
        return concertRepository.findById(concertId)
                .orElseThrow(() -> new NotFoundException("Concerto non trovato"));
    }

    private UserConcert createUserConcert(AppUser user, Concert concert) {
        UserConcert uc = new UserConcert();
        uc.setUser(user);
        uc.setConcert(concert);
        uc.setAttended(false); // Default sicuro
        return uc;
    }

    private UserConcertResponseDto toDto(UserConcert uc) {
        Concert c = uc.getConcert();

        // Recuperiamo il nome dell'artista in modo sicuro
        String nomeArtista = (c.getArtist() != null) ? c.getArtist().getName() : "Artista Sconosciuto";

        // Per l'immagine: se il concerto non ha una locandina (è null), usiamo la foto dell'artista.
        // (Se la classe Artist non ha getImageUrl(), sostituisci la riga sotto con: c.getImageUrl())
        String urlImmagine = (c.getImageUrl() != null) ? c.getImageUrl() :
                (c.getArtist() != null ? c.getArtist().getImageUrl() : null);

        return new UserConcertResponseDto(
                uc.getId(),
                c.getId(),
                c.getName(),
                c.getDate(),
                c.getVenue(),
                c.getCity(),
                urlImmagine,      // 🖼️ Ora passa la foto reale (Concerto o Artista)
                c.getTicketUrl(),
                uc.isAttended(),
                uc.getRating(),
                uc.getReview(),
                nomeArtista,      // 🎤 Ora passa il nome reale dell'artista
                uc.getReviewedAt()
        );
    }

}