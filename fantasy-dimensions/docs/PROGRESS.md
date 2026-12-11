# Progress

| # | Milestone | Status | Notes |
| --- | --- | --- | --- |
| 1 | Fabric project set up and tested | ✅ done | Builds a jar; client launches headless (Xvfb + Mesa GL 4.5) |
| 2 | Dimension + world generation | ✅ done | Sky Realm: 12 regions of floating islands; `VisualTourTest` screenshots each region |
| 3 | Blocks, ores, materials | ✅ done | 8 ores, alloys, crystals, rune blocks, woods, stones; recipes + loot by datagen |
| 4 | Basic creatures | ⬜ | |
| 5 | Dragons + models | ✅ done | 4 elements, 4 growth stages, own models/animations; `DragonShowcaseTest` |
| 6 | Dragon riding, flight, combat | ✅ done | Ride, fly, breath (R), ability (G), orders, guard/gather; `DragonGameplayTest` |
| 7 | Breeding + growth | ✅ done | Eggs, incubator, genes + mutation, growth, levels, management screen |
| 8 | Weapons, armor, magic | ✅ done | 10 legendary weapons with powers, 24 staffs (8 kinds), 2 bows, spear/tools, 5 armor sets with set bonuses; `CombatTest` |
| 9 | Structures + bosses | ⬜ | Ancient dragon models/textures are drawn; boss fights not yet |
| 10 | Interfaces, sounds, effects | ⏳ | Dragon screen done; encyclopedia, sounds, music to do |
| 11 | Multiplayer + persistence tests | ⏳ | Dragon data save/load round-trip tested |
| 12 | Final JAR | ⬜ | |

## Running the checks

```
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
./gradlew runDatagen                       # regenerate models, recipes, tags, lang
FD_TESTS=combat,gameplay xvfb-run -a ./gradlew runClientGameTest
```

`FD_TESTS` picks tests by name (`tour`, `dragons`, `gameplay`, `combat`); empty runs all. Screenshots land in
`build/run/clientGameTest/screenshots`.

## Getting the combat items in survival

| Item | How |
| --- | --- |
| Dragon Scale | Dropped by wild dragons; tamed adolescent/adult dragons shed one now and then |
| Dragonsteel Ingot | 4 Dragon Scales + Magmite Ingot (shapeless) |
| Legendary weapons | Crafted from the realm's metals + a crystal shard (see recipe book) |
| Staffs | Stick + coloured crystal shard (+ a core item per staff kind: lantern, glass bottle, aquamarine, frost shard, umbrite shard, metal ingot, celestium ingot) |
| Armor sets | Usual armor shapes from Moonsilver, Magmite (Infernal Knight), Frostite (Frost Knight), Umbrite (Void Knight) or Dragon Scales |
