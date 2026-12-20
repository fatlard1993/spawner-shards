# Spawner Shards

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/spawner-shards"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

A spawner is a thing you can take with you, in pieces.

![Nine spawner shards filling a crafting table, and the spawner they make](screenshots/shards-to-spawner.png)

## Features

- **Spawners break into shards**: 1-2 with any pickaxe, 2-4 with Silk Touch, and Fortune adds up to its level on top of the plain roll (1-3, 1-4, 1-5). Nine shards, filling a crafting table, build a spawner back, so careless mining loses ground.
- **Silk Touch and Fortune buy different things**: they can never share a pickaxe, so they are a real choice. Silk Touch raises the floor and never leaves you with one shard; Fortune leaves the floor alone and raises the ceiling.
- **Crafted spawners start blank**: a spawner built from shards spawns nothing until you tell it what to spawn.
- **A mob head sets it**: right-click a spawner holding a skeleton skull, wither skeleton skull, zombie head, creeper head, piglin head or dragon head and the spawner takes that mob. The head is spent the way a spawn egg would be, but only on a spawner, never a trial spawner, and only for a player who could build there, so adventure mode cannot. Sneak to place the head as a block instead.
- **A dragon spawner fires once**: the spawner is spent and blows apart the moment it produces its dragon. A dragon head buys one dragon where and when you want it, not a dragon farm, and whoever stands nearest the cage as it goes earns the challenge One Dragon, Your Choosing.
- **The player head is left out**: it names a person, not a mob, and there is nothing behind it to spawn.
- **In [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions)'s Guess who**, spawner shards can be drawn as one of the suspects.

## For server owners

### Pandorical

Spawner Shards goes on the server only, with [Fabric API](https://modrinth.com/mod/fabric-api), and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there and on every player's client**: the shards are a new item, and a client without Pandorical has no entry for them.

### Development

Installing and the art pipeline are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
