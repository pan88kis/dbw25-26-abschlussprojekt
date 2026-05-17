package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/adressen")
public class AdresseController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    @GetMapping
    public List<Map<String, Object>> getAllAdressen(@RequestParam(required = false) Integer id) throws SQLException {
        List<Map<String, Object>> adressenListe = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM adresse";
            if (id != null) sql += " WHERE adresse_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            if (id != null) stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> adr = new HashMap<>();
                adr.put("adresseId", rs.getInt("adresse_id"));
                adr.put("aktiv", rs.getBoolean("aktiv"));
                adr.put("strasse", rs.getString("strasse"));
                adr.put("hausnummer", rs.getString("hausnummer"));
                adr.put("plz", rs.getLong("plz"));
                adr.put("ort", rs.getString("ort"));
                adr.put("land", rs.getString("land"));
                adressenListe.add(adr);
            }
        }
        return adressenListe;
    }

    @PostMapping
    public Map<String, Object> createAdresse(@RequestBody Map<String, Object> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "INSERT INTO adresse (aktiv, strasse, hausnummer, plz, ort, land) VALUES (?, ?, ?, ?, ?, ?) RETURNING adresse_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBoolean(1, (Boolean) payload.get("aktiv"));
            stmt.setString(2, (String) payload.get("strasse"));
            stmt.setString(3, (String) payload.get("hausnummer"));
            stmt.setLong(4, ((Number) payload.get("plz")).longValue());
            stmt.setString(5, (String) payload.get("ort"));
            stmt.setString(6, (String) payload.get("land"));
            ResultSet rs = stmt.executeQuery();
            rs.next();
            payload.put("adresseId", rs.getInt("adresse_id"));
            return payload;
        }
    }

    @PutMapping
    public String updateAdresse(@RequestParam Integer id, @RequestBody Map<String, Object> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE adresse SET aktiv=?, strasse=?, hausnummer=?, plz=?, ort=?, land=? WHERE adresse_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBoolean(1, (Boolean) payload.get("aktiv"));
            stmt.setString(2, (String) payload.get("strasse"));
            stmt.setString(3, (String) payload.get("hausnummer"));
            stmt.setLong(4, ((Number) payload.get("plz")).longValue());
            stmt.setString(5, (String) payload.get("ort"));
            stmt.setString(6, (String) payload.get("land"));
            stmt.setInt(7, id);
            int updated = stmt.executeUpdate();
            return updated > 0 ? "Adresse updated" : "Adresse nicht gefunden";
        }
    }
}
