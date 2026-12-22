# La Papeterie - Atlas

Mod Minecraft 1.20.1 (Fabric), **côté client seulement**. Il découpe l'atlas des blocs en plusieurs pages dans la mémoire de la carte graphique, pour pouvoir charger beaucoup de textures en haute définition.

Il est utile avec les packs de ressources lourds, comme ceux de [LaPapeterie-Packs](https://github.com/La-Papeterie/LaPapeterie-Packs).

## Installation

Mettre `lapapeterie_atlas-fabric-<version>.jar` dans le dossier `mods` du joueur. Il faut Fabric Loader 0.14 ou plus récent. Rien à installer sur le serveur.

## Fonctionnement

- Compatible avec l'affichage normal de Minecraft et avec Sodium.
- Avec Iris, l'atlas reste en une seule page tant qu'un shader est actif, car les shaders lisent l'atlas à leur façon.
- Les textures trop grandes pour la carte graphique sont réduites au chargement (blocs : 256 px avec 8 Go de mémoire vidéo ; objets : moitié moins). Les packs n'ont pas besoin d'être changés.
- Les textures aux dimensions inhabituelles ne bloquent plus les mipmaps de tout l'atlas.
- Avec Sodium et Iris : le tri des chunks pour les ombres est refait une image sur trois au lieu de chaque image.
- Allège aussi MTR, MTR AI Passengers, Diorama et Xaero's World Map quand ils sont installés.

## Réglages

Fichier `config/lapapeterie_atlas.properties` :

| Réglage | Rôle |
|---|---|
| `pageSize` | Taille maximale d'une page (`0` = limite de la carte graphique) |
| `maxTexture` | Taille maximale d'une texture de bloc, en pixels (`auto` = selon la mémoire vidéo, `0` = aucune limite) |
| `maxItemTexture` | Pareil pour les objets |
| `mipmaps` | Niveaux de mipmaps minimum (4 par défaut ; sans effet si les mipmaps sont coupées dans les options du jeu) |
| `shadowInterval` | Images entre deux tris des chunks pour les ombres (3 par défaut, `1` = à chaque image) |
| `mapThreads` | Fils de calcul laissés à la carte 3D Diorama (1 par défaut) |
| `skipPbr` | Retire de l'atlas les cartes d'effets (`_n`, `_s`), qu'Iris charge à part |

## Compiler

JDK 17, puis `./gradlew -p fabric build`. Le jar est dans `fabric/build/libs/`. Il faut les jars de Sodium 0.5.13 et d'Iris 1.7.6 dans `../../Modpacks/Fabric/Mods optionnel/` (chemin dans `fabric/build.gradle`).

## Crédits et licence

Auteur : Bready. Tous droits réservés. Les autres mods sont sur la [page de La Papeterie](https://github.com/La-Papeterie).
