package com.gestion.paiement.service;

import com.gestion.paiement.entity.Paiement;
import com.gestion.paiement.entity.StatutPaiement;
import com.gestion.paiement.repository.PaiementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaiementService {

    private final PaiementRepository repository;

    public PaiementService(PaiementRepository repository) {
        this.repository = repository;
    }

    public List<Paiement> findAll() {
        return repository.findAll();
    }

    public Paiement findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paiement introuvable : " + id));
    }

    public List<Paiement> findByCommande(Long commandeId) {
        return repository.findByCommandeId(commandeId);
    }

    public Paiement payer(Paiement paiement) {
        if (paiement.getCommandeId() == null || paiement.getMontant() == null || paiement.getMontant() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "commandeId et montant (> 0) sont obligatoires");
        }
        paiement.setId(null);
        paiement.setDatePaiement(LocalDateTime.now());
        paiement.setStatut(StatutPaiement.VALIDE); // paiement simule
        return repository.save(paiement);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
