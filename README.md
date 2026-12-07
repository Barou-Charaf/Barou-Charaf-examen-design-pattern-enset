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

La structure est initialisée ; aucun modèle métier ni test n'est encore implémenté.
JUnit Jupiter est configuré pour les étapes suivantes. AspectJ sera intégré à l'étape des aspects.

## Organisation

- `src/main/java/ma/enset/expedition/` : futur modèle Java.
- `src/test/java/ma/enset/expedition/` : futurs tests.
- `diagrammes/` : sources UML locales, exclues des commits.
- `rapport/images/` : images du rapport local.
- `rapport/main.tex` : à créer manuellement avec le squelette fourni.

Les fichiers générés et le rapport sont exclus via le fichier `.gitignore` local,
lui-même exclu des commits. Aucun ajout à l'index ni commit n'est automatisé.
