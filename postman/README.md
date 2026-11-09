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

autoloc.rapport.console=true affiche l'entete dans la console du serveur et
retourne le total. false retourne le rapport complet. Redemarrer apres modification.
La signature de simuler reste identique.

Tests des strategies, du choix Spring et des deux rapports :

```powershell
.\mvnw.cmd '-Dtest=SimulationTests,AutolocApiApplicationTests' test
npx.cmd --yes newman run postman/simulation.postman_collection.json
```

Les anciens tests de lecture dans AgenceTests utilisent volontairement fail()
pour afficher leurs resultats : ils ne font pas partie de cette verification.
createAgence reste sans assertion.
