# Bootleg Backend API Documentation

Questa documentazione descrive le API implementate nel backend `bootleg` per il frontend.

## Autenticazione e sessione

### POST /auth/login

- Body JSON:
  ```json
  {
    "username": "user",
    "password": "pass"
  }
  ```
- Risposta: `200 OK`
  - Cookie settati:
    - `access_token` (HTTP-only)
    - `refresh_token` (HTTP-only)
- Note:
  - il frontend deve inviare credenziali con `withCredentials: true`
  - il payload di risposta è un oggetto con `message`

### POST /auth/register

- Body JSON:
  ```json
  {
    "username": "user",
    "password": "pass"
  }
  ```
- Risposta: `201 Created`
- Note:
  - crea un nuovo utente con ruolo `ROLE_USER`

### POST /auth/refresh

- Usa il cookie `refresh_token` inviato automaticamente dal browser
- Risposta: `200 OK`
  - imposta un nuovo cookie `access_token`
- Note:
  - richiede `refresh_token` valido e non scaduto

### POST /auth/logout

- Cancella i cookie `access_token` e `refresh_token`
- Risposta: `200 OK`

### GET /auth/me

- Richiede autenticazione valida
- Risposta: `200 OK`
  ```json
  {
    "username": "user",
    "authorities": [
    "ROLE_USER"
    ]
  }
  ```

## Concerti Ticketmaster

### GET /api/concerts/italy

- Restituisce eventi Ticketmaster per l'Italia.
- Risposta: `200 OK`
  - lista di `EventDto`:
    - `id`
    - `name`
    - `date`
    - `city`
    - `venue`
    - `imageUrl`
    - `ticketUrl`
- Note:
  - endpoint pubblico
  - usato per concerti esterni Ticketmaster separati dalla lista Setlist

## Dettagli Setlist di un concerto

### GET /api/concerts/{concertId}/setlist

- Recupera la setlist collegata a un concerto locale.
- `concertId` è l'ID del concerto memorizzato nel DB locale.
- Risposta: `200 OK`
  - `ConcertSetlistDto`:
    - `concertId`
    - `setlistId`
    - `concertName`
    - `artistName`
    - `eventDate`
    - `venue`
    - `city`
    - `sets`
      - `name`
      - `songs`
        - `name`
- Errori:
  - `404 Not Found` se il concerto non esiste o non ha `setlistId`
- Note:
  - l'endpoint chiama Setlist.fm on-demand usando `concert.setlistId`
  - utile per mostrare la lista dei brani suonati nel concerto

## Artisti e concerti Setlist.fm

### GET /api/artists

- Restituisce tutti gli artisti salvati localmente
- Risposta: `200 OK`

### GET /api/artists/search?q={query}

- Cerca artisti su Deezer
- Risposta: `200 OK`
  - lista di `ArtistDto`

### GET /api/artists/{id}

- Recupera un artista per ID
- Risposta: `200 OK`

### GET /api/artists/{id}/page?page={page}&city={city}

- Restituisce la pagina dati dell'artista con concerti Setlist.fm
- Query parameters:
  - `page` (default `1`)
  - `city` (opzionale)
- Risposta: `200 OK`
  - `ArtistPageResponseDto`
    - `id`
    - `name`
    - `imageUrl`
    - `concerts`: lista di concerti locali
      - `id` (ID interno local DB)
      - `name`
      - `date`
      - `venue`
      - `city`
      - `ticketUrl`
      - `imageUrl`
- Note:
  - questi concerti sono derivati da Setlist.fm e memorizzati localmente
  - `concert.id` è l'identificatore da usare per salvare recensioni/partecipazioni

## User Concert / Recensioni

Queste API richiedono autenticazione perché sono sotto `/api/users/me/**`.
Il frontend deve inviare cookie con `withCredentials: true`.

### GET /api/users/me/attended-concerts

- Recupera la lista di concerti salvati dall'utente
- Risposta: `200 OK`
  ```json
  [
    {
      "id": 1,
      "concertId": 123,
      "concertName": "Concerto",
      "concertDate": "2026-10-10",
      "venue": "Alcatraz",
      "city": "Milano (IT)",
      "imageUrl": "...",
      "ticketUrl": "...",
      "attended": true,
      "rating": 5,
      "review": "Bellissimo!",
      "reviewedAt": "2026-06-23T12:34:56"
    }
  ]
  ```

### POST /api/users/me/attended-concerts

- Body JSON:
  ```json
  {
    "concertId": 123,
    "attended": true,
    "rating": 4,
    "review": "Una serata pazzesca"
  }
  ```
- Note:
  - `concertId` è obbligatorio
  - `attended` è opzionale ma consigliato
  - `rating` è opzionale, ma se presente deve essere tra `1` e `5`
  - `review` è opzionale
  - se `rating` o `review` sono forniti, il backend imposta automaticamente `attended = true`
  - `review` viene trimmato prima del salvataggio

- Risposta: `200 OK`
  - ritorna l'oggetto aggiornato

### DELETE /api/users/me/attended-concerts/{concertId}

- Rimuove l'associazione utente-concerto
- Risposta: `204 No Content`

## Modello dei dati importanti

### `Concert`

- `id`: ID locale
- `setlistId`: ID originale Setlist.fm
- `name`, `date`, `venue`, `city`, `ticketUrl`, `imageUrl`
- `artist`: artista associato

### `UserConcert`

- `user`: utente proprietario
- `concert`: concerto locale
- `attended`: booleano
- `rating`: `1..5`
- `review`: testo
- `reviewedAt`: timestamp

## Error handling

### Formato errori API

- Errore generico
  ```json
  {
    "code": "bad_request",
    "message": "Rating must be between 1 and 5"
  }
  ```
- Errore di validazione dei campi
  ```json
  {
    "code": "validation_error",
    "message": "Validation failed",
    "details": {
      "rating": "must be between 1 and 5"
    }
  }
  ```

## Frontend integration notes

- Usa `withCredentials: true` su tutte le chiamate che coinvolgono autenticazione o cookie.
- Il token di accesso è memorizzato in cookie HTTP-only `access_token`.
- Il token di refresh è memorizzato in cookie HTTP-only `refresh_token`.
- Le chiamate a `/api/users/me/attended-concerts` richiedono autenticazione.
- Usa gli `id` di concerto restituiti da `/api/artists/{id}/page` per creare o aggiornare le recensioni dell'utente.

## Esempio di flusso frontend

1. Effettua login su `/auth/login`
2. Carica la pagina artista con `/api/artists/{id}/page?page=1`
3. Mostra la lista dei concerti con i `concert.id`
4. Quando l'utente salva recensione/partecipazione, chiama `POST /api/users/me/attended-concerts`
5. Recupera la lista personale con `GET /api/users/me/attended-concerts`
6. Per rimuovere un concerto dalla lista dell'utente, chiama `DELETE /api/users/me/attended-concerts/{concertId}`
