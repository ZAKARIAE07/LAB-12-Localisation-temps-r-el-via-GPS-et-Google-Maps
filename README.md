# Projet de Géolocalisation - lab12mob

Ce projet est une application Android de suivi GPS qui envoie les coordonnées en temps réel à un serveur PHP local (XAMPP/WAMP) et les affiche sur une Google Map.

## 🚀 Configuration du Backend (XAMPP / WAMP)

### 1. Base de données
Créez une base de données nommée `localisation` dans phpMyAdmin et exécutez le script suivant :

```sql
CREATE DATABASE IF NOT EXISTS `localisation`;
USE `localisation`;

CREATE TABLE IF NOT EXISTS `position` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `date` datetime NOT NULL,
  `imei` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
```

### 2. Déploiement des scripts PHP
1. Copiez le dossier `localisation` situé à la racine du projet Android.
2. Collez-le dans votre répertoire serveur (ex: `C:\xampp\htdocs\localisation`).
3. Vérifiez la connexion dans `connexion/Connexion.php` (login/password).

## 📱 Configuration Android

### 1. Adresse du serveur
Dans `MainActivity.java` et `MapsActivity.java`, l'adresse par défaut est `10.0.2.2` (alias pour `localhost` sur l'émulateur).
Si vous utilisez un appareil réel, remplacez-la par l'adresse IP locale de votre PC.

### 2. Google Maps API
Pour que la carte s'affiche, vous devez configurer votre clé API dans la Google Cloud Console :
- **Package Name** : `com.example.lab12mob`
- **SHA-1 Fingerprint** : `BB:8C:AE:51:39:9C:FF:ED:F6:DF:BB:FC:75:BD:9D:4F:D5:63:9A:B0`

## 🛠️ Résolution des problèmes fréquents

- **Erreur SQL 1064** : Les noms de table `position` et de colonne `date` sont des mots réservés. Ils sont protégés dans le code PHP par des backticks (`` ` ``).
- **Carte vide (grise)** : Vérifiez que l'empreinte SHA-1 est correctement enregistrée et que la clé API possède les restrictions pour Android.
- **Erreur 500** : Vérifiez que les scripts PHP sur votre serveur `htdocs` sont bien à jour avec les dernières modifications.

<img width="909" height="411" alt="1" src="https://github.com/user-attachments/assets/6a88f9c6-8668-485d-8db1-d54c1179b7c7" />
