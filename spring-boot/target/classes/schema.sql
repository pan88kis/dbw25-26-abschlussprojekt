

CREATE TYPE adress_typ AS ENUM ('Lieferadresse', 'Rechnungsadresse');

CREATE TYPE bestellung_status AS ENUM (
    'neu',
    'bezahlt',
    'versendet',
    'abgeschlossen',
    'storniert',
    'wartend'
);


CREATE TABLE adresse (
     adresse_id SERIAL PRIMARY KEY,
     aktiv BOOLEAN NOT NULL,
     strasse VARCHAR(60) NOT NULL
         CHECK (strasse ~ '^[A-ZÄÖÜ][a-zäöüß]*$'),
    hausnummer VARCHAR(10) NOT NULL
        CHECK (hausnummer ~ '^[0-9]+[a-z]?$'),
    plz NUMERIC(12,0) NOT NULL,
    ort VARCHAR(50) NOT NULL,
    land VARCHAR(50) NOT NULL
);


CREATE TABLE kunde (
   kunde_id SERIAL PRIMARY KEY,
   email VARCHAR(256) NOT NULL UNIQUE
       CHECK (email ~ '^.+@.+\..+$'),
    vorname VARCHAR(32) NOT NULL
        CHECK (vorname ~ '^[A-Za-zÄäÖöÜüß]+$'),
    nachname VARCHAR(32) NOT NULL
        CHECK (nachname ~ '^[A-Za-zÄäÖöÜüß]+$'),
    passwort VARCHAR(20) NOT NULL
        CHECK (
            LENGTH(passwort) BETWEEN 5 AND 20
            AND passwort ~ '[A-Za-z]'
            AND passwort ~ '[0-9]'
            AND passwort ~ '[^A-Za-z0-9]'
        )
);


CREATE TABLE mitarbeiter (
     personal_nr SERIAL PRIMARY KEY,
     vorname VARCHAR(50) NOT NULL,
     nachname VARCHAR(50) NOT NULL,
     email VARCHAR(100) NOT NULL,
     passwort VARCHAR(20) NOT NULL
         CHECK (
             LENGTH(passwort) BETWEEN 5 AND 20
                 AND passwort ~ '[A-Za-z]'
         AND passwort ~ '[0-9]'
         AND passwort ~ '[^A-Za-z0-9]'
)
    );



CREATE TABLE produkt (
     sku VARCHAR(50) PRIMARY KEY,
     name VARCHAR(100) NOT NULL,
     preis NUMERIC(10,2) NOT NULL
         CHECK (preis >= 0),
     lagerbestand INT NOT NULL
         CHECK (lagerbestand >= 0),
     angelegt_von INT NOT NULL
         REFERENCES mitarbeiter(personal_nr)
);


CREATE TABLE bestellung (
    bestellung_id SERIAL PRIMARY KEY,
    datum TIMESTAMP NOT NULL,
    status bestellung_status NOT NULL,
    mitarbeiterzuweis INT NOT NULL
        REFERENCES mitarbeiter(personal_nr),
    kunde_id INT NOT NULL
        REFERENCES kunde(kunde_id)
);


CREATE TABLE kunde_hat_adressen (
    adresse_id INT NOT NULL
        REFERENCES adresse(adresse_id),
    kunde_id INT NOT NULL
        REFERENCES kunde(kunde_id),
    typ adress_typ NOT NULL,
    PRIMARY KEY (adresse_id, kunde_id)
);

-- =====================
-- BESTELLPOSITION
-- =====================

CREATE TABLE bestellposition (
     position_id SERIAL PRIMARY KEY,
     menge INT NOT NULL CHECK (menge > 0),
     sku VARCHAR(50) NOT NULL
         REFERENCES produkt(sku),
     bestellung_id INT NOT NULL
         REFERENCES bestellung(bestellung_id)
);


-- TRIGGER FUNCTIONS


CREATE OR REPLACE FUNCTION handle_bestellposition_lagerbestand()
RETURNS TRIGGER AS $$
DECLARE
best_status bestellung_status;
    diff INT;
BEGIN
SELECT status INTO best_status
FROM bestellung
WHERE bestellung_id = COALESCE(NEW.bestellung_id, OLD.bestellung_id);

IF best_status = 'storniert' THEN
        RETURN NEW;
END IF;

    IF TG_OP = 'INSERT' THEN
        IF (SELECT lagerbestand FROM produkt WHERE sku = NEW.sku) < NEW.menge THEN
            RAISE EXCEPTION 'Nicht genug Lagerbestand';
