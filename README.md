TP 7 : Activer le 2nd-level cache, mesurer avant/après, supprimer N+1 via JOIN FETCH et entity graph
1. Objectif du projet

L’objectif de ce projet est d’illustrer et d’analyser les performances d’Hibernate dans une application Java utilisant JPA, en étudiant :

le problème N+1

les solutions d’optimisation (JOIN FETCH et Entity Graph)

l’utilisation du cache de second niveau

l’analyse des statistiques Hibernate

La base de données utilisée est H2 en mémoire afin de faciliter les tests
-Configuration JPA:

Le fichier persistence.xml permet de configurer :

la connexion à la base H2

Hibernate

le cache de second niveau

les statistiques Hibernate
- Initialisation des données

-La classe DataInitService permet de créer des données de test :

plusieurs auteurs

plusieurs catégories
Test 1 : Problème N+1

Le problème N+1 apparaît lorsque :

1 requête récupère les auteurs
Puis N requêtes récupèrent les livres.

plusieurs livres
<img width="1920" height="1017" alt="Capture d&#39;écran 2026-03-05 133756" src="https://github.com/user-attachments/assets/33c3dd0a-8ded-436f-bf39-8df0ea64acd6" />
<img width="1920" height="1000" alt="Capture d&#39;écran 2026-03-05 133651" src="https://github.com/user-attachments/assets/0ff6d05a-d415-434e-b287-2d8b7f674e8c" />
<img width="1920" height="1005" alt="Capture d&#39;écran 2026-03-05 133604" src="https://github.com/user-attachments/assets/084214b3-0caf-45ac-830b-d45d0bd06c00" />
<img width="1920" height="992" alt="Capture d&#39;écran 2026-03-05 133522" src="https://github.com/user-attachments/assets/87aa4003-3b4c-47b5-b889-0a90f54142df" />
resultats:
Résultat

Les tests montrent que :

le problème N+1 peut fortement ralentir l'application

JOIN FETCH améliore les performances

Entity Graph optimise le chargement des relations

le cache de second niveau réduit le nombre de requêtes

les performances sont meilleures avec le cache
<img width="1920" height="992" alt="Capture d&#39;écran 2026-03-05 133352" src="https://github.com/user-attachments/assets/57760563-31f1-418d-a59d-f1ea47a1d21a" /><img width="1920" height="1009" alt="Capture d&#39;écran 2026-03-05 133147" src="https://github.com/user-attachments/assets/6e5a3da7-9500-4341-8d90-07f66c248afc" /><img width="1920" height="1009" alt="Capture d&#39;écran 2026-03-05 133147" src="https://github.com/user-attachments/assets/32756bd7-8b44-4700-9d3c-63efdf33d1ba" /><img width="1920" height="1017" alt="Capture d&#39;écran 2026-03-05 134117" src="https://github.com/user-attachments/assets/45bd5dab-c936-48e0-8004-b64742d57240" />
<img width="1920" height="1005" alt="Capture d&#39;écran 2026-03-05 133938" src="https://github.com/user-attachments/assets/ae665a15-f739-4a84-901f-13e03084b1a2" />
<img width="1920" height="996" alt="Capture d&#39;écran 2026-03-05 134040" src="https://github.com/user-attachments/assets/bf54594a-e690-4689-9c18-2bdd6fe7feda" />


