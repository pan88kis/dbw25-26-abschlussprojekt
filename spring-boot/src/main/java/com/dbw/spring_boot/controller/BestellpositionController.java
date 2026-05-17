package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/bestellpositionen")
public class BestellpositionController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    @GetMapping
    public List<Map<String, Object>> getAll(@RequestParam(required = false) Integer id) throws SQLException {
        List<Map<String, Object>> positions = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM bestellposition";
            if (id != null) sql += " WHERE position_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            if (id != null) stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> pos = new HashMap<>();
                pos.put("positionsId", rs.getInt("position_id"));
                pos.put("bestellungId", rs.getInt("bestellung_id"));
                pos.put("produktSku", rs.getString("sku"));
                pos.put("menge", rs.getInt("menge"));

                // Gesamtpreis
                PreparedStatement priceStmt = conn.prepareStatement("SELECT preis FROM produkt WHERE sku=?");
                priceStmt.setString(1, rs.getString("sku"));
                ResultSet priceRs = priceStmt.executeQuery();
                priceRs.next();
                double preis = priceRs.getBigDecimal("preis").doubleValue();
                pos.put("gesamtpreis", preis * rs.getInt("menge"));

                positions.add(pos);
            }
        }
        return positions;
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "INSERT INTO bestellposition (bestellung_id, sku, menge) VALUES (?, ?, ?) RETURNING position_id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, (Integer) payload.get("bestellungId"));
            stmt.setString(2, (String) payload.get("sku"));
            stmt.setInt(3, (Integer) payload.get("menge"));
            ResultSet rs = stmt.executeQuery();
            rs.next();
            payload.put("positionsId", rs.getInt("position_id"));
            return payload;
        }
    }

    @DeleteMapping
    public String delete(@RequestParam Integer id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "DELETE FROM bestellposition WHERE position_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            int deleted = stmt.executeUpdate();
            return deleted > 0 ? "Bestellposition gelöscht" : "Nicht gefunden";
        }
    }
}
