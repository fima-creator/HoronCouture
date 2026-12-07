# HoronCouture

Application de gestion d'un atelier de couture : **clients, mesures, commandes et paiements**.

## Lancer l'application

1. Installer Java 25 (ou plus récent).
2. Double-cliquer sur `Demarrer_HoronCouture.bat`.
3. Le navigateur s'ouvre sur <http://localhost:8080/>.

Ou, dans un terminal : `mvnw.cmd spring-boot:run` (Windows) / `./mvnw spring-boot:run` (Linux, Mac).

Les données sont gardées dans le dossier `data/` (il n'est pas envoyé sur GitHub).
**Faites régulièrement une copie de ce dossier** : c'est toute la mémoire de l'atelier.

## Ce que fait la version 2

- Une commande est liée à un **vrai client** (plus de nom écrit à la main).
- Les paiements : **reste à payer calculé automatiquement**, impossible de payer plus que le prix,
  statut de paiement (non payé, partiel, payé), modes Espèces, Orange Money, Moov Money.
- Chaque module a maintenant **Modifier** et **Supprimer** (avec des protections : on ne supprime pas
  un client ou une commande qui a un historique).
- **Fiche client** : mesures, commandes et argent restant dû, sur une seule page.
- Recherche de clients par nom ou par téléphone.
- Statut des commandes (en attente, en cours, terminée, livrée, annulée) et alerte « En retard ».
- Montants en FCFA (nombres entiers), dates en vraies dates.
- Pages d'erreur claires.

## Tester

```
mvnw.cmd test
```

Les tests utilisent une base en mémoire : ils ne touchent pas à vos vraies données.

## Organisation du code

| Dossier | Rôle |
|---|---|
| `model` | Les objets de l'atelier : Client, Mesure, Commande, Paiement |
| `repository` | Lecture et écriture dans la base |
| `service` | **Les règles de l'atelier** (calculs d'argent, contrôles) |
| `controller` | Reçoit les clics et choisit la page |
| `util` | Écriture des montants et des dates |
| `resources/templates` | Les pages HTML |

## Prochaines versions

- V3 : connexion (patron / agents), prix cachés aux agents, tableau de bord.
- V4 : suivi de production, essayages, reçus à imprimer.
- V5 : dettes, stock, dépenses, rapports.