END IF;

UPDATE produkt
SET lagerbestand = lagerbestand - NEW.menge
WHERE sku = NEW.sku;

ELSIF TG_OP = 'UPDATE' THEN
        diff := NEW.menge - OLD.menge;

        IF diff > 0 AND
           (SELECT lagerbestand FROM produkt WHERE sku = NEW.sku) < diff THEN
            RAISE EXCEPTION 'Nicht genug Lagerbestand für Update';
END IF;

UPDATE produkt
SET lagerbestand = lagerbestand - diff
WHERE sku = NEW.sku;

ELSIF TG_OP = 'DELETE' THEN
UPDATE produkt
SET lagerbestand = lagerbestand + OLD.menge
WHERE sku = OLD.sku;
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =====================
-- TRIGGERS
-- =====================

CREATE TRIGGER trg_bestellposition_lagerbestand
    AFTER INSERT OR UPDATE OR DELETE
                    ON bestellposition
                        FOR EACH ROW
                        EXECUTE FUNCTION handle_bestellposition_lagerbestand();

CREATE OR REPLACE FUNCTION handle_bestellung_storno()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'storniert'
       AND OLD.status NOT IN ('neu', 'bezahlt') THEN
        RAISE EXCEPTION 'Bestellung darf nicht storniert werden';
END IF;

    IF NEW.status = 'storniert' AND OLD.status <> 'storniert' THEN
UPDATE produkt p
SET lagerbestand = lagerbestand + bp.menge
    FROM bestellposition bp
WHERE bp.sku = p.sku
  AND bp.bestellung_id = OLD.bestellung_id;
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_bestellung_storno
    AFTER UPDATE OF status
    ON bestellung
    FOR EACH ROW
    EXECUTE FUNCTION handle_bestellung_storno();



CREATE OR REPLACE VIEW v_kunde_summe_anzahl_bestellungen AS
SELECT
    k.kunde_id,
    k.email,
    COUNT(DISTINCT b.bestellung_id) AS anzahl_bestellungen,
    COALESCE(SUM(bp.menge * p.preis), 0) AS gesamtsumme
FROM kunde k
         LEFT JOIN bestellung b ON k.kunde_id = b.kunde_id
         LEFT JOIN bestellposition bp ON b.bestellung_id = bp.bestellung_id
         LEFT JOIN produkt p ON bp.sku = p.sku
GROUP BY k.kunde_id, k.email
ORDER BY k.kunde_id;


CREATE OR REPLACE VIEW v_produkt_verkaufszahlen AS
SELECT
    p.sku,
    p.name,
    COALESCE(SUM(CASE WHEN b.status NOT IN ('neu','storniert') THEN bp.menge ELSE 0 END),0) AS gesamt_verkaufte_menge,
    COALESCE(SUM(CASE WHEN b.status NOT IN ('neu','storniert') THEN bp.menge * p.preis ELSE 0 END),0) AS umsatz,
    COUNT(DISTINCT bp.bestellung_id) AS anzahl_bestellungen
FROM produkt p
         LEFT JOIN bestellposition bp ON p.sku = bp.sku
         LEFT JOIN bestellung b ON bp.bestellung_id = b.bestellung_id
GROUP BY p.sku, p.name
ORDER BY gesamt_verkaufte_menge DESC;



CREATE OR REPLACE VIEW v_mitarbeiter_uebersicht AS
SELECT
    m.personal_nr,
    COUNT(DISTINCT b.bestellung_id) AS anzahl_verwalteter_bestellungen,
    COUNT(DISTINCT p.sku) AS anzahl_angelegter_produkte
FROM mitarbeiter m
         LEFT JOIN bestellung b ON m.personal_nr = b.mitarbeiterzuweis
         LEFT JOIN produkt p ON m.personal_nr = p.angelegt_von
GROUP BY m.personal_nr
ORDER BY m.personal_nr;



CREATE OR REPLACE VIEW v_mitarbeiter_bestellstatus_uebersicht AS
WITH status_all AS (
    SELECT unnest(enum_range(NULL::bestellung_status)) AS status
)
SELECT
    m.personal_nr,
    s.status,
    COUNT(b.bestellung_id) AS anzahl_bestellungen
FROM mitarbeiter m
         CROSS JOIN status_all s
         LEFT JOIN bestellung b ON m.personal_nr = b.mitarbeiterzuweis AND b.status = s.status
GROUP BY m.personal_nr, s.status
ORDER BY m.personal_nr, s.status;
