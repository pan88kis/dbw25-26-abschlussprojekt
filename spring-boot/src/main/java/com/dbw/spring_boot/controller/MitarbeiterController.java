package com.dbw.spring_boot.controller;

import com.dbw.spring_boot.model.Mitarbeiter;
import com.dbw.spring_boot.repository.MitarbeiterRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mitarbeiter")
public class MitarbeiterController {

    private final MitarbeiterRepository repository;

    public MitarbeiterController(MitarbeiterRepository repository) {
        this.repository = repository;
    }

    // GET /mitarbeiter
    // GET /mitarbeiter?id=1
    @GetMapping
    public Object getMitarbeiter(@RequestParam(required = false) Integer id) {
        if (id == null) {
            return repository.findAll();
        }
        return repository.findById(id);
    }

    // POST /mitarbeiter
    @PostMapping
    public void createMitarbeiter(@RequestBody Mitarbeiter mitarbeiter) {
        repository.save(mitarbeiter);
    }

    // DELETE /mitarbeiter?id=1
    @DeleteMapping
    public void deleteMitarbeiter(@RequestParam Integer id) {
        repository.deleteById(id);
    }
}
