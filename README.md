# Jeckers

A checkers game for the desktop and for old Java phones, written around 2005-2007.

I lost the sources many years ago. In 2026 I recovered them by decompiling the surviving
binaries, found on old hard disks. This repository is kept as a memento, it's not an
actively developed game.

<p align="center">
  <img src="original/screenshots/dama.jpg" alt="Dama, the desktop version, at the start of a game" width="315">
  &nbsp;&nbsp;
  <img src="original/screenshots/jeckers.png" alt="Jeckers, the phone version, with a selected piece and its possible moves" width="258">
</p>

There are two versions:

- **Dama** (`j2se/`): the desktop version, written in Swing. "Dama" is Italian for checkers.
  The interface is in Italian.
- **Jeckers** (`j2me/`): the version for Java ME phones, published in 2007 under the
  Openjlabs label. It speaks English, Italian, French, Spanish and German.

## Features

- Play against the CPU, which uses a minimax search
- Play against another person: over the network on the desktop (TCP port 1985),
  over Bluetooth on the phones
- Three difficulty levels on the phones
- On the desktop, any mix of human, CPU and network players

The CPU player is a minimax I came up with at 18, without knowing it had a name.

## Running the desktop version

You need a JDK, version 8 or later:

```sh
cd j2se
javac -encoding UTF-8 -d ../build dama/*.java
java -cp ../build:. dama.Dama
```

On Windows use `;` instead of `:` in the classpath.

## The phone version

The sources target CLDC 1.0 and MIDP, with the Bluetooth API (JSR-82).
There is no build script: the original binaries are in `original/`.

There used to be two builds, one for MIDP 1.0 and one for MIDP 2.0 phones. The sources are
now unified: the MIDP 2.0 calls (full screen, vibration and backlight) are in `Midp2Effects`,
which is loaded only on the phones supporting them.

The unified sources were only compiled and tried against fake MIDP classes on a PC,
never on an emulator or on a real phone.

## Layout

| Directory | Content |
|---|---|
| `original/` | The binaries, translations and screenshots, as they were found |
| `j2se/` | Desktop sources and images |
| `j2me/` | Phone sources, images and translations |

## About the recovered sources

The binaries were obfuscated, so the original names are lost: the names of most classes,
methods and variables were chosen again by looking at what the code does.
The `$VF: renamed from` comments left by the decompiler show the names found in the binaries.

The sources were decompiled with [Vineflower](https://github.com/Vineflower/vineflower)
and then cleaned up. The first commits hold the untouched binaries, the later ones the
recovered sources and the changes made to them.
The 16 moves limit of the phone demo was removed.

## Traces on the web

- [The desktop version on the University of Calabria website](https://web.archive.org/web/20130519015310/http://www.ingegneria.unical.it/WebIngegneria/AreaStudenti/public/dettagli.asp?id=2), published in October 2005
- [Jeckers on GetJar](https://web.archive.org/web/20090205112527/http://getjar.com/products/13283/Jeckers), published in November 2007

## License

Copyright (C) 2005-2026 Matteo Croce

Jeckers is released under the GNU General Public License, version 3. See [LICENSE](LICENSE).
