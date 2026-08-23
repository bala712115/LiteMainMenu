# LiteMainMenu

**Customenu** est un mod client Fabric pour Minecraft **1.21.1**. Il personnalise le menu principal afin d’orienter les joueurs vers un serveur précis.

## Fonctionnalités

- Masque le bouton **Solo / Singleplayer**
- Masque le bouton **Multijoueur / Multiplayer**
- Masque le bouton **Minecraft Realms**
- Ajoute un bouton **Rejoindre le serveur** à la place de Multijoueur
- Connecte directement le joueur au serveur configuré, sans ouvrir la liste des serveurs
- Fonctionne uniquement côté client

## Prérequis

- Minecraft Java Edition **1.21.1**
- Java **21**
- Fabric Loader
- Fabric API

## Installation

1. Installez Fabric Loader pour Minecraft 1.21.1.
2. Installez Fabric API compatible avec Minecraft 1.21.1.
3. Placez le fichier JAR de Customenu dans le dossier `mods` de votre instance Minecraft.
4. Lancez Minecraft avec le profil Fabric.

Sur Linux, le dossier du jeu peut être par exemple :

```text
~/.config/MonLauncher/minecraft/mods
```

## Configurer le serveur

L’adresse du serveur est actuellement définie directement dans :

```text
src/main/java/com/bala/customenu/mixin/TitleScreenMixin.java
```

Modifiez ces lignes :

```java
private static final String SERVER_ADDRESS = "92.222.197.65:25565";
private static final String SERVER_NAME = "Mon serveur";
```

Exemple avec un nom de domaine :

```java
private static final String SERVER_ADDRESS = "play.exemple.fr:25565";
private static final String SERVER_NAME = "Serveur Exemple";
```

Recompilez ensuite le mod.

## Compiler le mod

Le projet utilise Gradle et Fabric Loom.

```bash
./gradlew clean build
```

Le JAR compilé est généré dans :

```text
build/libs/
```

Utilisez le JAR normal et non le fichier se terminant par `-sources.jar`.

## Développement

Le mixin principal est :

```text
src/main/java/com/bala/customenu/mixin/TitleScreenMixin.java
```

Il s’injecte dans `TitleScreen` afin de modifier le menu principal après son initialisation.

Le fichier de configuration Mixin est :

```text
src/main/resources/customenu.mixins.json
```

Les métadonnées du mod sont dans :

```text
src/main/resources/fabric.mod.json
```

## Limites

- Customenu modifie uniquement l’écran titre du client.
- Il ne bloque pas techniquement l’accès à un monde local ou à un autre serveur si un joueur modifie/supprime le mod.
- Le serveur doit être accessible à l’adresse configurée.

## Licence

À définir par l’auteur du projet.
