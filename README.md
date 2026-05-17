
# Abschluss-Projekt DBW 2025-26

Eine vollständig containerisierte E-Commerce-Anwendung mit Spring Boot und PostgreSQL.

## 📋 Projektübersicht

Dieses Projekt ist eine REST-API-basierte Anwendung zur Verwaltung von Kunden, Produkten, Bestellungen, Mitarbeitern und Adressen. Die Anwendung ist mit Spring Boot entwickelt und nutzt PostgreSQL als Datenbank.

**Technologie-Stack:**
- **Backend:** Spring Boot 3.5.8
- **Java:** Version 17
- **Datenbank:** PostgreSQL 17.7
- **API-Dokumentation:** Swagger/OpenAPI
- **Containerisierung:** Docker & Docker Compose

## 🚀 Quick Start

### Voraussetzungen
- Docker & Docker Compose installiert
- Java 17+ (optional, wenn lokal entwickelt wird)
- Maven (optional, wenn lokal entwickelt wird)

### Installation & Start

1. **Repository klonen und in das Verzeichnis wechseln:**
   ```bash
   cd dbw25-26-abschlussprojekt
   ```

2. **Docker-Container starten:**
   ```bash
   docker-compose up -d
   ```

   Dies startet:
   - PostgreSQL-Datenbank (Port 5432)
   - Spring Boot-Anwendung (Port 8080)

3. **API-Dokumentation aufrufen:**
   ```
   http://localhost:8080/swagger-ui.html
   ```

### Persistente Datenbank

Falls Sie Ihre Datenbankänderungen persistent speichern möchten, nutzen Sie stattdessen:

```bash
docker-compose -f docker-compose-persistent.yml up -d
```

## 🏗️ Projektstruktur

```
spring-boot/
├── src/
│   ├── main/
│   │   ├── java/com/dbw/spring_boot/
│   │   │   ├── controller/          # REST-API Controller
│   │   │   │   ├── KundeController
│   │   │   │   ├── ProduktController
│   │   │   │   ├── BestellungController
│   │   │   │   ├── BestellpositionController
│   │   │   │   ├── MitarbeiterController
│   │   │   │   ├── AdresseController
│   │   │   │   ├── LoginController
│   │   │   │   ├── ReportController
│   │   │   │   └── StartPageController
│   │   │   ├── model/               # Datenmodelle
│   │   │   └── repository/          # Datenzugriff
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql            # Datenbankschema
│   │       └── data.sql              # Beispieldaten
│   └── test/
├── pom.xml                           # Maven-Konfiguration
└── target/                           # Kompilierte Artifacts
```

## 📚 API-Endpunkte

Die Anwendung stellt folgende REST-APIs zur Verfügung:

- **Kunden**: `/api/kunden` - Verwaltung von Kundendaten
- **Produkte**: `/api/produkte` - Produktkatalog
- **Bestellungen**: `/api/bestellungen` - Bestellverwaltung
- **Bestellpositionen**: `/api/bestellpositionen` - Details der Bestellungen
- **Mitarbeiter**: `/api/mitarbeiter` - Mitarbeiterdaten
- **Adressen**: `/api/adressen` - Adressenverwaltung
- **Login**: `/api/login` - Authentifizierung
- **Reports**: `/api/reports` - Reportgenerierung
- **Startseite**: `/` - Startseite der Anwendung

Vollständige API-Dokumentation: [Swagger UI](http://localhost:8080/swagger-ui.html)

## 🔧 Datenbankkonfiguration

**Verbindungsdetails:**
```properties
URL: jdbc:postgresql://localhost:5432/abschlussprojekt
Benutzername: lordoftherows
Passwort: rows123
```

Das Schema und die Beispieldaten werden automatisch beim Start aus `schema.sql` und `data.sql` geladen.

## 💻 Lokale Entwicklung

### Backend starten (ohne Docker)

1. **Maven Abhängigkeiten installieren:**
   ```bash
   cd spring-boot
   mvn clean install
   ```

2. **Anwendung starten:**
   ```bash
   mvn spring-boot:run
   ```

Die Anwendung läuft dann unter `http://localhost:8080`

### Logs ansehen

```bash
# Docker-Container Logs
docker-compose logs -f app

# Oder nur die Datenbank-Logs
docker-compose logs -f db
```

## 🛑 Container stoppen

```bash
docker-compose down
```

Mit `-v` Flag wird auch das Volumen gelöscht (Daten gehen verloren):
```bash
docker-compose down -v
```

## 📝 Datenbankinitialisierung

Die Datenbank wird automatisch beim ersten Start initialisiert:

- **schema.sql**: Erstellt alle benötigten Tabellen und Beziehungen
- **data.sql**: Lädt Beispieldaten

Um diese Dateien zu ändern, bearbeiten Sie:
- `spring-boot/src/main/resources/schema.sql`
- `spring-boot/src/main/resources/data.sql`

Nach Änderungen: Container neu bauen und starten.

## 🐛 Troubleshooting

### Problem: Port 5432 wird bereits verwendet
```bash
docker-compose down
# oder spezifischen Service stoppen
docker stop <container_id>
```

### Problem: Datenbank-Verbindungsfehler
- Stelle sicher, dass PostgreSQL-Container läuft: `docker ps`
- Prüfe die Konfiguration in `application.properties`
- Warte 5-10 Sekunden nach dem Start, bis die Datenbank bereit ist

### Problem: Maven-Abhängigkeiten
```bash
mvn clean install -U
```

## 📄 Lizenz

Dieses Projekt ist Teil des Fachsemesters 5 (2025-26) und für schulische Zwecke.

---

**Letzter Update:** Mai 2026
