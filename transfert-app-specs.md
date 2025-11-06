# TransfertApp - Spécifications Techniques

## 📋 Informations Générales

- **Nom du projet** : TransfertApp
- **Plateforme** : Android uniquement
- **Repository GitHub** : https://github.com/kapoue/transfertApp
- **Version initiale** : 1.0.0
- **Langage recommandé** : Kotlin
- **SDK minimum** : Android 8.0 (API 26)
- **SDK cible** : Dernière version stable

## 🎯 Objectif

Application permettant de gérer la migration d'applications entre deux smartphones Android en listant les applications installées et en suivant leur statut de conservation, backup et réinstallation.

## 🏗️ Architecture

### Stack technique recommandée
- **Langage** : Kotlin
- **UI** : Jetpack Compose
- **Stockage local** : Room Database ou SharedPreferences
- **Architecture** : MVVM (Model-View-ViewModel)
- **Gestion d'état** : StateFlow / LiveData

## 📱 Fonctionnalités

### 1. Scan des applications au démarrage

**Comportement** :
- Au premier lancement, l'application doit scanner toutes les applications installées sur l'appareil
- Utiliser `PackageManager` pour récupérer la liste des applications
- Exclure les applications système (voir liste ci-dessous)

**Code de référence** :
```kotlin
val pm = context.packageManager
val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
    .filter { !isSystemApp(it) }
```

**Applications système à exclure** :
- Applications avec flag `ApplicationInfo.FLAG_SYSTEM`
- Liste non-exhaustive d'exemples : Play Store, Google Play Services, Paramètres, Calculatrice, Horloge, Téléphone, Contacts, Messages système

### 2. Modèle de données

**Structure d'une application** :
```kotlin
data class App(
    val packageName: String,      // Identifiant unique
    val name: String,              // Nom affiché
    val icon: Drawable,            // Icône de l'app
    var keepStatus: Status?,       // null, true, false
    var backupStatus: Status?,     // null, true, false
    var reinstalledStatus: Status? // null, true, false
)

enum class Status {
    UNKNOWN,  // Point d'interrogation (null au départ)
    YES,      // Coche verte (true)
    NO        // Croix rouge (false)
}
```

### 3. Interface utilisateur

#### Header
- Titre : "TransfertApp"
- Compteur : `[X] / [Y] apps traitées`
  - X = nombre d'apps où `keepStatus != null`
  - Y = nombre total d'apps

#### Tableau principal
4 colonnes :
1. **Application** : Icône + Nom de l'app
2. **On garde ?** : Statut cliquable (❓/✅/❌)
3. **Backupé ?** : Statut cliquable (❓/✅/❌)
4. **Réinstallée ?** : Statut cliquable (❓/✅/❌)

**Comportement des icônes** :
- Clic sur une icône fait cycler : `null → true → false → null`
- Couleurs :
  - ❓ Point d'interrogation noir/gris : `Status.UNKNOWN` (null)
  - ✅ Coche verte : `Status.YES` (true)
  - ❌ Croix rouge : `Status.NO` (false)

#### Footer
- Version : "TransfertApp v1.0.0"
- Lien GitHub cliquable : "github.com/kapoue/transfertApp"
  - Doit ouvrir le navigateur sur le lien

### 4. Persistance des données

**Exigences** :
- Les statuts doivent être sauvegardés automatiquement à chaque modification
- Les données doivent persister entre les redémarrages de l'application
- Utiliser Room Database ou SharedPreferences (JSON sérialisé)

**Recommandation** : Room Database pour scalabilité

**Schéma de table** :
```sql
CREATE TABLE apps (
    package_name TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    keep_status INTEGER,      -- 0=UNKNOWN, 1=YES, 2=NO
    backup_status INTEGER,    -- 0=UNKNOWN, 1=YES, 2=NO
    reinstalled_status INTEGER -- 0=UNKNOWN, 1=YES, 2=NO
)
```

### 5. Gestion du cycle de vie

