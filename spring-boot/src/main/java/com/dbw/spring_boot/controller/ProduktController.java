package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/produkte")
public class ProduktController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    @GetMapping
    public List<Map<String, Object>> getAllProdukte(@RequestParam(required = false) String sku) throws SQLException {
        List<Map<String, Object>> produkte = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM produkt";
            if (sku != null) sql += " WHERE sku = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            if (sku != null) stmt.setString(1, sku);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> p = new HashMap<>();
                p.put("sku", rs.getString("sku"));
                p.put("name", rs.getString("name"));
                p.put("preis", rs.getBigDecimal("preis"));
                p.put("lagerbestand", rs.getInt("lagerbestand"));
                p.put("angelegtVon", rs.getInt("angelegt_von"));
                produkte.add(p);
            }
        }
        return produkte;
    }

    @PostMapping
    public Map<String, Object> createProdukt(@RequestBody Map<String, Object> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "INSERT INTO produkt (sku, name, preis, lagerbestand, angelegt_von) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, (String) payload.get("sku"));
            stmt.setString(2, (String) payload.get("name"));
            stmt.setBigDecimal(3, new java.math.BigDecimal(payload.get("preis").toString()));
            stmt.setInt(4, (Integer) payload.get("lagerbestand"));
            stmt.setInt(5, (Integer) payload.get("angelegtVon"));
            stmt.executeUpdate();
            return payload;
        }
    }

    @DeleteMapping
    public String deleteProdukt(@RequestParam String sku) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "DELETE FROM produkt WHERE sku=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, sku);
            int deleted = stmt.executeUpdate();
            return deleted > 0 ? "Produkt gelöscht" : "Produkt nicht gefunden";
        }
    }

    @PatchMapping
    public String updateLagerbestand(@RequestParam String sku, @RequestBody Map<String, Object> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE produkt SET lagerbestand=? WHERE sku=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, (Integer) payload.get("lagerbestand"));
            stmt.setString(2, sku);
            int updated = stmt.executeUpdate();
            return updated > 0 ? "Lagerbestand aktualisiert" : "Produkt nicht gefunden";
        }
    }
}
