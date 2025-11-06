# TransfertApp

Application Android pour gérer la migration d'applications entre deux smartphones en listant les applications installées et en suivant leur statut de conservation, backup et réinstallation.

## 📱 Description

TransfertApp est une application native Android développée en Kotlin qui aide les utilisateurs à organiser le transfert de leurs applications lors d'un changement de smartphone. L'application scanne automatiquement les applications installées (en excluant les applications système) et permet de suivre leur statut selon trois critères :

- **On garde ?** - Décision de conserver l'application
- **Backupé ?** - Statut de sauvegarde des données
- **Réinstallée ?** - Statut de réinstallation sur le nouveau device

## ✨ Fonctionnalités

- 🔍 **Scan automatique** des applications installées
- 🚫 **Filtrage intelligent** des applications système
- 📊 **Suivi des statuts** avec interface intuitive
- 💾 **Persistance automatique** des données
- 📱 **Interface Material Design 3**
- 🔄 **Détection des nouvelles applications**
- 📈 **Compteur de progression** en temps réel

## 🏗️ Architecture

- **Langage** : Kotlin
- **UI** : Jetpack Compose
- **Architecture** : MVVM (Model-View-ViewModel)
- **Base de données** : Room Database
- **Gestion d'état** : StateFlow
- **SDK minimum** : Android 8.0 (API 26)
- **SDK cible** : Dernière version stable

## 📦 Installation

### Prérequis
- Android Studio Arctic Fox ou plus récent
- SDK Android 26+
- Kotlin 1.9.10+

### Build depuis les sources

1. Clonez le repository :
```bash
git clone https://github.com/kapoue/transfertApp.git
cd transfertApp
```

2. Ouvrez le projet dans Android Studio

3. Synchronisez les dépendances Gradle

4. Connectez votre appareil Android ou lancez un émulateur

5. Compilez et installez :
```bash
./gradlew installDebug
```

### Installation APK
Les APK de release seront disponibles dans la section [Releases](https://github.com/kapoue/transfertApp/releases) du repository.

## 🚀 Utilisation

1. **Premier lancement** : L'application scanne automatiquement toutes vos applications installées
2. **Gestion des statuts** : Cliquez sur les icônes (❓/✅/❌) pour cycler entre les états
3. **Suivi de progression** : Le compteur en haut indique votre avancement
4. **Persistance** : Vos choix sont automatiquement sauvegardés

### Interface

```
┌─────────────────────────────────────────────────────────┐
│                    TransfertApp                         │
│                   [12] / [45] apps traitées            │
├─────────────────────────────────────────────────────────┤
│ Application    │ On garde ? │ Backupé ? │ Réinstallée? │
├────────────────┼────────────┼───────────┼─────────────┤
│ 📱 WhatsApp    │     ✅     │     ❓     │      ❓      │
│ 🎵 Spotify     │     ✅     │     ✅     │      ❌      │
│ 📷 Instagram   │     ❌     │     ❌     │      ❌      │
└─────────────────────────────────────────────────────────┘
```

## 🔒 Permissions

L'application nécessite la permission suivante :
- `QUERY_ALL_PACKAGES` : Pour lister les applications installées

**Note** : Cette permission est nécessaire depuis Android 11 pour accéder à la liste complète des applications installées.

## 🧪 Tests

### Logs de debugging
Pour filtrer les logs dans Android Studio :
```
tag:TransfertApp
```

Tags disponibles :
- `TransfertApp_Scanner` - Scan des applications
- `TransfertApp_Database` - Opérations base de données
- `TransfertApp_ViewModel` - Logique métier
- `TransfertApp_UI` - Interface utilisateur

### Tests unitaires
```bash
./gradlew test
```

### Tests instrumentés
```bash
./gradlew connectedAndroidTest
```

## 📁 Structure du projet

```
app/
├── src/main/java/com/kapoue/transfertapp/
│   ├── data/
│   │   ├── model/          # Modèles de données (App, Status)
│   │   ├── database/       # Room Database (Entity, DAO, Database)
│   │   └── repository/     # Repository pattern
│   ├── ui/
│   │   ├── components/     # Composants Compose réutilisables
│   │   ├── theme/          # Thème Material Design
│   │   ├── AppListScreen.kt
│   │   └── MainActivity.kt
│   ├── viewmodel/          # ViewModels MVVM
│   └── utils/              # Utilitaires (AppScanner)
└── src/main/res/           # Ressources Android
```

## 🛣️ Roadmap

### Version 1.0.0 (Actuelle)
- ✅ Scan des applications installées
- ✅ Interface de gestion des statuts
- ✅ Persistance des données
- ✅ Compteur de progression

### Versions futures
- 📤 Export/Import de la liste en JSON
- 🔍 Recherche d'applications
- 📊 Statistiques détaillées
- 🌙 Mode sombre
- 🔔 Notifications de nouvelles apps

## 🤝 Contribution

Les contributions sont les bienvenues ! Pour contribuer :

1. Fork le projet
2. Créez une branche pour votre fonctionnalité (`git checkout -b feature/AmazingFeature`)
3. Committez vos changements (`git commit -m 'Add some AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrez une Pull Request

## 📄 Licence

À définir par le propriétaire du projet (kapoue).

## 📞 Contact

- **Auteur** : kapoue
- **Repository** : [https://github.com/kapoue/transfertApp](https://github.com/kapoue/transfertApp)
- **Issues** : [https://github.com/kapoue/transfertApp/issues](https://github.com/kapoue/transfertApp/issues)

## 🙏 Remerciements

- Material Design 3 pour les guidelines UI/UX
- Jetpack Compose pour le framework UI moderne
- Room Database pour la persistance des données
- La communauté Android pour les bonnes pratiques

---

**Version** : 1.0.0  
**Date** : Novembre 2025  
**Développé avec** : ❤️ et Kotlin