# Asterix API

[English](README.md) · [Deutsch](README.de.md) · [العربية](README.ar.md)

Eine kleine REST-API zur Verwaltung von Asterix-Figuren, gebaut mit Java und Spring Boot.
Dies ist ein **Lernprojekt** aus einem Java-Bootcamp (2024) — es zeigt eine saubere
Controller- / Service- / Repository-Struktur, MongoDB-Persistenz und Unit-Tests.
Es ist kein Produktivsystem, und es gibt keine Live-Demo; die API läuft lokal.

Das Projekt ist eine reine API (keine Weboberfläche), daher befindet sich die
Sprachumschaltung in diesen README-Dateien.

## Tech-Stack

- Java 21
- Spring Boot 3.3.4 (Spring Web, Spring Data MongoDB)
- MongoDB
- Maven (Wrapper enthalten)
- JUnit 5 + Mockito für Tests

## Architektur

| Klasse | Aufgabe |
| --- | --- |
| `CharacterController` | REST-Endpunkte unter `/asterix/characters` |
| `AsterixController` | Kleiner API-Index unter `GET /asterix` |
| `CharacterService` | Geschäftslogik: Validierung, Not-Found-Behandlung |
| `CharacterRepository` | Spring-Data-`MongoRepository` |
| `IdService` | Erzeugt UUIDs für neue Figuren |
| `Character` | Java-`record`, gespeichert als MongoDB-Dokument |

## Endpunkte

| Methode | Pfad | Beschreibung | Erfolg | Fehler |
| --- | --- | --- | --- | --- |
| GET | `/asterix` | API-Index | 200 | – |
| GET | `/asterix/characters` | Alle Figuren auflisten | 200 | – |
| GET | `/asterix/characters/{id}` | Eine Figur abrufen | 200 | 404 |
| POST | `/asterix/characters` | Figur erstellen (ID wird generiert) | 201 + `Location` | 400 |
| PUT | `/asterix/characters/{id}` | Figur aktualisieren (ID im Body muss zur Pfad-ID passen) | 200 | 400, 404 |
| DELETE | `/asterix/characters/{id}` | Figur löschen | 204 | 404 |

Eine Figur sieht so aus:

```json
{
  "id": "generated-uuid",
  "name": "Asterix",
  "age": 35,
  "profession": "Krieger"
}
```

Validierung: `name` und `profession` dürfen nicht leer sein, `age` muss zwischen 0 und 150 liegen.
Ungültige Eingaben liefern `400` mit einer Fehlermeldung, z. B. `{"error": "Name must not be blank"}`.
Das Aktualisieren oder Löschen einer nicht existierenden Figur liefert `404`.

### Beispiele

```bash
# Figur erstellen
curl -i -X POST http://localhost:8080/asterix/characters \
  -H "Content-Type: application/json" \
  -d '{"name":"Asterix","age":35,"profession":"Krieger"}'

# Alle Figuren auflisten
curl http://localhost:8080/asterix/characters

# Eine Figur abrufen / aktualisieren / löschen (<id> durch eine echte ID ersetzen)
curl http://localhost:8080/asterix/characters/<id>

curl -X PUT http://localhost:8080/asterix/characters/<id> \
  -H "Content-Type: application/json" \
  -d '{"id":"<id>","name":"Asterix","age":36,"profession":"Krieger"}'

curl -X DELETE http://localhost:8080/asterix/characters/<id>
```

## Lokal ausführen

Voraussetzungen: JDK 21 und eine MongoDB-Instanz.

Die Datenbankverbindung wird aus der Umgebungsvariable `MONGODB_URI` gelesen.
Ist sie nicht gesetzt, verwendet die API `mongodb://localhost:27017/asterix_api`,
sodass eine lokal laufende MongoDB direkt funktioniert.

```bash
# optional: eigene MongoDB angeben
export MONGODB_URI="mongodb://localhost:27017/asterix_api"

./mvnw spring-boot:run
```

Die API läuft dann auf `http://localhost:8080`.

## Tests

```bash
./mvnw test
```

`CharacterServiceTest` deckt die Service-Logik ab (Erstellen, Auflisten, Finden,
Aktualisieren, Löschen, Validierung und Not-Found-Fälle) mit Mockito-Mocks.
`CharacterControllerTest` prüft das HTTP-Verhalten (201 + `Location`, 400, 404)
mit Standalone-MockMvc, ohne Datenbank.

## Bekannte Einschränkungen

- Lernprojekt: keine Authentifizierung, keine Paginierung, noch keine OpenAPI-/Swagger-Dokumentation.
- Keine Live-Demo — lokal ausführen wie oben beschrieben.
