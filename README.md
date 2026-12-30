Forestry
====================================

### What is it?

This is the GTNH fork of Forestry for Minecraft 1.7.10. Do not report any issues to the original Forestry team. This fork is maintained by the GTNH team and is not supported by the original Forestry team.

Forestry is a modification for the game Minecraft and known primarily for its farms and bees. Its main systems are:

- **Apiculture** — bees with a full genetics system (species, traits, mutations, beealyzer)
- **Arboriculture** — trees and saplings with their own genetics (treealyzer)
- **Lepidopterology** — butterflies and pollination
- **Farming** — multiblock farms (arabale, arboretum, rancher, orchard) with circuit-controlled logic
- **Factory** — processing machines (centrifuge, carpenter, fermenter, squeezer, still, bottler, ...)
- **Mail** — letters, stamps and trade stations
- **Storage / Food / Energy** — backpacks, drinks and food, RF engines and generators

### About this repository

This repository is a fork of [GTNewHorizons/ForestryMC](https://github.com/GTNewHorizons/ForestryMC), the upstream GTNH fork. Please report bugs in the upstream project there, unless they are specific to this fork.

### Building

You need a JDK installed (the Gradle daemon JVM is pinned in `gradle/gradle-daemon-jvm.properties`; Gradle toolchain auto-provisioning is enabled). The first build needs internet access to download Minecraft, Forge and the GTNH Maven dependencies.

```bash
./gradlew build          # compile the mod and run tests
./gradlew runClient      # launch a development client
./gradlew spotlessApply  # format the code (run this before committing)
```

You may want to adjust `./gradle.properties` to set your Minecraft username (`developmentEnvironmentUserName`) for development runs.

For IntelliJ IDEA, run `./gradlew genIntellijRuns` once and open the generated run configurations.

### Notes

Beware of ugly code. Parts of the codebase date back to the original 2011–2014 mod and the 1.7.10 Forge API.

Bugfixes are generally welcome. If you want to contribute something which changes game mechanics, please talk to someone with commit privileges first. Nothing is more frustrating than putting a lot of work and effort into a new game mechanic and then having the PR rejected because it doesn't fit gameplay-wise.

Unit tests live in `src/test/java` and run as part of `./gradlew build`. Please run `./gradlew spotlessApply` before opening a pull request.

### Localization

`en_US.lang` is the source language. Other languages fall back to English for missing keys, so incomplete translations still work. The legacy Techne models in `forestry_techne/` are kept as an archive and are not used by the build.

### License & Copyright

Forestry is (c) 2011 - 2014 SirSengir and licensed under LGPL v3. See the LICENSE.txt for all the gory details or go to http://www.gnu.org/licenses/lgpl-3.0.txt for more information. Forestry also contains code contributed by CovertJaguar, Player, MysteriousAges, Binnie, RichardG, cpw, the GTNH Team, and others.
