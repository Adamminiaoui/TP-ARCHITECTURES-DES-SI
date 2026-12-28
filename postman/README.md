# Atelier chapitre 11 : Keywords et JPQL

Dans Postman : **AutoLoc-API > Keywords & JPQL**, environnement **local**.
Variable `asiApiUrl` : `http://localhost:8083/api`.
Lancer les 18 requetes dans l'ordre. Les premieres requetes recuperent les
donnees necessaires pour les suivantes. La requete 16 supprime le vehicule
cree par defaut ; la requete 18 verifie sa suppression.

```powershell
postman collection run postman/keywords-jpql.postman_collection.json
```

Verification du 8 decembre 2026 : **18 requetes et 43 assertions reussies** sur
MySQL local. Les recherches par nom couvrent 200, 404 et 409. Les tests Java
du chapitre sont dans `KeywordsJpqlTests` et annulent leurs insertions.

# Atelier chapitre 10 : DTO et validations

Dans Postman : **AutoLoc-API > DTO & Validators**, environnement **local**.
Variable `asiApiUrl` : `http://localhost:8083/api`.
Executer les 14 requetes dans l'ordre : **31 assertions passent**.

- Liste des agences : JSON DTO, HTTP 200, relations sans cycle.
- Creation et modification du vehicule valides : HTTP 200.
- Donnees invalides : HTTP 400, champs et messages dans `message`.
- Apres une modification invalide : les donnees sont inchangees.
- Le vehicule temporaire est supprime par les deux dernieres requetes.

Les neuf DTO sont dans `web.dto` et le mapper MapStruct dans `web.mapper`.
Les controles sont actives sur les API existantes des agences, vehicules et
equipements, ainsi que les employes imbriques. Les autres DTO sont prets
pour leurs futurs controleurs. Le paiement reste en lecture seule.

```powershell
.\mvnw.cmd clean install
postman collection run postman/dto-validators.postman_collection.json
```

Verification du 30 novembre 2026 : 11 tests Java reussis, 7 anciens tests
desactives ; 31 assertions DTO et 9 assertions de simulation reussies.
L'analyse Java du moteur SonarQube installe dans IntelliJ ne signale aucune
anomalie : voir `SonarQubeAnalyze.md`.

# Simulation des agences

Demarrer MySQL dans XAMPP, puis une seule instance de AutolocApiApplication.
Port : 8083. Si l'application tourne deja, l'arreter avant de la relancer.

Dans Postman : AutoLoc-API > AGENCE > Simulation, environnement local.
Variable asiApiUrl : http://localhost:8083/api

Les trois requetes utilisent l'agence 2, ses vehicules a 100 et 80 par jour,
et nbJours=30 :

| Offre | Total attendu |
| --- | ---: |
| STANDARD | 5400 |
| WEEKEND | 4320 |
| LONGUE_DUREE | 3937.5 |

La remise supplementaire de 5 % s'applique par vehicule si son total,
apres la remise de 25 %, depasse strictement 2000.
Si les tarifs ou les vehicules de l'agence 2 changent, adapter les assertions.

`@ReportBehavior(type = ReportType.HYBRID)` sur `simuler` affiche l'entete
dans la console et retourne le total. `STRING` retourne le rapport complet,
`LOGGER` ecrit tout dans la console. Redemarrer apres modification.
La signature de simuler reste identique.

Tests des strategies, du choix Spring et du rapport hybride :

```powershell
.\mvnw.cmd '-Dtest=SimulationTests,AutolocApiApplicationTests' test
npx.cmd --yes newman run postman/simulation.postman_collection.json
```

Les anciens tests AgenceTests sont desactives.
createAgence reste sans assertion.
