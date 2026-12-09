# REPONSES — SpamGuard, partie finale

Tatsinkam kako (IR), Essamba Voundi (RC)

## Partie A

Les routes du serveur `https://spamguard.sikapal.org` :

- `GET /api/sante`, sans corps : 200, `{"statut":"ok"}`.
- `GET /api/modele`, sans corps : 200, `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}`.
- `POST /api/analyser` avec `{"texte":"WINNER!! You have won a cash prize. Call 09061701461 now to claim."}` : 200, `{"spam":true,"label":"spam","probabilite_spam":1.0}`.
- `POST /api/analyser` avec `{"texte":""}` : 422, `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}`.

Ces appels sont décrits dans `network/ApiService.java`. La réponse de `/api/analyser` correspond à `model/ReponseAnalyse.java`.

## Partie B

1. La ligne modifiée est la constante `BASE_URL` de `network/RetrofitClient.java`, qui vaut `"https://spamguard.sikapal.org/"`.
2. Nous avons retiré `android:usesCleartextTraffic="true"` du Manifest et supprimé `res/xml/network_security_config.xml`. La permission `INTERNET` reste.
3. Sans le `/` final, Retrofit lève une `IllegalArgumentException` à la création du client : `baseUrl must end in /: https://spamguard.sikapal.org`. L'application plante alors sans appeler le serveur.

## Partie C

Pour `/api/sante`, nous avons ajouté le champ `statut` et son getter dans `model/EtatServeur.java`, la méthode `@GET("api/sante") Call<EtatServeur> verifierSante()` dans `ApiService`, la méthode `verifierServeur(...)` dans `AnalyseRepository`, le `LiveData` `etatServeurLiveData` et la méthode `verifierServeur()` dans `AnalyseViewModel`, et la Chip `chipServeur` dans `MainActivity`, placée dans l'en-tête. L'Activity ne fait aucun appel Retrofit : elle observe le `LiveData` et met à jour la pastille dans `onResume()` et au clic.

La pastille affiche « Vérification… » avec `on_primary_20` pendant le chargement, « Serveur en ligne » avec `safe` si le statut vaut `ok`, et « Serveur hors ligne » avec `danger` sinon.

## Partie D

`AnalyseRepository.onFailure` renvoie `NomDeLException : message` et écrit la même ligne dans le Logcat avec `Log.e`, tag `AnalyseRepository`.

1. Mode avion : `onFailure`, `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname`.
2. Faute dans le nom de domaine : `onFailure`, `UnknownHostException : Unable to resolve host "spamguard.sikapa.org": No address associated with hostname`.
3. URL en `http://` : `onFailure`, `UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy`.
4. Chemin `api/sant` : `onResponse`, `Erreur 404`, car le corps `{"detail":"Not Found"}` n'a pas de clé `message`.
5. Texte fait d'espaces : `onResponse`, `Le texte doit contenir entre 1 et 1000 caractères.` avec le code 422.

Les cas 4 et 5 ont été vérifiés sur le serveur. Les cas 1 à 3 viennent du code et doivent être confirmés sur téléphone.

## Questions de compréhension

**1. Une seule ligne Java a changé pour passer à l'API hébergée. Pourquoi le reste du code n'a-t-il pas changé ?**

L'adresse du serveur n'est écrite qu'à un seul endroit, `BASE_URL`. Les routes et le format JSON restent les mêmes, donc `ApiService`, les modèles, le Repository, le ViewModel et les écrans reçoivent les mêmes données. Les couches hautes passent par `ApiService` et ne connaissent pas l'adresse du serveur.

**2. Pourquoi 10.0.2.2 fonctionnait-il dans l'émulateur et pas sur un vrai téléphone ?**

`10.0.2.2` est une adresse de l'émulateur qui pointe vers la machine hôte, donc vers le serveur local. Sur un téléphone, cette adresse appartient au réseau local et rien n'écoute sur le port 8000.

**3. Quelle est la différence entre `onFailure` et une réponse 404 ou 422 dans `onResponse` ?**

`onFailure` signifie qu'aucune réponse HTTP n'est arrivée : réseau absent, nom introuvable, délai dépassé, TLS refusé ou HTTP en clair bloqué. `onResponse` signifie que le serveur a répondu ; un code 404 ou 422 indique un rejet métier, expliqué dans le corps de la réponse.

**4. Pourquoi `network_security_config.xml` n'est-il plus nécessaire ?**

Ce fichier autorisait le HTTP en clair vers le PC local. Le serveur hébergé utilise HTTPS avec un certificat valide, qu'Android accepte par défaut. Le fichier et l'attribut `usesCleartextTraffic` sont donc inutiles.
