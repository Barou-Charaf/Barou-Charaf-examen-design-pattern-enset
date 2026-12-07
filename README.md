# Gestion des expéditions — Design Patterns et AOP

Projet Java de Charaf Barou, GLSID, ENSET Mohammedia.
Le système modélise des expéditions de colis, leurs itinéraires et leur tarification.
Il illustre l'application des design patterns et prévoit l'intégration de la
programmation orientée aspect (AOP) pour la journalisation et la sécurité.

## Prérequis et vérification

- JDK 17
- Maven 3.9 ou supérieur

Depuis la racine du projet :

```bash
mvn test
```

Les tests utilisent JUnit Jupiter. La dernière vérification avec
`mvn -o -B test` a exécuté 18 tests sans échec, erreur ou test ignoré.
Le mode hors ligne nécessite que les dépendances soient déjà disponibles.

## Organisation

- `src/main/java/ma/enset/expedition/` : modèle métier et patterns implémentés.
- `src/test/java/ma/enset/expedition/` : tests JUnit du modèle et des patterns.
- `pom.xml` : configuration Maven, Java 17 et dépendances de test.

## Patterns implémentés

| Pattern | Classes principales | Rôle |
| --- | --- | --- |
| Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress`, `Troncon` | Remplacer le calcul tarifaire d'un tronçon. |
| Adapter | `AdaptateurAncienTarif`, `AncienCalculateur` | Convertir kg en grammes arrondis et centimes en DH. |
| Decorator | `OptionTarifaire`, `SuiviRenforce`, `ManutentionSpeciale` | Cumuler des suppléments sur une politique existante. |

### Modèle métier et Strategy

`Colis` et `Site` sont des records immuables. `Troncon` conserve ses sites et
sa distance, mais permet de remplacer sa politique tarifaire. `Expedition`
copie la liste reçue et refuse un parcours discontinu sans altérer le précédent.
Les sites sont comparés par code. Un parcours vide est accepté pendant la
préparation, mais son estimation est refusée.

Les poids et distances doivent être finis et strictement positifs.
Les données obligatoires absentes, les références et noms vides sont refusés.
Les stratégies reçoivent les valeurs validées du modèle.

Pour un colis de 2 kg, Casablanca–Rabat (90 km, standard) coûte 15,20 DH et
Rabat–Kénitra (45 km, express) coûte 19,40 DH : total 34,60 DH.
Passer le premier tronçon en express donne un total de 44,20 DH.
Les tests utilisent une tolérance de 1e-9 pour les calculs en double.

### Adapter

`AdaptateurAncienTarif` convertit les kg en grammes avec `Math.round`, vérifie
la capacité du paramètre `int`, puis divise les centimes par `100.0`.
Un poids positif inférieur à 0,5 g est transmis comme 0 g conformément à l'arrondi.
Les exceptions du calculateur sont propagées.

L'implémentation historique n'est pas fournie. `AncienCalculateur` est un contrat
abstrait de remplacement ; le retour `long` est une hypothèse représentant des
centimes entiers. Seuls les tests fournissent une simulation retournant
1234 centimes. Elle ne représente pas un tarif réel.

### Decorator

`OptionTarifaire` enveloppe une politique. `SuiviRenforce` ajoute 3 DH et
`ManutentionSpeciale` ajoute 7 DH par tronçon. Les décorateurs fonctionnent avec
les tarifs standard, express et adapté. Deux options identiques ajoutent deux
suppléments : aucune règle de déduplication n'est imposée.

Ajout dynamique en conservant la politique et ses options existantes :

```java
troncon.changerPolitique(new SuiviRenforce(troncon.getPolitique()));
troncon.changerPolitique(new ManutentionSpeciale(troncon.getPolitique()));
```

Les 34,60 DH de l'exemple deviennent 44,60 DH si les deux options sont ajoutées
au premier tronçon seulement. Le second tronçon reste inchangé.

## Fonctionnalités prévues, non encore implémentées

- **State** : préparation, transit et livraison ; modification de l'itinéraire
  uniquement en préparation, avec refus des transitions non autorisées.
- **Observer** : abonnement et désabonnement aux changements d'état réussis.
- **AOP avec AspectJ** : journalisation des méthodes du modèle et contrôle du
  rôle AGENT pour l'envoi et la confirmation de livraison. Les refus d'accès
  devront être journalisés et ne produire aucun changement d'état.

Il n'existe pas encore de point d'entrée `main` : les comportements actuels
sont exécutés par les tests. Une démonstration console sera ajoutée lors de
l'étape du cycle de vie pour rendre visibles les transitions et notifications.
