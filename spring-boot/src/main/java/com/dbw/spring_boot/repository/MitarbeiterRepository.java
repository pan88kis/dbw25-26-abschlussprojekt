package com.dbw.spring_boot.repository;

import com.dbw.spring_boot.model.Mitarbeiter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MitarbeiterRepository {

    private final JdbcTemplate jdbcTemplate;

    public MitarbeiterRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Mitarbeiter> mapper = (rs, rowNum) -> {
        Mitarbeiter m = new Mitarbeiter();
        m.setPersonalNr(rs.getInt("personal_nr"));
        m.setPasswort(rs.getString("passwort"));
        m.setEmail(rs.getString("email"));
        m.setVorname(rs.getString("vorname"));
        m.setNachname(rs.getString("nachname"));
        return m;
    };

    // GET all
    public List<Mitarbeiter> findAll() {
        return jdbcTemplate.query(
            "SELECT personal_nr, passwort, email, vorname, nachname FROM mitarbeiter",
            mapper
        );
    }

    // GET by id
    public Mitarbeiter findById(int id) {
        return jdbcTemplate.queryForObject(
            "SELECT personal_nr, passwort, email, vorname, nachname FROM mitarbeiter WHERE personal_nr = ?",
            mapper,
            id
        );
    }

    // INSERT (sans personal_nr)
    public void save(Mitarbeiter m) {
        jdbcTemplate.update(
            "INSERT INTO mitarbeiter (email, vorname, nachname, passwort) VALUES (?, ?, ?, ?)",
            m.getEmail(),
            m.getVorname(),
            m.getNachname(),
            m.getPasswort()
        );
    }

    // DELETE
    public void deleteById(int id) {
        jdbcTemplate.update(
            "DELETE FROM mitarbeiter WHERE personal_nr = ?",
            id
        );
    }
}
