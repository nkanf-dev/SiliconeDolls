# Fake Players Excluded from Server Capacity Design

## Goal

Treat `max-players` as the maximum number of real players. SiliconeDolls fake
players remain fully registered with Minecraft, but they do not consume real
player login slots and have no separate quantity limit.

## Scope

This change is contained in the NeoForge 26.2 SiliconeDolls port. It changes
only the server-full admission decision. It does not change fake-player
creation, persistence, ticking, dimension travel, visibility, command output,
tab-list behavior, whitelist behavior, bans, or duplicate-login handling.

## Design

Extend the existing `PlayerListMixin` at the exact capacity comparison inside
`PlayerList.canPlayerLogin(SocketAddress, NameAndId)`. Replace the list size
used by that comparison with the number of entries that are not instances of
`FakePlayer`.

The underlying `PlayerList.players` collection remains unchanged. This keeps
fake players visible to `/list`, status queries, tab-list packets, lifecycle
hooks, ticking, and persistence. Only the value supplied to the vanilla
`players.size() >= getMaxPlayers()` check changes.

The mixin must target only the size invocation used by `canPlayerLogin`; it
must not globally redefine `PlayerList.getPlayerCount()` or alter every
`List.size()` call in `PlayerList`.

## Admission Semantics

- With fewer than `max-players` real players, another real player may join no
  matter how many fake players are loaded.
- At exactly `max-players` real players, the next real player receives the
  normal `multiplayer.disconnect.server_full` result unless vanilla grants a
  player-limit bypass.
- Fake-player spawning and resident restoration do not depend on available
  real-player slots.
- Fake players continue to appear in `/list` and other normal player views.

## Failure Behavior

The injection is required. If a future Minecraft or NeoForge update changes
the targeted capacity expression, mixin application must fail during startup
or validation instead of silently reverting to fake players consuming slots.
No fallback reimplementation of whitelist, ban, IP-ban, or bypass policy is
introduced.

## Verification

Automated verification will cover the real-player counting helper and inspect
the built JAR for the required mixin metadata and classes. A dedicated-server
smoke test will verify that SiliconeDolls still loads and restores fake
players.

Runtime acceptance will verify these cases:

1. Four fake players plus eight real players are accepted with
   `max-players=8`.
2. A ninth non-bypassing real player is rejected as full.
3. Adding or removing fake players does not change the available real-player
   slot count.
4. `/list`, fake-player commands, cross-dimension operation, and resident
   restoration continue to include and operate on fake players.

## Deployment

Build a new deterministic SiliconeDolls server JAR, update its pinned checksum
in the parent release inventory, run the complete server build and smoke tests,
then deploy it as a server-only update using the normal maintenance warning,
world save, restart, and health checks. No client update is required because
SiliconeDolls is server-only.