**Au premier lancement** :
1. Scanner les applications installées
2. Créer les entrées en base avec tous les statuts à `UNKNOWN`
3. Trier les applications par nom (ordre alphabétique)
4. Afficher le tableau

**Aux lancements suivants** :
1. Charger les données depuis la base
2. Scanner les applications actuellement installées
3. Comparer avec la base de données :
   - **Nouvelles apps détectées** : les ajouter en base avec statuts `UNKNOWN`
   - **Apps désinstallées** : les garder en base avec leurs statuts (pour historique)
4. Trier les applications par nom (ordre alphabétique)
5. Afficher le tableau avec les statuts sauvegardés

**Détection de nouvelles applications** :
- À chaque ouverture de l'app, comparer la liste des apps installées avec celle en base
- Si une app est présente sur le système mais pas en base → l'ajouter automatiquement
- Notification visuelle optionnelle : afficher un badge ou message "X nouvelles apps détectées"

## 🎨 Design

### Palette de couleurs
- **Vert (confirmation)** : #22C55E ou équivalent Material Green
- **Rouge (refus)** : #EF4444 ou équivalent Material Red
- **Gris (indécis)** : #9CA3AF ou équivalent Material Grey
- **Bleu (liens)** : #3B82F6 ou équivalent Material Blue
- **Background** : #F9FAFB (gris très clair)
- **Cards** : #FFFFFF (blanc)

### Typographie
- Material Design Typography standard
- Header : 24sp, Bold
- Compteur : 18sp, Regular
- Noms d'apps : 16sp, Medium
- Headers de colonnes : 14sp, SemiBold
- Footer : 12sp, Regular

### Espacements
- Padding écran : 16dp
- Espacement entre cards : 16dp
- Padding interne cards : 16-24dp
- Hauteur des lignes du tableau : 64dp

## 🔒 Permissions requises

```xml
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
```

**Note** : Depuis Android 11, cette permission nécessite une justification pour publication sur Play Store. Documenter l'usage : "Permet de lister les applications installées pour faciliter la migration vers un nouveau smartphone."

## 📦 Structure du projet

```
transfertApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/kapoue/transfertapp/
│   │   │   │   ├── data/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   └── App.kt
│   │   │   │   │   ├── database/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── AppDao.kt
│   │   │   │   │   │   └── AppEntity.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       └── AppRepository.kt
│   │   │   │   ├── ui/
│   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   ├── AppListScreen.kt
│   │   │   │   │   └── components/
│   │   │   │   │       ├── AppListItem.kt
│   │   │   │   │       └── StatusIcon.kt
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── AppViewModel.kt
│   │   │   │   └── utils/
│   │   │   │       └── AppScanner.kt
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
├── build.gradle
└── README.md
```

## 🧪 Tests à implémenter

### Tests unitaires
- Cycle des statuts (null → true → false → null)
- Filtrage des applications système
- Calcul du compteur

### Tests UI
- Affichage du tableau
- Clic sur les icônes de statut
- Persistance des données après rotation d'écran

## 📝 README.md

Inclure dans le README :
- Description du projet
- Captures d'écran
- Installation (APK ou build depuis les sources)
- Utilisation
- Licence (à définir)
- Contact/Contribution

## 🚀 Roadmap future (hors v1.0)

Idées pour versions ultérieures :
- Export/Import de la liste en JSON
- Détection automatique des nouvelles apps installées
- Tri des applications (alphabétique, par statut)
- Recherche d'applications
- Statistiques (% d'apps conservées, etc.)
- Dark mode

## ⚠️ Points d'attention

1. **Performance** : Le scan initial peut être long si beaucoup d'apps sont installées. Considérer un écran de chargement.
2. **Icônes** : Charger les icônes de manière asynchrone pour éviter de bloquer l'UI
3. **Filtrage système** : Affiner la détection des apps système selon les besoins
4. **Orientation** : Gérer correctement la rotation d'écran (ViewModel aide)

## 📄 Licence

À définir par le propriétaire du projet (kapoue)

---

**Version du document** : 1.0
**Date** : 31 octobre 2025
**Auteur** : Spécifications pour développement IA