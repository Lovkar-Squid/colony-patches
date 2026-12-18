# Colony Patches

*Small compatibility fixes for MineColonies modpacks.*

Big MineColonies packs put many addons next to each other, and now and then an update on one side
breaks something on the other. Colony Patches carries small, targeted fixes for those cases until
the mods involved fix them themselves. Each fix only acts when the broken combination is actually
loaded; with anything else the mod does nothing.

Made by **Lovkar & Claude** for NeoForge 1.21.1. It needs no other mod and adds no blocks or items,
so it is safe to add to a world and to remove again. Its one setting, several colonies per player, is
off until a server owner turns it on.

## The fixes

### Farmers and Cultural Delights corn

**Mods:** [Compatibility addon for MineColonies](https://www.curseforge.com/minecraft/mc-mods/minecolonies-compatibility)
3.57 with [Cultural Delights](https://www.curseforge.com/minecraft/mc-mods/cultural-delights) 0.18 or later.

**What went wrong:** a farmer working a field with Cultural Delights corn crashed the server
("Ticking entity", `NoClassDefFoundError: com/baisylia/culturaldelights/block/custom/CornUpperBlock`).
The Compatibility addon harvests corn as the two-block plant it was up to Cultural Delights 0.17: a
`CornBlock` with a `CornUpperBlock` on top. Cultural Delights 0.18 rebuilt corn as one `CornBlock`
with a `height` property, up to three blocks tall, and removed `CornUpperBlock`. MineColonies' worker
AI catches exceptions but not errors, so the missing class takes the whole server down.

**The fix:** the new corn is an ordinary crop for MineColonies: the bottom block at full age is the
harvest and drops the corn cobs. Colony Patches stops the addon's corn handler from asking for a
special harvest position when that handler still needs `CornUpperBlock` and the class is gone, and
MineColonies' own crop handling takes over. Farmers harvest ripe corn, the upper blocks go with the
bottom one, and they plant corn kernels again as usual. Eggplants, cucumbers and beans never went
through the broken code.

The fix checks the actual classes rather than version numbers: with the old two-block corn, or with
a future Compatibility addon whose corn handler no longer needs `CornUpperBlock`, it stays out of the
way. The log says which case applies the first time a farmer looks at corn:

```
[Colony Patches]: MineColonies Compatibility's corn handler needs CornUpperBlock, which this Cultural
Delights no longer has: farmers harvest its one-block corn as an ordinary crop
```

Reported upstream:
[MineColonies_Compatibility#203](https://github.com/gisellevonbingen-Minecraft/MineColonies_Compatibility/issues/203).

### The same building-module numbers on the server and its players

**Mods:** MineColonies with addons that bring their own buildings, played on a dedicated server.

**What went wrong:** MineColonies numbers its building modules with a counter, in the order the
mods create them, and the server and its players talk about modules by those numbers: the building
windows are synced with them, and settings, hiring and item lists are sent back with them. That
order follows the order NeoForge loads the mods in, and NeoForge fixes it only where mods depend on
each other; for the rest it follows a hash map whose order changes with the set of installed mods.
A dedicated server has no client-only mods (no Sodium, no Iris...), so it can number the modules
differently from its players. In *Lovkar's MineColonies Ultimate* 1.6.16 the server loaded Runesmith
before Voyager and Colonies at War, the players after them: 22 modules had other numbers, the windows
of those buildings never synced, settings could reach the wrong module, and opening the town hall's
statistics page crashed the game (`NullPointerException` on `WorkerBuildingModuleView.getJobDisplayName`,
with `Problem during sync: Client side does not have matching module views` in the log before it).

**The fix:** once every mod has loaded, Colony Patches numbers all building modules again by their
names, which are the same everywhere. The numbers are never saved (a building stores its modules by
name), so worlds are not touched. Both sides have to do it: Colony Patches registers a required
network payload, so a player without it cannot join a server with it (and the other way round), with
NeoForge naming the missing mod instead of colony windows breaking silently. The log shows the
module set's fingerprint, which must be the same on the server and its players:

```
[Colony Patches]: Numbered 244 MineColonies building modules by name (244 changed their number);
module set b5973defa99b - the same on the server and its players
```

### The Wilden Chimera's leap with its target gone

**Mods:** [Ars Nouveau](https://www.curseforge.com/minecraft/mc-mods/ars-nouveau) 5.14.0.

**What went wrong:** the Wilden Chimera (`ars_nouveau:wilden_boss`) crashed the server ("Ticking
entity", `NullPointerException: Cannot invoke "LivingEntity.getX()" because the return value of
"WildenChimera.getTarget()" is null` at `ChimeraLeapRamGoal.tick(ChimeraLeapRamGoal.java:74)`). Its
leap ram crouches for 20 ticks and then jumps at its target. When the target is gone on the tick of
the jump - the player died, logged out or got out of range - the goal notices and ends the ram, but
then carries on and reads the target's position for the jump anyway.

**The fix:** when the chimera's target is gone (none, or no longer alive), the leap ram ends once, the
way it ends a ram without a target itself (Ars Nouveau's own `endRam()`), and skips the rest of that
tick; and it tells the chimera's goal selector that it cannot go on, so it is stopped before its next
tick. A leap at a living target is unchanged. Only applied when Ars Nouveau is installed; the log says
so at startup, and again when the goal's class loads (at the latest when the first chimera appears):

```
[Colony Patches]: Fix arsnouveau.ChimeraLeapRamGoalMixin is on
[Colony Patches]: Fix arsnouveau.ChimeraLeapRamGoalMixin applied to
com.hollingsworth.arsnouveau.common.entity.goal.chimera.ChimeraLeapRamGoal
```

Every goal in Ars Nouveau 5.14.0's `common/entity/goal/chimera/` was checked in its bytecode for a
target read without a check:

| Goal | Target read without a check |
| --- | --- |
| `ChimeraLeapRamGoal` | yes: the jump, line 74 - guarded by Colony Patches |
| `ChimeraRamGoal` | no: every read follows a null check in the same tick |
| `ChimeraDiveGoal` | no |
| `ChimeraSpikeGoal` | no |
| `ChimeraRageGoal` | no (only in `start()`, after a null check) |
| `ChimeraSummonGoal` | does not use the target |
| `WildenSummon` (the Wilden Hunter's) | no |

Tested headless on a dedicated server with Ars Nouveau 5.14.0 (and curios and geckolib, which it
needs); 1.3.0 also with the full server set of *Lovkar's MineColonies Ultimate* 1.6.53. A test mod
spawns a Wilden Chimera, starts its own leap ram at a target, ticks it through the 20-tick crouch and
then takes the target away:

| Target taken away just before the jump | Colony Patches 1.2.0 | Colony Patches 1.3.0 |
| --- | --- | --- |
| cleared, the goal ticked 3 times | `NullPointerException` at `ChimeraLeapRamGoal.java:74` on every tick | no exception, the leap ended |
| cleared, the chimera's goal selector ticked | the same exception through `GoalSelector.tickRunningGoals` - the crash | no exception, the goal stopped |
| killed (still the target, no longer alive) | the chimera leaps at the dead target | no leap, the goal ended |

### Safe Paths and the rails

**Mods:** [Safe Paths](https://www.curseforge.com/projects/1600734) 2.5.1.

**What went wrong:** on a server where MineColonies colonists walk along rail lines, the rails
dropped off as items, one after another. Safe Paths turns the block an entity walks on into a dirt
path once enough path creators (players and, with MineColonies, citizens) have passed it. A rail has
no collision, so a colonist walking along a rail stands on the block under it, and that block became a
path. A dirt path is only 15/16 of a block high, a rail needs a full top face to stay up, so the
neighbour update that follows the conversion removed it. Safe Paths only checks that the new path can
survive; it does not look at what is on top.

**The fix:** Colony Patches stops Safe Paths from counting passes on a block that has a rail on it. The
same goes for blocks you walk through that need firm ground just as much: pressure plates, redstone
dust, torches, buttons, levers, signs and banners. Dirt or grass under them stays as it is, and the
block on top stays where it is. Nothing else in Safe Paths changes: plain ground, ground with short
grass, snow, flowers, saplings or crops on it still becomes a path, paths are still restored when
unused, and none of its settings or commands is touched. Only applied when Safe Paths is installed; the
log says so at startup, and again when its class loads:

```
[Colony Patches]: Fix safepaths.PathCreationEventMixin is on
[Colony Patches]: Fix safepaths.PathCreationEventMixin applied to com.ahmetakif.safepaths.PathCreationEvent
```

The fix runs on the server only. Rails that already fell off are not brought back.

Tested headless on a dedicated server with Safe Paths 2.5.1. A test mod walks a player-like entity back
and forth over a block 25 times, the way Safe Paths counts passes, in eight cases:

| Ground and what is on it | Safe Paths alone | With Colony Patches 1.4.0 |
| --- | --- | --- |
| dirt, rail | dirt path, the rail is gone | unchanged |
| grass block, rail | dirt path, the rail is gone | unchanged |
| dirt, stone pressure plate | unchanged (vanilla keeps a dirt path from forming under a plate) | unchanged |
| dirt, redstone dust | dirt path, the dust is gone | unchanged |
| dirt, torch | dirt path, the torch is gone | unchanged |
| dirt, nothing on it | dirt path | dirt path |
| grass block, short grass | dirt path | dirt path |
| grass block, poppy | dirt path | dirt path |

## Option: several colonies per player

MineColonies lets a player own one colony. Placing a second Town Hall only offers to delete or
abandon the first, and its own `allowinfinitecolonies` setting does not change that (it only adds the
abandon button). With Colony Patches, a server owner can allow it in
`config/colony_patches-server.toml`:

```toml
[colonies]
	severalColoniesPerPlayer = true
```

Then a new Town Hall founds another colony, owned by the same player, next to the ones they have.
Every colony keeps its own citizens, buildings and permissions. Where MineColonies asks for *the*
colony of a player - `/minecolonies home`, colony commands without a colony id, a flag placed
outside any colony - it takes one of them. Off by default.

Tested headless: one player confirms the founding of three Town Halls 400 blocks apart. With the
setting off (or with Colony Patches 1.1.0) only the first becomes a colony; with it on, all three do,
each owned by that player.

## How it was tested

On a dedicated server with the server-side mods of *Lovkar's MineColonies Ultimate*: a colony with
a farmer and a field of 24 ripe plants (`tools/harness`).

| Field | Without Colony Patches | With Colony Patches |
| --- | --- | --- |
| Ripe corn | the server crashes as soon as the farmer looks at the field | all 24 harvested (44-51 cobs), replanted, no corn blocks left hanging |
| Ripe eggplants, cucumbers, beans | all harvested | all harvested |

## Install

Drop the jar into `mods/` **on the server and on every client** (single player runs a server too).
The corn fix does nothing in a game without the mods it patches; the module numbering does nothing
without MineColonies; the chimera fix does nothing without Ars Nouveau; the rail fix does nothing
without Safe Paths.

A 1.3.0 player can join a 1.4.0 server and a 1.4.0 player a 1.3.0 server: both register the same
network payload (`colony_patches:module_numbers`, version `1`), the same settings and the same module
numbering. The chimera fix and the rail fix run on the server only, so updating the server to 1.4.0
is enough for them; players may keep 1.3.0 until they update.

## Building

See [BUILDING.md](BUILDING.md).

## License

GPL-3.0-or-later; see [LICENSE](LICENSE).
