package com.gestion.paiement.controller;

import com.gestion.paiement.entity.Paiement;
import com.gestion.paiement.service.PaiementService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService service;

    public PaiementController(PaiementService service) {
        this.service = service;
    }

    @GetMapping
    public List<Paiement> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Paiement findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/commande/{commandeId}")
    public List<Paiement> findByCommande(@PathVariable Long commandeId) {
        return service.findByCommande(commandeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Paiement payer(@RequestBody Paiement paiement) {
        return service.payer(paiement);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
