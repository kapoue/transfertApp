# Guide de Résolution des Problèmes - TransfertApp

## 🚨 Problème : Erreurs PNG lors du build

### Symptômes :
```
ERROR: ic_launcher.png: AAPT: error: file failed to compile
```

### Cause :
Fichiers PNG corrompus ou mis en cache par Android Studio.

### Solutions :

#### 1. **Nettoyage complet (Recommandé)**
```bash
# Exécuter le script de nettoyage
clean-build.bat
```

#### 2. **Nettoyage manuel dans Android Studio**
1. **Build** → **Clean Project**
2. **File** → **Invalidate Caches and Restart**
3. **Build** → **Rebuild Project**

#### 3. **Vérification des fichiers**
- Vérifier qu'il n'y a **AUCUN fichier PNG** dans `app/src/main/res/mipmap-*`
- Seuls les fichiers **XML** doivent être présents

#### 4. **Si le problème persiste**
```bash
# Supprimer manuellement les dossiers de cache
rmdir /s /q build
rmdir /s /q app\build
rmdir /s /q .gradle
```

## ✅ Structure correcte des icônes

```
app/src/main/res/
├── mipmap-anydpi-v26/
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-hdpi/
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-mdpi/
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-xhdpi/
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
└── mipmap-xxhdpi/
    ├── ic_launcher.xml
    └── ic_launcher_round.xml
```

## 🔧 Autres problèmes courants

### Erreur KAPT avec Java 21
✅ **Résolu** : Migration vers KSP

### Erreurs de thème Material Design 3
✅ **Résolu** : Thème Android standard

### Conflits de repositories Gradle
✅ **Résolu** : Configuration moderne dans settings.gradle

## 🚀 Build réussi

Après résolution, le build devrait afficher :
```
BUILD SUCCESSFUL in Xs
```

Et l'APK sera généré dans :
```
app/build/outputs/apk/debug/app-debug.apk