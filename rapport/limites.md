# 4. Limites

Chaymae (CH), 23/12/2026.

## Limites de l'expérience

- **Documents refaits.** Les documents de B ont d'abord été écrits avec FCC (modèle aléatoire d'openrouter), puis retirés et refaits avec Claude Sonnet 5.5 (`validations.md`, 19/12). L'équipe connaissait donc déjà le contenu lors de la deuxième rédaction, ce qui avantage B.
- **2 pilotes sur 4.** Seules Asmae et Hasnae ont piloté l'agent ; Ikram et Chaymae ont validé. Les durées et le nombre de messages dépendent beaucoup de la pilote (de 25 min à 2 h 22 par sprint).
- **2 exécutions A seulement.** Avec deux exécutions du même prompt, on voit un écart (A-HA : 1 bug et 1 code smell, A-AS : aucun) mais on ne peut pas mesurer la variabilité de l'approche A.
- **Une semaine.** Le projet a été fait du 18 au 23/12 : pas de mesure de maintenance sur la durée, une seule demande de changement.
- **Un seul modèle.** Toutes les générations utilisent Claude Sonnet 5.5 (effort Medium). Les résultats ne disent rien des autres modèles ou assistants.
- **Recette écrite par l'équipe de B.** Les 21 scénarios et les 3 scénarios R-CH ont été écrits par l'équipe qui a aussi construit B ; ils peuvent suivre sans le vouloir les choix de B (libellés, messages). L'échec de R-CH-03 sur A porte justement sur le texte exact d'un message.

## Limites de la mesure

- **Sonar : périmètres différents.** Tout le code pour A, nouveau code de chaque PR pour B (voir la note 2 de la grille).
- **Sonar : pages non analysées.** Les templates Thymeleaf ne sont pas analysés dans les trois versions (XSS non vérifié).
- **Recette sans tous les rôles bloquants.** 100 % de réussite partout sur les 21 scénarios : la recette ne départage pas A et B ; seuls le changement (R-CH-03) et la qualité interne les distinguent.
- **Compteurs d'usage incomplets.** Les requêtes d'Asmae sont souvent « non mesuré » ; les pourcentages `/usage` incluent parfois le chat Claude et la promotion « 2x » du 22/12 les rend non comparables aux jours précédents (`AI_LOG.md`).
- **Temps humain non compté.** Les heures de la grille sont celles des séances avec l'agent ; le temps de validation et de relecture n'est pas mesuré.
- **Poste non « propre ».** L'essai de démarrage a été fait sur un poste avec JDK 21, cache Maven et réglage TLS de l'antivirus (`rapport/essai-demarrage.md`).