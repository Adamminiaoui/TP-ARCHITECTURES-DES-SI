# Analyse SonarQube for IDE

Date : 8 décembre 2026.

Atelier chapitres 12 et 13 : contrôle périodique de l'effectif des agences.

Analyse des 87 fichiers Java avec le moteur du plugin IntelliJ installé :
608 règles : profil Sonar way et java:S4684 (entité persistante dans une API).
Exécution hors interface IntelliJ : aucune anomalie et aucun fichier en échec.
Le rapport affiché dans IntelliJ se rafraîchit en relançant l'analyse du projet.

Première analyse : 3 remarques dans `EffectifTests.java`.
- `java:S1186` : deux méthodes vides sans commentaire explicatif.
- `java:S6213` : variable nommée `record`, identifiant restreint.

Après correction et nouvelle analyse : **0 anomalie**, 87 fichiers analysés,
608 règles actives, aucun fichier en échec.

# Impact Faible

Aucune anomalie détectée.

# Impact Moyen

Aucune anomalie détectée.

# Impact Important

Aucune anomalie détectée.
