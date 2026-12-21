# La Papeterie - Atlas

Mod Minecraft 1.20.1 (Fabric), **côté client seulement**. Il découpe l'atlas des blocs en plusieurs pages dans la mémoire de la carte graphique, pour pouvoir charger beaucoup de textures en haute définition.

Il est utile avec les packs de ressources lourds, comme ceux de [LaPapeterie-Packs](https://github.com/La-Papeterie/LaPapeterie-Packs).

## Installation

Mettre `lapapeterie_atlas-fabric-<version>.jar` dans le dossier `mods` du joueur. Il faut Fabric Loader 0.14 ou plus récent. Rien à installer sur le serveur.

## Fonctionnement

- Compatible avec l'affichage normal de Minecraft et avec Sodium.
- Avec Iris, l'atlas reste en une seule page tant qu'un shader est actif, car les shaders lisent l'atlas à leur façon.

## Réglages

Fichier `config/lapapeterie_atlas.properties` :

| Réglage | Rôle |
|---|---|
| `pageSize` | Taille maximale d'une page (`0` = limite de la carte graphique) |
| `skipPbr` | Retire de l'atlas les cartes d'effets (`_n`, `_s`), qu'Iris charge à part |

## Compiler

JDK 17, puis `./gradlew -p fabric build`. Le jar est dans `fabric/build/libs/`.

## Crédits et licence

Auteur : Bready. Tous droits réservés. Les autres mods sont sur la [page de La Papeterie](https://github.com/La-Papeterie).
