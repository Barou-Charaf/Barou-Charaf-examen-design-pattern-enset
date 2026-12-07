# Gestion des expéditions — Design Patterns

Projet Java de Charaf Barou, GLSID, ENSET Mohammedia.

## Prérequis

- JDK 17
- Maven 3.9 ou supérieur

## Vérification

Depuis la racine du projet :

```bash
mvn test
```

Le modèle métier et les tarifs standard/express sont implémentés et testés avec JUnit Jupiter.
AspectJ sera intégré à l'étape des aspects.

## Organisation

- `src/main/java/ma/enset/expedition/` : futur modèle Java.
- `src/test/java/ma/enset/expedition/` : futurs tests.
- `diagrammes/` : sources UML locales, exclues des commits.
- `rapport/images/` : images du rapport local.
- `rapport/main.tex` : à créer manuellement avec le squelette fourni.

Les fichiers générés et le rapport sont exclus via le fichier `.gitignore` local,
lui-même exclu des commits. Aucun ajout à l'index ni commit n'est automatisé.

## Conception proposée (étape 2)

Le diagramme local `diagrammes/classes.puml` décrit la conception ; seuls les objets métier et Strategy sont implémentés à l'étape 3.

- Strategy : politiques standard et express interchangeables par tronçon.
- Adapter : ancien calculateur, poids arrondi au gramme et centimes convertis en DH.
- Decorator : options de suivi renforcé (+3 DH) et manutention spéciale (+7 DH).
- State : préparation, transit et livraison ; seul le premier état permet de modifier l'itinéraire.
- Observer : abonnement et désabonnement aux changements d'état réussis.
- Aspects : journalisation de toutes les méthodes du modèle et contrôle du rôle AGENT.

Hypothèses de conception : un itinéraire peut être vide pendant la préparation,
mais estimation et envoi exigent au moins un tronçon et la continuité des sites,
comparés par code. Les sites, distances et données du colis seront immuables ;
la liste des tronçons sera copiée pour empêcher les modifications externes.
Le remplacement de politique tarifaire reste distinct de la modification du parcours.

Le changement d'état est une opération interne, jamais un setter public.
Les refus ne modifient pas l'état et ne notifient pas les abonnés.
La journalisation enveloppera le contrôle d'accès afin de consigner aussi ses refus.
Dans le diagramme, sa dépendance vers Expedition représente le modèle complet,
y compris les objets métier, les tarifs, les états et les observateurs.
La politique de gestion des exceptions des abonnés reste à préciser à l'étape 5.

Avec PlantUML installé, génération de l'image depuis la racine :

```bash
plantuml -tpng diagrammes/classes.puml
cp diagrammes/classes.png rapport/images/diagramme-classes.png
```

Le diagramme et son image restent locaux et sont exclus des commits.

## Modèle et Strategy (étape 3)

Colis et Site sont des records immuables. Troncon conserve ses sites et sa distance,
mais permet de remplacer sa politique tarifaire. Expedition copie la liste reçue
et refuse un parcours discontinu sans altérer le parcours précédent.
Les valeurs non finies, les poids/distances non positifs et les données obligatoires
absentes sont refusés. Les références et noms vides sont refusés par choix de validation.
Les stratégies sont appelées avec les valeurs validées du modèle.

Pour un colis de 2 kg, Casablanca–Rabat (90 km, standard) coûte 15,20 DH ;
Rabat–Kénitra (45 km, express) coûte 19,40 DH : total 34,60 DH.
Passer le premier tronçon en express donne un total de 44,20 DH.
Les tests utilisent une tolérance de 1e-9 pour les calculs en double.

Le cycle de vie, les options, l'ancien calculateur et les aspects restent à implémenter.
