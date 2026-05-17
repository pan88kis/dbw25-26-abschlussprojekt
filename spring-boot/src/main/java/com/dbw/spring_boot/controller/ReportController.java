package com.dbw.spring_boot.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/report")
public class ReportController {

    private final JdbcTemplate jdbcTemplate;

    public ReportController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/kunde/summe-anzahl-bestellungen")
    public List<Map<String, Object>> getKundeSummeAnzahlBestellungen() {
        String sql = """
            SELECT
                kunde_id AS "kundeId",
                email,
                anzahl_bestellungen AS "anzahlBestellungen",
                gesamtsumme
            FROM v_kunde_summe_anzahl_bestellungen
        """;

        return jdbcTemplate.queryForList(sql);
    }

    @GetMapping("/produkt/verkaufszahlen")
    public List<Map<String, Object>> getProduktVerkaufszahlen() {
        String sql = """
            SELECT
                sku,
                name,
                gesamt_verkaufte_menge AS "gesamtVerkaufteMenge",
                umsatz,
                anzahl_bestellungen AS "anzahlBestellungen"
            FROM v_produkt_verkaufszahlen
        """;

        return jdbcTemplate.queryForList(sql);
    }

    @GetMapping("/mitarbeiter/uebersicht")
    public List<Map<String, Object>> getMitarbeiterUebersicht() {
        String sql = """
            SELECT
                personal_nr AS "personalNr",
                anzahl_verwalteter_bestellungen AS "anzahlVerwalteterBestellungen",
                anzahl_angelegter_produkte AS "anzahlAngelegterProdukte"
            FROM v_mitarbeiter_uebersicht
        """;

        return jdbcTemplate.queryForList(sql);
    }

    @GetMapping("/mitarbeiter/bestellstatus-uebersicht")
    public List<Map<String, Object>> getMitarbeiterBestellstatusUebersicht() {
        String sql = """
            SELECT
                personal_nr AS "personalNr",
                status,
                anzahl_bestellungen AS "anzahlBestellungen"
            FROM v_mitarbeiter_bestellstatus_uebersicht
        """;

        return jdbcTemplate.queryForList(sql);
    }
}
