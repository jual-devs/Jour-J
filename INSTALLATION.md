# Installer l'application Anniversaires

Application Android pour enregistrer les anniversaires de ses proches, avec notification le jour J
et widget d'écran d'accueil. Elle n'est pas sur le Play Store : on l'installe à partir d'un fichier
**APK** téléchargé depuis GitHub.

Compatible avec Android 8.0 et plus (y compris les téléphones sans services Google, comme certains Huawei).

## 1. Télécharger l'application

1. Sur le téléphone, ouvrez la page **Releases** du dépôt GitHub (lien fourni par la personne qui vous a
   envoyé l'application) :
   `https://github.com/<COMPTE>/<DEPOT>/releases`
2. Dans la version la plus récente (en haut), repérez la section **Assets**.
3. Appuyez sur le fichier **`.apk`** (par exemple `anniversaires-1.0.apk`) pour le télécharger.

## 2. Installer

1. Ouvrez le fichier téléchargé (notification de téléchargement, ou application **Fichiers** > **Téléchargements**).
2. Android indique que l'installation d'applications provenant de cette source est bloquée.
   Appuyez sur **Paramètres** puis activez **Autoriser depuis cette source** (le nom varie selon la marque :
   « Installer des applications inconnues », « Sources inconnues »…).
3. Revenez en arrière et appuyez sur **Installer**.
4. Si un message de protection (Play Protect ou autre) signale une application non reconnue, appuyez sur
   **Installer quand même**. C'est normal : l'application ne vient pas d'une boutique.

Une fois l'installation terminée, vous pouvez désactiver à nouveau l'autorisation de l'étape 2.

## 3. Premier lancement

- **Notifications** : acceptez la demande d'autorisation, sinon vous ne recevrez pas les rappels du jour J.
- **Widget** : appui long sur l'écran d'accueil > **Widgets** > **Anniversaires**.
- **Huawei et autres marques avec économie d'énergie agressive** : si les notifications n'arrivent pas, ouvrez
  les réglages de la batterie, autorisez l'application à fonctionner en arrière-plan (« lancement
  automatique » ou « sans restriction »).
- **Caméra** : elle n'est demandée que pour scanner un QR code dans l'onglet **Partage**.

## 4. Mettre à jour

1. Retournez sur la page **Releases** et téléchargez le nouvel `.apk` de la version la plus récente.
2. Ouvrez-le et appuyez sur **Installer** (ou **Mettre à jour**) : il s'installe **par-dessus** l'ancienne
   version et **vos anniversaires sont conservés**.
3. **Ne désinstallez pas l'ancienne version avant**, sinon vos données sont effacées.

## Problèmes fréquents

| Message / problème | Cause et solution |
|---|---|
| « Application non installée » à la mise à jour | La version installée a été signée avec une autre clé. Il faut désinstaller puis réinstaller, ce qui efface les anniversaires. **Avant, sauvegardez-les** (onglet Partage > QR codes de tous les anniversaires) puis rescannez-les après la réinstallation. |
| « Version plus ancienne » ou installation refusée | Vous essayez d'installer une version plus ancienne que celle présente. Téléchargez la plus récente. |
| Pas de notification le jour J | Autorisez les notifications pour l'application et désactivez l'optimisation de batterie pour elle (voir étape 3). |
| Le widget n'apparaît pas dans la liste | Redémarrez l'application une fois, puis recherchez à nouveau « Anniversaires » dans les widgets. |

## Sauvegarder ses anniversaires

L'onglet **Partage** permet de générer des QR codes contenant tous vos anniversaires (ou une sélection),
et de les scanner sur un autre téléphone. C'est aussi une sauvegarde pratique avant un changement de téléphone.
