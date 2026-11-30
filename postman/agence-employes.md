# Mise a jour d'une agence et ajout d'employes

API : PUT /api/agences/{id}/employes

Le corps contient deux champs : agence (les donnees a modifier) et employes
(la liste ordonnee des nouveaux employes). Voir agence-employes-valide.json.
Ne pas fournir d'identifiant pour un nouvel employe.
Le service met a jour l'agence, appelle IEmployeService.create pour chaque
employe puis recalcule effectif avec la taille de la collection complete.

La methode publique updateAvecEmployes est @Transactional : les sauvegardes
des repositories participent toutes a la meme transaction. L'exception de
validation d'un employe remonte jusqu'a cette methode et annule l'ensemble.

## Observation avant correction

Sur l'agence de test 26, sans @Transactional :

| Appel | HTTP | Effectif en base | Employes en base |
| --- | --- | --- | --- |
| Deux employes valides | 200 | 2 | 2 |
| Deuxieme employe avec role vide | 500 | 2 | 3 |

Le nom de l'agence etait egalement modifie malgre l'erreur.
Les seules lignes temporaires de cette demonstration ont ete retirees avant
les tests definitifs.

## Verification apres correction

Dans Postman : AutoLoc-API > AGENCE > Employes - Transaction.
Selectionner local avec asiApiUrl=http://localhost:8083/api.
Executer les quatre requetes dans l'ordre :

1. Etat avant ajout : memorise le nombre d'employes.
2. Ajout deux employes valides : HTTP 200, deux insertions, effectif coherent.
3. Deuxieme employe invalide : HTTP 400 avec le message du champ employes[1].role.
4. Verification rollback : HTTP 200, nom/effectif et identifiants des employes
   identiques a l'etat avant erreur.

La requete 2 conserve son corps valide. La requete 3 est un cas negatif separe.
Chaque nouvelle execution du dossier ajoute deux employes via la requete 2.
L'agence 26 est une fixture locale dediee au TP : adapter l'id si la base change.
Les tests Java creent et nettoient leurs propres agences independantes.

```powershell
npx.cmd --yes newman run postman/agence-employes.postman_collection.json
.\mvnw.cmd '-Dtest=AgenceEmployesTests,SimulationTests,AutolocApiApplicationTests' test
```

Les anciens tests AgenceTests contenant fail() ne sont pas inclus.
createAgence reste sans assertion.

## Anciennes donnees

Apres ajout du champ int effectif, les anciennes lignes avec NULL ont ete
initialisees au nombre reel d'employes :

```sql
UPDATE agence a
SET effectif = (SELECT COUNT(*) FROM employe e WHERE e.agence_id_agence = a.id_agence)
WHERE effectif IS NULL;
```

Depuis le chapitre 10, le JSON utilise AgenceDTO et EmployeDTO avec MapStruct.
La validation @Valid refuse les employes invalides avant l'appel du service.
La transaction protege toujours les insertions en cas d'erreur dans le service.
Les relations dans les DTO utilisent des identifiants et evitent les cycles.
