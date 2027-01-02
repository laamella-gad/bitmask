# Bitmask collision detection library

[![Gitter](https://badges.gitter.im/laamella-gad/bitmask.svg)](https://gitter.im/laamella-gad/bitmask?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge&utm_content=badge)

This library will give 2D graphics developers, especially game developers, a tool to quickly detect whether two images overlap by comparing their actual visible pixels.
This is done by creating an extra datastructure for every image, the Bitmask.
It contains the pattern of visible pixels of the image as a pattern of bits.
Overlaps can be found very quickly by simply AND-ing two of these bitmasks, supplying an offset.

## Installation

The library is available through [JitPack](https://jitpack.io/#laamella-gad/bitmask). It needs Java 21 or later.
For Maven, add this to your `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.laamella-gad</groupId>
        <artifactId>bitmask</artifactId>
        <version>bitmask-2.0</version>
    </dependency>
</dependencies>
```

For another version, use the name of a [tag](https://github.com/laamella-gad/bitmask/tags) or a commit hash.

## History

This library was originally written by Ulf Ekström.
The Java port is by Danny van Bruggen. 
It is ported from the code found in [Pygame](http://www.pygame.org/news.html)

## Usage

Create a mask for every image, and compare the masks to find out whether the images collide:

```java
// Pixels that are more than 50% opaque can collide.
Bitmask player = BitmaskFactory.createBitmaskFromAlphaChannel(playerImage, 0.5);
Bitmask enemy = BitmaskFactory.createBitmaskFromAlphaChannel(enemyImage, 0.5);

// The offset is the position of the enemy relative to the player.
if (player.overlaps(enemy, enemyX - playerX, enemyY - playerY)) {
    System.out.println("Ouch!");
}
```

There are four collision detection methods: `overlaps`, which tells whether two masks overlap, `overlapPos`, which gives a point where they overlap, `overlapArea`, which counts the overlapping pixels, and `overlapMask`, which gives a mask of the overlapping pixels.

## Licence

This library is free software. You can use it under the terms of the [GNU Library General Public License](LICENSE), version 2 or, if you prefer, any later version.
This is the licence of the original C library.
