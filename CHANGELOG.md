# Changelog

## [1.4.0]

### Fixed
- **Rails dropping off where colonists walk** (Safe Paths 2.5.1): Safe Paths turns the block an entity
  walks on into a dirt path after enough passes. A rail has no collision, so an entity walking along
  a rail line stands on the block under it; that block became a path, a dirt path is not a full block,
  and the rail lost its support and dropped as an item. MineColonies colonists walk rail lines every
  day. Safe Paths now leaves the ground under a rail alone, and likewise under other blocks that are
  walked through but need firm ground: pressure plates, redstone dust, torches, buttons, levers, signs
  and banners. Such a block never even counts passes.
  Everything else stays as Safe Paths has it: plain ground, grass, flowers, saplings and snow are
  still trampled, and unused paths are still restored. Only applied when Safe Paths is installed.

### Notes
- Same network payload as 1.3.0 (`colony_patches:module_numbers`, version `1`): 1.3.0 players can join
  a 1.4.0 server and the other way round. The Safe Paths fix only needs the server.

## [1.3.0]

### Fixed
- **The Wilden Chimera's leap with its target gone** (Ars Nouveau 5.14.0): when the chimera's target
  was gone on the tick it leapt (the player died, logged out or got out of range), its leap ram read
  the missing target's position and crashed the server (`NullPointerException` in
  `ChimeraLeapRamGoal.tick`, "Ticking entity"). The leap now ends instead, as Ars Nouveau ends any ram.
  Only applied when Ars Nouveau is installed; the chimera's other goals already check their target.

### Changed
- The log says at startup which fixes are on (or which mods they are missing), and names each class a
  fix patches when that class loads.

### Notes
- Same network payload as 1.2.0 (`colony_patches:module_numbers`, version `1`): 1.2.0 players can join
  a 1.3.0 server and the other way round. The chimera fix only needs the server.

## [1.2.0]

### Added
- **Several colonies per player**, off by default. With `severalColoniesPerPlayer = true` in
  `config/colony_patches-server.toml`, placing a new Town Hall founds another colony instead of
  offering to delete or abandon the one the player has. MineColonies' own `allowinfinitecolonies`
  does not do this. Where MineColonies asks for *the* colony of a player (`/minecolonies home`,
  commands without a colony id, a flag outside any colony) it takes one of them.

### Notes
- The Compatibility addon for MineColonies 3.58 no longer has its own Cultural Delights corn
  handler, so the corn fix has nothing to do there; Mixin logs that its target class is missing,
  which is harmless.

## [1.1.0]

### Fixed
- **Building modules numbered the same on the server and its players.** MineColonies numbers its
  building modules in the order the mods load, and a dedicated server (no client-only mods) could
  load them in another order than its players. Then the windows of some addon buildings did not
  sync, settings could reach the wrong module, and the town hall's statistics page crashed. All
  building modules are now numbered by name once loading is complete, the same on both sides.

### Changed
- Colony Patches is now needed on the server **and** on every client. It registers a required
  network payload, so a half-installed setup is refused at login with the missing mod named,
  instead of breaking colony windows.

## [1.0.0]

### Fixed
- **Farmers and Cultural Delights corn**: with MineColonies Compatibility 3.57 and Cultural Delights
  0.18, a farmer working a field of corn crashed the server (`NoClassDefFoundError` for the removed
  `CornUpperBlock`). Farmers now harvest the one-block corn as an ordinary crop and replant it. The
  fix only acts while the addon's corn handler still needs the missing class.
