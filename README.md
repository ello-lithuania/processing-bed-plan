# BedPlan

Lays plants out in a garden bed at the spacing you choose, counts them and draws the bed from above. A library for [Processing](https://processing.org/) 4.

![KitchenBed example](docs/KitchenBed.png)

Crops follow each other along the bed in straight or staggered rows, and every plant keeps its position so you can animate or export it. Works offline, with no other libraries.

## Install

Download [BedPlan.zip](https://github.com/ello-lithuania/processing-bed-plan/releases/latest/download/BedPlan.zip) and unpack it into the `libraries` folder of your sketchbook, then restart Processing. The examples are under File > Examples > Contributed Libraries.

## Use

```java
import lt.sodybai.bedplan.*;

BedPlan bed = new BedPlan(300, 120);          // length and width in cm
bed.add("Carrots", 6, 20, 4);                // name, plant gap, row gap, rows
bed.fill("Lettuce", 28, 26, BedPlan.STAGGERED);
bed.draw(g, 20, 20, 600);                    // x, y, drawn width
println(bed.count("Lettuce"));
```

`g` is the drawing surface of the sketch. A `PGraphics` you made with `createGraphics()` works too.

| Method | What it does |
| --- | --- |
| `add(name, plantGap, rowGap, rows, pattern)` | adds rows and returns how many had room |
| `fill(name, plantGap, rowGap, pattern)` | fills the rest of the bed |
| `skip(cm)` | leaves a gap along the bed |
| `count(name), counts()` | plants needed |
| `plants()` | every plant with its position and colour |
| `free()` | length that is still free |
| `draw(g, x, y, width)` | draws the bed |
| `drawNames(g, x, y, width)` | crop names above the bed |

The full reference is in the `reference` folder of the download.

The library only does the geometry. Take the spacing from the seed packet, since it depends on the variety.

## Examples

- **KitchenBed**: a 3 m bed with four crops and a plant list
- **GridOrStaggered**: move the mouse to compare two patterns

## Tested

Every change is compiled with Java 17 against Processing core 4.3.1 on Linux, checked by the tests in `test`, and both examples are run. The library is plain Java and has no other dependencies.

Keywords: garden, raised bed, planting plan, spacing, packing, grid. Last update: December 2026.

## Licence

MIT. Made by [Sodybai.lt](https://sodybai.lt/), a Lithuanian online shop for the garden and homestead.
