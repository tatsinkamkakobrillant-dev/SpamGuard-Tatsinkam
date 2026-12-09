# SpamGuard

SpamGuard est un projet de détection de SMS indésirables et frauduleux. Un modèle de Machine Learning estime si un SMS est `ham` (message normal) ou `spam`. Une API FastAPI expose le modèle et une application Android est prévue pour envoyer les SMS à analyser et afficher le résultat.

## Auteurs

- **Tatsinkam kako - IR**

## Organisation du dépôt

```text
SpamGuard/
├── android/                    # Application Android en Java
├── api/
│   └── main.py                 # API FastAPI
├── ml/
│   ├── data/SMSSpamCollection  # Dataset SMS
│   ├── modele/                 # Modèle entraîné et métriques
│   └── train.py                # Entraînement et évaluation
├── requirements.txt            # Dépendances Python
└── README.md
```

## Dataset

Le projet utilise **SMS Spam Collection**, un jeu de 5 574 SMS en anglais étiquetés `ham` (normal) ou `spam` (indésirable/frauduleux). Les classes sont déséquilibrées : environ **86,6 % de ham** et **13,4 % de spam**.

Source : Almeida, T. & Hidalgo, J. (2011), SMS Spam Collection, UCI Machine Learning Repository. [https://doi.org/10.24432/C5CC84](https://doi.org/10.24432/C5CC84)

## Entraîner et évaluer les modèles

Depuis la racine du dépôt, dans PowerShell sous Windows :

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe ml\train.py
```

Le script lit `ml/data/SMSSpamCollection`, sépare les données en **80 % pour l’entraînement** (4 459 SMS) et **20 % pour le test** (1 115 SMS), avec `random_state=42` et une stratification pour conserver la proportion des classes.

Les deux modèles utilisent une représentation **TF-IDF** des mots et groupes de mots (unigrammes et bigrammes). Le script compare :

- **Naive Bayes multinomial**, avec `alpha=0.1` ;
- **Régression logistique**, avec `max_iter=1000` et `class_weight="balanced"` pour tenir compte du déséquilibre ham/spam.

Le modèle retenu est celui qui a le meilleur **F1-score pour la classe spam**. Le modèle retenu et ses métriques sont écrits dans `ml/modele/spam_model.joblib` et `ml/modele/metrics.json`.

### Résultats obtenus

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 0.9874 | 0.9927 | 0.9128 | 0.9510 |
| Régression logistique équilibrée | 0.9830 | 0.9390 | 0.9330 | 0.9360 |

**Naive Bayes est retenu**, car son F1-score spam (0.9510) est supérieur à celui de la régression logistique (0.9360). La précision mesure la fiabilité des SMS prédits comme spam ; le rappel mesure la part des spams réellement détectés ; le F1-score combine précision et rappel.

### Matrice de confusion de Naive Bayes

La matrice est calculée sur les 1 115 SMS de test. Les lignes représentent la classe réelle et les colonnes la classe prédite :

| Réalité \\ Prédiction | Prédit ham | Prédit spam |
|---|---:|---:|
| Vrai ham | 965 (VN) | 1 (FP) |
| Vrai spam | 13 (FN) | 136 (VP) |

- **VN — vrais négatifs : 965** SMS normaux reconnus comme `ham` ;
- **FP — faux positifs : 1** SMS normal signalé à tort comme spam ;
- **FN — faux négatifs : 13** spams classés comme normaux, donc non détectés ;
- **VP — vrais positifs : 136** spams correctement détectés.

Pour la détection d’arnaques, les faux négatifs sont particulièrement importants à surveiller : ils correspondent aux spams qui passent sans alerte.

### Exemples de prédictions

Probabilités spam affichées lors du dernier entraînement :

| Message d’essai | Probabilité spam |
|---|---:|
| `WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.` | 100,0 % |
| `Hey, are we still meeting at the library at 5pm?` | 0,0 % |
| `URGENT: your account is blocked. Send your PIN to unlock it.` | 79,0 % |
| `Can you buy some bread on your way home please` | 0,1 % |

## API FastAPI

L’API charge `spam_model.joblib` et `metrics.json` au démarrage. Pour installer les dépendances Python, suivre les commandes précédentes. Depuis la racine du dépôt, démarrer le serveur avec :

```powershell
.\.venv\Scripts\python.exe -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

La documentation interactive Swagger est disponible à [http://127.0.0.1:8000/docs](http://127.0.0.1:8000/docs).

| Méthode et route | Fonction | Résultat attendu |
|---|---|---|
| `GET /api/sante` | Vérifie que l’API répond | `200` et `{"statut":"ok"}` |
| `GET /api/modele` | Renvoie les métriques du modèle | `200` et les métriques JSON |
| `POST /api/analyser` | Analyse un SMS | Verdict `spam`, étiquette `label` et `probabilite_spam` |

Exemple de corps JSON pour `POST /api/analyser` :

```json
{"texte":"WINNER!! You have won a cash prize. Call now to claim."}
```

Le champ `texte` doit contenir entre **1 et 1 000 caractères** après suppression des espaces en début et fin. Une requête invalide reçoit le statut HTTP `422` et un message explicatif.

Cas à vérifier dans `/docs` : état de santé, informations du modèle, prédiction d’un spam, prédiction d’un message normal, texte vide ou composé d’espaces, et texte de plus de 1 000 caractères.

## Application Android

Le projet Android se trouve dans `android/`. Ouvrir ce dossier dans Android Studio, sélectionner un JDK 17, laisser Gradle effectuer la synchronisation, puis lancer la configuration `app` sur un émulateur ou un téléphone Android configuré pour le débogage USB.

La version Android doit être construite et vérifiée dans Android Studio avec **Build > Make Project** ou en lançant l’application. L’API doit être démarrée séparément pour les fonctions qui communiquent avec le serveur.

## Travail en équipe et branches Git

Le dépôt suit le flux de travail du TP :

- `main` contient la version de référence/livraison ;
- `develop` rassemble les travaux validés ;
- chaque tâche est développée sur une branche `feature/...` ;
- une pull request est ouverte de la branche de fonctionnalité vers `develop` ;
- le binôme relit et vérifie les changements avant leur fusion ;
- lorsque le projet est prêt, `develop` est fusionnée dans `main` pour la livraison.

## Limite connue

Le dataset est en anglais. Le modèle peut donc mal reconnaître les SMS frauduleux rédigés en français. Les probabilités sont des estimations issues du modèle, pas une garantie qu’un message est sûr ou frauduleux.

## Capture 
![Spam](<WhatsApp Image 2026-12-09 at 18.36.13.jpeg>) ![historique](<WhatsApp Image 2026-12-09 at 18.36.11.jpeg>) ![non spam](<WhatsApp Image 2026-12-09 at 18.36.12 (1).jpeg>) ![modele](<WhatsApp Image 2026-12-09 at 18.36.12.jpeg>)
