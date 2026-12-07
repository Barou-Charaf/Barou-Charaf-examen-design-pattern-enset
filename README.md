# Gestion des expéditions — Design Patterns et AOP

Projet Java de Charaf Barou, GLSID, ENSET Mohammedia.
Le système modélise des expéditions de colis, leurs itinéraires et leur tarification.
Il illustre les design patterns et la programmation orientée aspect (AOP)
pour la journalisation et le contrôle des opérations sensibles.

## Prérequis et vérification

- JDK 17
- Maven 3.9 ou supérieur

Depuis la racine du projet :

```bash
mvn test
```

Les tests utilisent JUnit Jupiter. La dernière vérification avec
`mvn -o -B test` a exécuté 32 tests sans échec, erreur ou test ignoré.
Le mode hors ligne nécessite que les dépendances soient déjà disponibles.

## Organisation

- `src/main/java/ma/enset/expedition/` : modèle métier et patterns implémentés.
- `src/test/java/ma/enset/expedition/` : tests JUnit du modèle et des patterns.
- `pom.xml` : configuration Maven, Java 17, AspectJ et JUnit.
- `src/main/resources/META-INF/aop.xml` : déclaration des aspects et du périmètre de tissage.
- `run-demo.sh` : lancement de la démonstration avec l’agent AspectJ.
- `src/main/java/ma/enset/expedition/gui/` : interface JavaFX.
- `run-javafx.sh` : lancement graphique avec AspectJ.

## Patterns implémentés

