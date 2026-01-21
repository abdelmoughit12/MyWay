# MyWay - Application Mobile de Tourisme 🌍✈️

**MyWay** est une application mobile native Android conçue pour réinventer l'expérience du voyage au Maroc. Elle offre une plateforme interactive permettant aux utilisateurs de découvrir des destinations authentiques, de planifier leurs itinéraires et de partager leurs expériences avec une communauté de passionnés.

Ce projet a été réalisé dans le cadre d'un Projet de Fin d'Études (PFE) pour l'obtention du Diplôme Universitaire de Technologie (DUT) à l'École Supérieure de Technologie de Nador.

---

## 📝 Description

Dans un contexte où le tourisme au Maroc est en pleine croissance (Coupe du Monde 2030, CAN 2025) , **MyWay** répond au besoin de découvrir des trésors cachés hors des sentiers battus.Contrairement aux applications classiques basées uniquement sur les étoiles Google, MyWay utilise un algorithme de filtrage personnalisé prenant en compte les préférences réelles des utilisateurs (plages, culture, nature).

### Objectifs du projet :
* **Valoriser le patrimoine :** Mettre en lumière les sites méconnus et la richesse culturelle du Maroc.
* **Expérience Sociale :** Encourager l'interaction via des commentaires et un chat intégré.
* **Personnalisation :** Offrir des recommandations sur mesure basées sur la localisation et les intérêts.

---

## 🚀 Fonctionnalités Clés

* **Authentification Sécurisée :** Inscription et connexion via Email/Mot de passe avec vérification d'email et récupération de mot de passe (via Firebase Auth).
* **Géolocalisation en Temps Réel :** Affichage de la position de l'utilisateur sur une carte interactive Google Maps.
* **Recherche Intelligente (Smart Search) :**
    * Recherche de lieux par ville ou catégorie.
    * Algorithme "Get Top Places" basé sur le viewport et un système de scoring interne.
* **Détails des Destinations :** Affichage riche avec photos, descriptions, notes et avis utilisateurs provenant de Google Places API.
* **Système de Favoris :** Sauvegarde des lieux préférés pour un accès rapide.
* **Profil Utilisateur Complet :** Gestion des informations personnelles, photo de profil et sécurité du compte.
* **Chat Communautaire :** Messagerie en temps réel pour échanger avec d'autres voyageurs.

---

## 🛠️ Stack Technique

L'application a été développée en natif pour garantir performance et fluidité.

* **Langage :** Java.
* **IDE :** Android Studio.
* **Interface (UI) :** XML.
* **Backend & Base de données :** Firebase Realtime Database.
* **Authentification :** Firebase Authentication.
* **APIs Externes :**
    * Google Maps SDK (Cartographie).
    * Google Places API (Données touristiques).
* **Design :** Maquettes et Logo réalisés sous Adobe Photoshop.

---



## ⚙️ Installation et Configuration

Pour tester le projet localement :

1.  **Cloner le dépôt :**
    ```bash
    git clone [https://github.com/abdelmoughit12/MyWay.git]
    ```
2.  **Ouvrir dans Android Studio :**
    Ouvrez le projet existant via `File > Open`.
3.  **Configuration Firebase :**
    * Créez un projet sur la console Firebase.
    * Téléchargez le fichier `google-services.json` et placez-le dans le dossier `app/`.
    * Activez **Authentication** (Email/Password) et **Realtime Database**.
4.  **Clés API Google :**
    * Obtenez une clé API sur Google Cloud Platform avec les droits pour **Maps SDK for Android** et **Places API**.
    * Ajoutez cette clé dans votre fichier `AndroidManifest.xml` ou `local.properties`.

---

## 🔮 Perspectives d'avenir

Les futures mises à jour prévues incluent:
* Signalement de problèmes locaux par la communauté.
* Organisation de voyages de groupe.
* Amélioration de l'algorithme de filtrage avec prise en compte de la saisonnalité.

---

## 👤 Auteur

**Abdelmoughit Mouradi** 
* Filière : Développeur d’applications Web & Mobile.

---
*Ce projet a été soutenu le 02/04/2024 à l'EST Nador.* 