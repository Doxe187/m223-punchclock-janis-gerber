# Sequenzdiagramme Authentifizierung (JWT)

Die Authentifizierung der Punchclock wird mit **JSON Web Tokens (JWT)** umgesetzt (Quarkus-Erweiterung `smallrye-jwt`).
Das Token wird nach dem Login im Browser (`localStorage`) gespeichert und bei jeder Anfrage im Header
`Authorization: Bearer <token>` mitgeschickt. Der Server ist zustandslos: Er speichert keine Sessions, sondern
prüft nur die Signatur und Gültigkeit des Tokens.

Beteiligte Komponenten:

| Komponente | Beschreibung |
|---|---|
| Browser | `index.html` / `script.js` |
| JWT-Filter | Quarkus SmallRye JWT, prüft das Token vor dem Controller |
| SessionController | REST-Endpunkt `/auth/login` |
| UserService / UserRepository | Laden und Prüfen des Benutzers |
| EntryController / EntryService / EntryRepository | Bestehende Schichten für Zeiteinträge |
| Datenbank | PostgreSQL |

## 1. Anmelden (Login)

```mermaid
sequenceDiagram
    autonumber
    actor U as Benutzer
    participant B as Browser (script.js)
    participant SC as SessionController
    participant US as UserService
    participant UR as UserRepository
    participant DB as PostgreSQL

    U->>B: E-Mail + Passwort eingeben, "Anmelden" klicken
    B->>SC: POST /auth/login {email, password}
    SC->>US: authenticate(email, password)
    US->>UR: findByEmail(email)
    UR->>DB: SELECT * FROM users WHERE email = ?
    DB-->>UR: Datensatz (inkl. Passwort-Hash, Rolle)
    UR-->>US: Optional<User>

    alt Benutzer existiert und Passwort-Hash stimmt (bcrypt verify)
        US->>US: JWT erzeugen (sub, groups/Rolle, exp) und signieren
        US-->>SC: Token
        SC-->>B: 200 OK {token}
        B->>B: Token in localStorage speichern
        B-->>U: Zeiteinträge anzeigen
    else Benutzer unbekannt oder Passwort falsch
        US-->>SC: Fehler
        SC-->>B: 401 Unauthorized
        B-->>U: Fehlermeldung "Login fehlgeschlagen"
    end
```

## 2. Abmelden (Logout)

Da JWT zustandslos ist, gibt es serverseitig keine Session, die gelöscht werden muss.
Der Logout erfolgt, indem der Browser das Token verwirft. Es ist danach nicht mehr verfügbar und jede
weitere Anfrage wird mit `401` abgewiesen. Ein gestohlenes Token bleibt allerdings bis zum Ablauf (`exp`)
gültig, deshalb wird eine kurze Gültigkeitsdauer gewählt.

```mermaid
sequenceDiagram
    autonumber
    actor U as Benutzer
    participant B as Browser (script.js)
    participant F as JWT-Filter
    participant EC as EntryController

    U->>B: "Abmelden" klicken
    B->>B: localStorage.removeItem("token")
    B-->>U: Login-Formular anzeigen

    Note over B,EC: Spätere Anfrage ohne Token
    B->>F: GET /entries (ohne Authorization-Header)
    F-->>B: 401 Unauthorized
    Note over F,EC: Controller und Datenbank werden nicht erreicht
    B-->>U: Login-Formular anzeigen
```

## 3. Authentifizierung bei einer Datenabfrage (Zeiteintrag hinzufügen)

```mermaid
sequenceDiagram
    autonumber
    actor U as Benutzer
    participant B as Browser (script.js)
    participant F as JWT-Filter
    participant EC as EntryController
    participant ES as EntryService
    participant ER as EntryRepository
    participant DB as PostgreSQL

    U->>B: Formular ausfüllen, "Speichern" klicken
    B->>B: Token aus localStorage lesen
    B->>F: POST /entries {checkIn, checkOut, categoryId, tagIds}<br/>Authorization: Bearer <token>

    alt Token fehlt, Signatur ungültig oder abgelaufen
        F-->>B: 401 Unauthorized
        B->>B: Token löschen
        B-->>U: Login-Formular anzeigen
    else Token gültig, Rolle nicht berechtigt (@RolesAllowed)
        F-->>B: 403 Forbidden
        B-->>U: Fehlermeldung "Keine Berechtigung"
    else Token gültig und Rolle berechtigt
        F->>EC: create(dto) mit JsonWebToken (sub, groups)
        EC->>ES: createEntry(entry, categoryId, tagIds)
        ES->>ER: persist(entry)
        ER->>DB: INSERT INTO entry ...
        DB-->>ER: OK (neue ID)
        ER-->>ES: Entry
        ES-->>EC: Entry
        EC-->>B: 200 OK {EntryDto}
        B-->>U: Neuen Eintrag in Tabelle anzeigen
    end
```