| Pattern | Classes principales | Rôle |
| --- | --- | --- |
| Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress`, `Troncon` | Remplacer le calcul tarifaire d'un tronçon. |
| Adapter | `AdaptateurAncienTarif`, `AncienCalculateur` | Convertir kg en grammes arrondis et centimes en DH. |
| State | `EtatExpedition`, `Preparation`, `EnTransit`, `Livree`, `Expedition` | Encadrer les transitions et la modification du parcours. |
| Observer | `Abonne`, `TableauDeBord`, `InformationClient`, `Expedition` | Notifier les composants abonnés après une transition. |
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

## State et Observer

L'expédition commence en Préparation. `expedier()` délègue à l'état courant :
Preparation exige un itinéraire valide, puis passe en En transit.
`confirmerLivraison()` n'est autorisé qu'en transit et passe à Livrée.
Les autres opérations sont refusées sans changement d'état ni notification.
Seul Preparation autorise la modification de l'itinéraire.

Expedition notifie les abonnés après chaque transition réussie. L'inscription
répétée du même abonné ne crée pas de doublon. Les modifications d'abonnement
pendant une notification s'appliquent aux notifications suivantes.
Par choix de conception, une exception RuntimeException d'un abonné est signalée
et isolée : les autres abonnés sont informés et la transition reste acquise.
Une transition depuis un callback de notification est refusée pour éviter
les changements d'état imbriqués. Le modèle est conçu pour un usage séquentiel.
Les observateurs concrets affichent en console ; aucun message externe n'est envoyé.

## Démonstration console

```bash
mvn compile
./run-demo.sh patterns
```

Le programme montre l'état initial, les refus d'envoi sans itinéraire et de
livraison prématurée, puis une estimation de 34,60 DH. L'envoi notifie les deux
observateurs. La modification en transit et le second envoi sont refusés.
Après désabonnement de l'information client, la livraison ne notifie que le
tableau de bord. Une seconde livraison est refusée et l'état final reste Livrée.

## AOP : journalisation et sécurité

`JournalisationAspect` intercepte l'exécution des méthodes du modèle, y compris
les méthodes privées et les appels internes. Il affiche le nom de la méthode
et SUCCÈS ou EXCEPTION, puis conserve le résultat ou propage l'exception.
Les points d'entrée de démonstration, l'interface graphique, les tests et
l'infrastructure AOP sont exclus du pointcut du modèle.
Les constructeurs ne sont pas des méthodes et ne font pas partie du pointcut.

`SecuriteAspect` vérifie le rôle AGENT avant `Expedition.expedier()` et
`Expedition.confirmerLivraison()`. Un rôle absent ou VISITEUR provoque une
SecurityException avant toute transition ou notification. `@DeclarePrecedence`
place la journalisation autour de la sécurité pour consigner aussi ces refus.

`ContexteUtilisateur` utilise un ThreadLocal nettoyé après la démonstration et
chaque test concerné. Il simule un rôle pour l'exercice : ce n'est pas un
système d'authentification et il n'est pas propagé automatiquement aux autres threads.

Le tissage s'effectue au chargement avec l'agent AspectJ 1.9.22.1. Maven Surefire
active cet agent pour les tests. En exécution normale, utiliser le script fourni :
une JVM lancée sans agent n'applique pas les aspects.

```bash
mvn test
./run-demo.sh aop
```

Le scénario AOP montre les refus du VISITEUR, les transitions autorisées pour
AGENT et une exception métier lors d'une seconde confirmation de livraison.
Pour une sortie ciblée et lisible, après avoir vérifié la sortie complète :

```bash
./run-demo.sh aop | grep -E '^\[Démo\]|^\[Refus\]|^\[AOP\] Expedition\.(expedier|confirmerLivraison)'
```

Le script utilise par défaut le dépôt Maven de l'utilisateur. Si son emplacement
est personnalisé, fournir `MAVEN_REPO=/chemin/du/depot ./run-demo.sh aop`.

## Saisie interactive

Après `mvn test`, lancer `./run-demo.sh` sans argument : Main demande la référence,
le poids, les sites de départ et d'arrivée, la distance et le tarif. Cette démonstration
utilise un seul tronçon, un dépôt de départ et un point relais d'arrivée ; le texte
saisi pour chaque site sert de code et de nom. Les nombres acceptent point ou virgule.
Une saisie invalide permet de recommencer ; la fin de saisie termine le programme.

Le rôle initial est VISITEUR. Le menu permet de changer le rôle simulé, d'expédier
et de confirmer la livraison. Les journaux AspectJ affichent le succès ou l'exception
et le menu montre l'état après l'opération. Sans aspect de sécurité actif, ce mode
s'arrête avant de proposer les opérations. Il ne s'agit pas d'une authentification.

Exemple : C-001, 2, Casablanca, Rabat, 90, STANDARD. Choisir 2 pour observer
le refus VISITEUR, puis 1 et AGENT, puis 2 pour expédier. Repasser en VISITEUR
et choisir 3 pour observer un refus de livraison, puis AGENT et 3 pour réussir.

## Améliorations proposées — question 5

Ces propositions ne sont pas encore implémentées. Elles complètent les cinq
patterns existants sans modifier les règles métier ni remplacer les aspects.

### Facade : simplifier l'accès depuis les interfaces

Le point d'entrée construit actuellement le colis, les sites, les tronçons et
les politiques, puis appelle directement Expedition. Une `FacadeExpedition`
pourrait exposer `preparer(...)`, `estimer(...)`, `expedier(...)` et
`confirmerLivraison(...)` pour partager cette orchestration entre console et JavaFX.
La façade manipulerait les objets existants ; elle déléguerait les validations
et les transitions au modèle, sans recopier les règles tarifaires ou d'état.

Bénéfice : les contrôleurs graphiques dépendraient d'une API applicative réduite.
Coût : une couche supplémentaire, utile surtout si plusieurs interfaces partagent
ces opérations. La façade resterait facultative pour une interface très simple.
Les appels sensibles aboutiraient toujours aux méthodes d'Expedition couvertes
par SecuriteAspect, avec l'agent AspectJ actif.

### Command : représenter les actions utilisateur

Une interface `CommandeExpedition` avec `executer()` pourrait être implémentée
par `ExpedierCommande` et `ConfirmerLivraisonCommande`. Chaque commande conserverait
l'expédition cible et déléguerait l'action à sa méthode publique, éventuellement
via la façade. Les boutons et menus deviendraient les déclencheurs des commandes.

Bénéfice : réutiliser les mêmes actions entre plusieurs commandes d'interface
et, si le besoin apparaît, conserver un historique des résultats d'exécution.
Coût : des classes supplémentaires ; pour seulement deux boutons sans historique,
les appels directs à la façade restent suffisants.

La sécurité et l'état seraient contrôlés au moment de chaque exécution, jamais
seulement à la création de la commande. Aucune commande ne modifierait l'état
par un setter. Le pattern Command n'implique pas une annulation : une expédition
déjà envoyée ou livrée ne serait pas remise en préparation. Aucun rejeu automatique
ni exécution asynchrone n'est proposé ; le contexte de rôle actuel est lié au thread.

### Ordre et critères de validation proposés

Priorité à Facade si l'orchestration est partagée entre console et JavaFX.
Command ne serait ajouté que pour des actions réutilisées ou un besoin d'historique.
Ces évolutions n'exigent ni base de données ni nouveau tarif.

En cas d'implémentation, vérifier les coûts inchangés, les refus VISITEUR sans
mutation ni notification, les transitions AGENT et le refus d'exécuter deux fois
une commande devenue incompatible avec l'état courant. Ces vérifications sont
proposées ; aucun test de Facade ou Command n'a été exécuté à ce stade.

## Interface JavaFX — question 6

L'interface est implémentée avec JavaFX 17.0.10, compatible avec Java 17.
Le script fourni cible Linux x86_64, l'environnement de ce projet.

```bash
mvn test
./run-javafx.sh
```

Le script active AspectJ et les modules JavaFX. Si le dépôt Maven est personnalisé,
utiliser `MAVEN_REPO=/chemin/du/depot ./run-javafx.sh`. Une session graphique est
nécessaire. L'application refuse de démarrer si le contrôle AOP n'est pas actif.

### Utilisation

1. Saisir la référence et le poids puis cliquer sur « Créer / nouvelle expédition ».
2. Renseigner les codes, noms et types des sites, la distance et le tarif.
   Cocher les options souhaitées puis ajouter le tronçon.
3. Pour le tronçon suivant, le départ reprend l'arrivée précédente ; renseigner
   sa nouvelle arrivée. Le modèle vérifie la continuité des codes.
4. Sélectionner une ligne pour retirer un tronçon ou appliquer le tarif et les
   options choisis. Appliquer remplace la composition tarifaire de cette ligne.
5. Choisir VISITEUR puis « Expédier » pour constater le refus AOP sans mutation.
   Choisir AGENT pour expédier et confirmer la livraison.

Le tableau présente l'itinéraire ordonné ; le coût et l'état sont actualisés après
les actions. La vue s'abonne aux notifications de l'expédition (Observer). La case
« Recevoir les notifications Observer » permet de s'abonner et de se désabonner.
La modification du parcours et des options dans la vue est désactivée après départ.
Les boutons d'envoi et de livraison restent accessibles afin de démontrer les
refus réels de State et de l'aspect, sans remplacer leurs contrôles par ceux de la vue.

Le journal graphique montre par défaut les appels sensibles, leurs résultats et
les notifications. « Tous les appels AOP » affiche aussi les prochains appels
détaillés. La console reçoit toujours le journal complet. La vue ne journalise pas
ses propres méthodes afin d'éviter les boucles de journalisation.

### Périmètre et limites

Une seule expédition active est conservée en mémoire. Créer une nouvelle expédition
remplace celle affichée. Il n'y a ni persistance ni authentification : le rôle est
simulé. Le tarif historique n'est pas proposé dans la vue car son implémentation
réelle n'est pas fournie ; Adapter reste couvert par les tests.
Facade et Command demeurent des propositions : la vue appelle directement le modèle.
Les actions restent sur le thread JavaFX, où le contexte de rôle est établi ;
aucun traitement asynchrone métier n'est ajouté.

### Vérification graphique

`JavaFxSmokeCheck` est un contrôle graphique explicite, distinct des tests JUnit.
Il nécessite un affichage et exerce les champs et boutons de la fenêtre : poids
invalide, création, coût, options, rupture de parcours, refus VISITEUR, transitions
AGENT, verrouillage de l'éditeur et désabonnement des notifications.

Pour lancer ce contrôle après compilation des tests :

```bash
./run-javafx.sh --check
```

La fenêtre de contrôle s'ouvre puis se ferme automatiquement.

Vérifications réalisées : 32 tests JUnit réussis, compilation de l'interface réussie,
contrôle graphique `./run-javafx.sh --check` réussi et rendu des fenêtres inspecté.
Le contrôle graphique est distinct des 32 tests JUnit.
