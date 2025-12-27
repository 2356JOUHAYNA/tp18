package com.example.tp_18.controllers;

import com.example.tp_18.entities.Compte;
import com.example.tp_18.repositories.CompteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/comptes")
@CrossOrigin(origins = "*") // 🔥 pour frontend React/Angular
public class CompteRestController {

    @Autowired
    private CompteRepository compteRepository;

    /** 🔍 Get all comptes */
    @GetMapping
    public List<Compte> getAllComptes() {
        return compteRepository.findAll();
    }

    /** 🔍 Get paginated comptes ?page=0&size=5 */
    @GetMapping("/page")
    public Page<Compte> getComptesPaged(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "5") int size) {
        return compteRepository.findAll(PageRequest.of(page, size));
    }

    /** 🔍 Get one */
    @GetMapping("/{id}")
    public ResponseEntity<Compte> getCompteById(@PathVariable String id) {
        Optional<Compte> compte = compteRepository.findById(id);
        return compte.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** ➕ Create */
    @PostMapping
    public ResponseEntity<Compte> saveCompte(@RequestBody Compte compte) {

        if (compte.getSolde() == null) {
            return ResponseEntity.badRequest().build();
        }

        if (compte.getId() == null || compte.getId().isEmpty()) {
            compte.setId(UUID.randomUUID().toString());
        }

        Compte saved = compteRepository.save(compte);
        return ResponseEntity.ok(saved);
    }

    /** ✏️ Update */
    @PutMapping("/{id}")
    public ResponseEntity<Compte> updateCompte(@PathVariable String id,
                                               @RequestBody Compte compte) {

        return compteRepository.findById(id)
                .map(existing -> {
                    existing.setSolde(compte.getSolde());
                    existing.setType(compte.getType());
                    Compte updated = compteRepository.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** 🗑 Delete */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(@PathVariable String id) {
        if (!compteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        compteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** 📊 Stats */
    @GetMapping("/stats")
    public CompteStats getStats() {
        List<Compte> comptes = compteRepository.findAll();

        int count = comptes.size();
        BigDecimal sum = comptes.stream()
                .map(c -> BigDecimal.valueOf(c.getSolde()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal average = count > 0
                ? sum.divide(BigDecimal.valueOf(count), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;

        return new CompteStats(count, sum, average);
    }

    /** DTO interne */
    public record CompteStats(int count, BigDecimal sum, BigDecimal average) {}
}
