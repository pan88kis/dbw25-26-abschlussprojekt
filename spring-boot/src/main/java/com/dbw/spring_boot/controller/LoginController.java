package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/login")
public class LoginController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    // =====================
    // LOGIN MITARBEITER
    // =====================
    @PostMapping("/mitarbeiter")
    public Map<String, Object> loginMitarbeiter(@RequestBody Map<String, String> payload) throws SQLException {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM mitarbeiter WHERE personal_nr=? AND passwort=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(payload.get("personalNr")));
            stmt.setString(2, payload.get("passwort"));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                response.put("personalNr", rs.getInt("personal_nr"));
                response.put("passwort", null); // Passwort nicht zurückgeben
                response.put("email", rs.getString("email"));
                response.put("vorname", rs.getString("vorname"));
                response.put("nachname", rs.getString("nachname"));
            } else {
                // Login fehlgeschlagen
                response.put("personalNr", null);
                response.put("passwort", null);
                response.put("email", null);
                response.put("vorname", null);
                response.put("nachname", null);
            }
        }
        return response;
    }

    // =====================
    // LOGIN KUNDE
    // =====================
    @PostMapping("/kunde")
    public Map<String, Object> loginKunde(@RequestBody Map<String, String> payload) throws SQLException {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM kunde WHERE email=? AND passwort=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, payload.get("email"));
            stmt.setString(2, payload.get("passwort"));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                response.put("kundeId", rs.getInt("kunde_id"));
                response.put("email", rs.getString("email"));
                response.put("vorname", rs.getString("vorname"));
                response.put("nachname", rs.getString("nachname"));
                response.put("passwort", null); // Passwort nicht zurückgeben
                response.put("adressen", new ArrayList<>()); // Adressen leer, kann optional geladen werden
            } else {
                // Login fehlgeschlagen
                response.put("kundeId", null);
                response.put("email", null);
                response.put("vorname", null);
                response.put("nachname", null);
                response.put("passwort", null);
                response.put("adressen", new ArrayList<>());
            }
        }
        return response;
    }
}
