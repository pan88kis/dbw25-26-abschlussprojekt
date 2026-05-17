package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/kunden")
public class KundeController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    // =====================
    // GET ALL KUNDEN
    // =====================
    @GetMapping
    public List<Map<String, Object>> getAllKunden(@RequestParam(required = false) Integer id,
                                                  @RequestParam(required = false) String email) throws SQLException {
        List<Map<String, Object>> kundenListe = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            String sql = "SELECT * FROM kunde k";
            if (id != null) {
                sql += " WHERE kunde_id = ?";
            } else if (email != null) {
                sql += " WHERE email = ?";
            }

            PreparedStatement stmt = conn.prepareStatement(sql);

            if (id != null) stmt.setInt(1, id);
            if (email != null) stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> kunde = new HashMap<>();
                kunde.put("kundeId", rs.getInt("kunde_id"));
                kunde.put("email", rs.getString("email"));
                kunde.put("vorname", rs.getString("vorname"));
                kunde.put("nachname", rs.getString("nachname"));
                kunde.put("passwort", rs.getString("passwort"));

                // Adressen des Kunden
                List<Map<String, Object>> adressenListe = new ArrayList<>();
                PreparedStatement adrStmt = conn.prepareStatement(
                        "SELECT a.*, kha.typ FROM adresse a " +
                        "JOIN kunde_hat_adressen kha ON a.adresse_id = kha.adresse_id " +
                        "WHERE kha.kunde_id = ?"
                );
                adrStmt.setInt(1, rs.getInt("kunde_id"));
                ResultSet adrRs = adrStmt.executeQuery();
                while (adrRs.next()) {
                    Map<String, Object> adrMap = new HashMap<>();
                    Map<String, Object> adrDetails = new HashMap<>();
                    adrDetails.put("adresseId", adrRs.getInt("adresse_id"));
                    adrDetails.put("aktiv", adrRs.getBoolean("aktiv"));
                    adrDetails.put("strasse", adrRs.getString("strasse"));
                    adrDetails.put("hausnummer", adrRs.getString("hausnummer"));
                    adrDetails.put("plz", adrRs.getLong("plz"));
                    adrDetails.put("ort", adrRs.getString("ort"));
                    adrDetails.put("land", adrRs.getString("land"));
                    adrMap.put("adresse", adrDetails);
                    adrMap.put("typ", adrRs.getString("typ"));
                    adressenListe.add(adrMap);
                }
                kunde.put("adressen", adressenListe);
                kundenListe.add(kunde);
            }
        }
        return kundenListe;
    }

    // =====================
    // POST NEW KUNDE
    // =====================
    @PostMapping
    public Map<String, Object> createKunde(@RequestBody Map<String, String> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "INSERT INTO kunde (email, vorname, nachname, passwort) VALUES (?, ?, ?, ?) RETURNING kunde_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, payload.get("email"));
            stmt.setString(2, payload.get("vorname"));
            stmt.setString(3, payload.get("nachname"));
            stmt.setString(4, payload.get("passwort"));
            ResultSet rs = stmt.executeQuery();
            rs.next();
            Map<String, Object> result = new HashMap<>(payload);
            result.put("kundeId", rs.getInt("kunde_id"));
            return result;
        }
    }

    // =====================
    // PUT UPDATE KUNDE
    // =====================
    @PutMapping
    public String updateKunde(@RequestParam Integer id, @RequestBody Map<String, String> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE kunde SET email=?, vorname=?, nachname=?, passwort=? WHERE kunde_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, payload.get("email"));
            stmt.setString(2, payload.get("vorname"));
            stmt.setString(3, payload.get("nachname"));
            stmt.setString(4, payload.get("passwort"));
            stmt.setInt(5, id);
            int updated = stmt.executeUpdate();
            return updated > 0 ? "Kunde updated" : "Kunde nicht gefunden";
        }
    }

    // =====================
    // DELETE KUNDE
    // =====================
    @DeleteMapping
    public String deleteKunde(@RequestParam Integer id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "DELETE FROM kunde WHERE kunde_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            int deleted = stmt.executeUpdate();
            return deleted > 0 ? "Kunde gelöscht" : "Kunde nicht gefunden";
        }
    }
}
