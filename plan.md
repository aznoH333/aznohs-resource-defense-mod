# Resource Defense

Minecraft Fabric 1.21.1 mod. The world generates resource extraction sites. A player builds a special structure on a site, activates it, and defends it against waves of enemies. If the extraction core is destroyed, the run fails. If the timer finishes, the player is rewarded resources matching the site type. Turrets and guardian posts can be placed around the node to help hold the site.

## Vision

1. **Resource nodes** generate in the world and mark extraction sites. Each node type corresponds to a resource (oak planks first; later iron, coal, and other materials). Node blocks are unbreakable so a site cannot be mined away.
2. **Extractor structure.** The player builds a special structure on top of a site. The root of that structure is the extractor. When the extractor shares the same X/Z as a node, it harvests that node.
3. **Activation and waves.** Activating the extractor starts a defense event in an extraction zone. Enemies spawn at the zone edge and attack the player or the extraction core.
4. **Success and failure.** If the extraction core dies, the process fails and no payout is granted. If the timer finishes, leftover enemies despawn and the extractor produces `node base yield * extractor yield`.
5. **Defenses.** Turrets and guardian posts are placeable around the node. They fire on or intercept attackers while a wave is running.

## Current gameplay

### Oak plank node

- Block: `resourcedefense:oak_plank_node`
- Marks an oak-plank resource site
- Unbreakable (bedrock-like hardness and resistance)
- Generates randomly in the Overworld around bedrock level, sitting just above the highest bedrock in a column
- Base yield: 64 oak planks

### Extractors

Both extractors bind to a node on the same X/Z, open the same GUI, and start a defense event on Activate.

| Extractor | Yield | Zone | Wave | Core HP | Ghosts / minute |
| --- | --- | --- | --- | --- | --- |
| Basic | 1x | 32x16x32 | 2 minutes | 50 | 10 |
| Advanced | 2x | 48x32x48 | 3 minutes | 70 | 15 |

- Oak payout: 64 with a basic extractor, 128 with an advanced extractor
- The extraction zone is an AABB centered on the extractor
- The GUI can preview the zone
- While an event is active, players cannot place or break blocks inside the zone
- Enemy spawning stops for the last 15 seconds of the event

### Defense event

- Activate spawns an extraction core at the extractor
- Debug ghosts spawn at the zone edge, preferring air blocks and falling back to solid boundary blocks
- Ghosts have custom AI updated every 10 ticks. They pick the closest player or the extraction core
- Debug ghost: 10 HP, no model, smoke particles, ignores terrain and gravity, moves about 2 blocks/second, attack range 5, projectile speed about 3 blocks/second, projectile damage 4, projectile lifetime 5 seconds
- If the core dies or the extractor is removed, the event fails, enemies despawn, and no resources are paid
- If the timer ends, remaining event entities despawn and the payout is inserted into the extractor

## Later work

- **Extractor multiblock.** Replace the single root block with a player-built structure that must be completed before activation
- **More node types.** Additional unbreakable node blocks and matching payouts
- **Real enemy models and types.** Replace `debug_ghost` with modeled enemies whose types scale with node and extractor tier
- **Turrets.** Placeable defenses that shoot wave enemies
- **Guardian posts.** Placeable posts that spawn or station defenders around the node
- **Kill-all win condition.** Optionally require every spawned enemy to be defeated instead of paying out when the timer ends
- **Balance.** Wave length, spawn counts, turret damage, and loot amounts

## Technical notes

- Target: Minecraft 1.21.1, Fabric Loader, Fabric API, Java 21
- Node types are a registry: each node block maps to the item and base yield it produces
- Extractor linking scans the column downward from the extractor at the same X and Z and binds the first resource node found
- Event state (active flag, remaining ticks, core UUID, bound node type, inventory) lives on the extractor block entity and is saved with the chunk
- Active events are also tracked server-side so zone protection and ghost targeting can find the current zone
- The extractor GUI syncs remaining ticks, node type, position, and tier through container data; Activate is a menu button click handled on the server
- Worldgen is Overworld-only: a custom feature places one node attempt per chunk with a rarity filter, at highest bedrock Y + 1
