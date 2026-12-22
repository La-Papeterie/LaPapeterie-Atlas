# Journal des modifications - LaPapeterie-Atlas-main

Entrées les plus récentes en haut. Voir `CLAUDE.md` : lire après chaque pull, compléter après chaque push.

## 22/12/2026 - Version 1.1.0 (Bready, avec Claude) : FPS avec un shaderpack

- Textures limitées selon la mémoire vidéo (`TextureLimiter`) et mipmaps rétablies : avec les packs 512, l'atlas passe de 32768x32768 sans mipmaps à 16384x16384 avec 4 niveaux.
- Ombres d'Iris : liste des chunks gardée 3 images (mixins `ombres`, Sodium 0.5.13 et Iris 1.7.6). Correctifs MTR 4.0.5, MTR AI Passengers 0.5.0, Diorama 0.13.0, Xaero's World Map 1.47.0.
- Mesuré avec le pack complet, Complementary Unbound Medium, RTX 3060 Ti en 1080p : environ 50 à 105 FPS (options Java G1 comprises).
- Non testé : trains MTR en circulation, vraie colonie, beaucoup de joueurs, carte graphique AMD ou Intel (plafond fixe de 256 px dans ce cas).
- Attention : les mixins visent les versions citées. À revérifier si Sodium, Iris, MTR ou Diorama changent de version.

## 21/12/2026 - Documentation (Yahiito, avec Claude)

- Premier README. Aucun changement de code.

## Reprise du journal (historique récent tiré de git)

- 10/12/2026 - Bready : Atlas 1.0.0 : atlas des blocs découpé en pages GPU (vanilla, Sodium, repli Iris)
