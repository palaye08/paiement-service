# paiement-service

Microservice de gestion des **paiements**. Il enregistre les paiements liés aux commandes et permet de les consulter. Le paiement est **simulé** : tout paiement valide passe au statut `VALIDE`.

| | |
|---|---|
| Port | `8082` |
| Base de données | PostgreSQL `paiementdb` (conteneur Docker `paiement-db`, port `5441`) |
| Stack | Spring Boot 3.5.3, Java 21, Spring Data JPA |

## Modèle `Paiement`

| Champ | Type | Description |
|---|---|---|
| `id` | Long | Identifiant généré automatiquement |
| `commandeId` | Long | Id de la commande dans commande-service (simple référence, sans clé étrangère) |
| `montant` | Double | Montant payé (obligatoire, > 0) |
| `modePaiement` | String | Ex. : `WAVE`, `ORANGE_MONEY`, `CARTE`, `ESPECES` |
| `statut` | Enum | `EN_ATTENTE`, `VALIDE`, `ECHOUE` |
| `datePaiement` | DateTime | Date du paiement |

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/paiements` | Liste tous les paiements |
| GET | `/api/paiements/{id}` | Détail d'un paiement |
| GET | `/api/paiements/commande/{commandeId}` | Paiements d'une commande |
| POST | `/api/paiements` | Enregistre un paiement |
| DELETE | `/api/paiements/{id}` | Supprime un paiement |

Exemple :
```bash
curl -X POST http://localhost:8082/api/paiements \
  -H "Content-Type: application/json" \
  -d '{"commandeId":1,"montant":10000,"modePaiement":"WAVE"}'
```

Erreurs :
- `commandeId` ou `montant` absent, ou montant ≤ 0 → **400** ;
- paiement inexistant → **404**.

## Communication avec commande-service

paiement-service est **appelé** par commande-service, et il n'appelle aucun autre service. Il est donc indépendant : il ne vérifie pas que la commande existe, il garde seulement son `commandeId`.

```
commande-service :8081  ──HTTP POST /api/paiements (JSON)──▶  paiement-service :8082
                        ◀──────── 201 + paiement (JSON) ─────
```

1. Un client appelle `POST /api/commandes/{id}/payer` sur commande-service.
2. commande-service envoie à paiement-service :
   ```json
   { "commandeId": 1, "montant": 10000.0, "modePaiement": "WAVE" }
   ```
3. paiement-service enregistre le paiement dans **sa propre base** `paiementdb` et renvoie :
   ```json
   { "id": 1, "commandeId": 1, "montant": 10000.0, "modePaiement": "WAVE",
     "statut": "VALIDE", "datePaiement": "2026-11-28T15:04:13" }
   ```
4. commande-service passe alors la commande à `PAYEE`.

Chaque service a sa propre base de données (principe *database per service*). Le lien entre un paiement et une commande passe uniquement par `commandeId`.

On peut aussi appeler paiement-service directement (Postman, ou plus tard via l'API Gateway).

## Lancer le service

```bash
# 1. Démarrer la base PostgreSQL (dans ce dossier)
docker compose up -d

# 2. Démarrer le service
mvn spring-boot:run
```

Il est conseillé de démarrer paiement-service **avant** commande-service.

> Le conteneur reprend le nom et le port de la base du `docker-compose.yml` global (projet GestionCommande). N'en lance qu'un des deux à la fois.
