package com.dbw.spring_boot.controller;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/bestellungen")
public class BestellungController {

    private final String url = "jdbc:postgresql://localhost:5432/abschlussprojekt";
    private final String user = "lordoftherows";
    private final String password = "rows123";

    @GetMapping
    public List<Map<String, Object>> getAll(@RequestParam(required = false) Integer id) {
        List<Map<String, Object>> result = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql;
            if (id != null) {
                sql = "SELECT b.bestellung_id, b.kunde_id, b.mitarbeiterzuweis, b.datum, b.status, " +
                        "bp.position_id, bp.sku AS produkt_sku, bp.menge, " +
                        "p.name AS produkt_name, p.preis AS produkt_preis, p.lagerbestand, p.angelegt_von " +
                        "FROM bestellung b " +
                        "LEFT JOIN bestellposition bp ON b.bestellung_id = bp.bestellung_id " +
                        "LEFT JOIN produkt p ON bp.sku = p.sku " +
                        "WHERE b.bestellung_id = ?";
            } else {
                sql = "SELECT b.bestellung_id, b.kunde_id, b.mitarbeiterzuweis, b.datum, b.status, " +
                        "bp.position_id, bp.sku AS produkt_sku, bp.menge, " +
                        "p.name AS produkt_name, p.preis AS produkt_preis, p.lagerbestand, p.angelegt_von " +
                        "FROM bestellung b " +
                        "LEFT JOIN bestellposition bp ON b.bestellung_id = bp.bestellung_id " +
                        "LEFT JOIN produkt p ON bp.sku = p.sku " +
                        "ORDER BY b.bestellung_id";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            if (id != null) ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            Map<Integer, Map<String, Object>> bestellungenMap = new LinkedHashMap<>();

            while (rs.next()) {
                int bestellungId = rs.getInt("bestellung_id");

                Map<String, Object> bestellung = bestellungenMap.get(bestellungId);
                if (bestellung == null) {
                    bestellung = new HashMap<>();
                    bestellung.put("bestellungId", bestellungId);
                    bestellung.put("kundeId", rs.getInt("kunde_id"));
                    bestellung.put("personalNr", rs.getInt("mitarbeiterzuweis"));
                    bestellung.put("datum", rs.getTimestamp("datum").toInstant().toString());
                    bestellung.put("status", rs.getString("status"));
                    bestellung.put("positionen", new ArrayList<Map<String, Object>>());
                    bestellungenMap.put(bestellungId, bestellung);
                }

                int positionId = rs.getInt("position_id");
                if (positionId != 0) {
                    Map<String, Object> position = new HashMap<>();
                    position.put("positionsId", positionId);
                    position.put("bestellungId", bestellungId);

                    Map<String, Object> produkt = new HashMap<>();
                    produkt.put("sku", rs.getString("produkt_sku"));
                    produkt.put("name", rs.getString("produkt_name"));
                    BigDecimal preis = rs.getBigDecimal("produkt_preis");
                    produkt.put("preis", preis);
                    produkt.put("lagerbestand", rs.getInt("lagerbestand"));
                    produkt.put("angelegtVon", rs.getInt("angelegt_von"));

                    position.put("produkt", produkt);

                    int menge = rs.getInt("menge");
                    position.put("menge", menge);
                    position.put("gesamtpreis", preis.multiply(BigDecimal.valueOf(menge)));

                    ((List<Map<String, Object>>) bestellung.get("positionen")).add(position);
                }
            }

            result.addAll(bestellungenMap.values());

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Fehler beim Abrufen der Bestellungen: " + e.getMessage());
        }

        return result;
    }
}
