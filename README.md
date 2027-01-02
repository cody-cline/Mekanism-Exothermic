# Mekanism: Exothermic

A heavily changed version of [Mekanism: Enthalpy](https://github.com/3QQQ/Mekanism-Enthalpy) by 3QQQ, made for a personal modpack. It swaps Mekanism's Speed Upgrade for a Thermal-style upgrade ladder that is hard to climb and very fast at the top, and trims the mod down to its machines, upgrades and most useful blocks.

This is an unofficial fork. It is not endorsed by the original author, Team CoFH or the Mekanism team. Like the original, it is primarily written by AI.

**Please don't report problems with this version to the original author.** If you want the full original mod, or the Forge 1.20.1 version, get it from [the original project](https://github.com/3QQQ/Mekanism-Enthalpy).

## What you need

- Minecraft 1.21.1 with NeoForge 21.1.194 or newer
- Java 21
- Mekanism 10.7.20

Mekanism Generators, Tools and Additions are optional, and so are EMI, JEI and Jade. EMI and JEI each show every machine recipe on their own.

Don't install this together with the original Mekanism: Enthalpy, because both change the same Mekanism machines and the game won't start. Its mod ID is `mekexothermic`, so worlds made with the original, or with this version before it was renamed, lose the old mod's blocks and items. On a server, use the same jar on the server and on every player's PC.

## Upgrades

Speed comes from two kinds of parts: **one integral component** and **up to three flux linkage amplifiers** per machine. They work on Mekanism's own machines and factories as well as this mod's.

| Integral component | Speed alone | Speed with three amplifiers of its own tier |
| --- | --- | --- |
| Hardened | ×2 | ×4.4 |
| Reinforced | ×2.5 | ×6.25 |
| Resonant | ×3 | ×8.4 |
| Dragonsteel | ×3.5 | ×10.85 |
| Abyssal | ×4 | ×13.6 |
| Melodic | ×4.5 | ×16.65 |
| Stellar | ×5 | ×20 |

- Put parts in through the machine's Upgrades tab, or shift right-click the machine with the part in hand.
- A new part changes the speed at once, even halfway through an item.
- A factory holds several of each part, one for every recipe it runs at once. Each one you add makes the whole factory faster.
- Extra speed costs extra power for every item, and extra gas on the machines that use gas for ore processing.
- Mekanism's Energy and Chemical Upgrades still work, but cost more to craft. Its other upgrades are unchanged.
- Speed Upgrades that were already installed are given back to you.
- Every upgrade can be made in survival.

## Machines and blocks

- **Processing machines, each with factories:** Mechanical Press, Sorting Pulverizer, Induction Reclaimer, Organic Infuser, Brine Crystallizer, Rock Melter, Fluid Transposer, Potion Brewer and Centrifuge.
- **Growing plants:** the Organic Infuser needs only power and water. Fertilizer is optional, and a recycling mode replants its own seeds.
- **Handy blocks:** a block breaker, item vacuum, cobblestone and water makers, a fishing trap, mob capture, charging and enchanting blocks, and more.
- **Tools:** a flux drill, chainsaw and magnet, and a satchel.
- **Vein mining:** the Vein Prospector and resonators for the Digital Miner, as in the original.
- **Other mods:** materials use the shared `c:` tags. With Create, its press makes this mod's plates, its mixer makes the alloys, and crushed nickel and silver can be washed or smelted. The Create: Diesel Generators hammer makes plates too.

Compared with the original, this version has 388 blocks and items instead of 827. Ducts, dynamos, oil, rubber, crops and food, extra mobs, explosives, rails and suits are gone.

[Ores to look for and an in-game checklist](docs/in-game-checklist.md) · [Design documents](docs/roadmap.md) (mostly in Chinese, and written under the original name)

## Getting the jar

Download it from [Releases](https://github.com/cody-cline/Mekanism-Exothermic/releases), or build it with Java 21:

```bash
./gradlew jar
```

The built jar appears in `build/libs/`.

## Credit and license

Based on [Mekanism: Enthalpy](https://github.com/3QQQ/Mekanism-Enthalpy) by 3QQQ and its contributors, under the [MIT License](LICENSE). The progression is inspired by the Thermal Series by Team CoFH. It contains no CoFH code or textures. The machine fronts, upgrade cards, flux modules and ores are based on [Mekanism's](https://github.com/mekanism/Mekanism) own sprites, also under the [MIT License](LICENSE-MEKANISM.txt). See [third-party licenses](docs/third-party-licenses.md).
