# Fake Players Excluded from Server Capacity Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make `max-players` limit real players only while keeping SiliconeDolls fake players fully registered and visible.

**Architecture:** Add a focused real-player counter and wrap only the `List.size()` invocation inside `PlayerList.canPlayerLogin`. Keep the underlying player list unchanged so all other vanilla and SiliconeDolls behavior remains intact, then publish the change as SiliconeDolls 1.0.1 and deploy it as a server-only hotfix that preserves the existing client policy.

**Tech Stack:** Java 25, NeoForge 26.2.0.25-beta, Sponge Mixin/MixinExtras, JUnit Jupiter 5, Objenesis, Gradle ModDev, Bash deployment tooling

---

### Task 1: Add an executable capacity-counting regression test

**Files:**
- Modify: `gradle/scripts/dependencies.gradle`
- Modify: `build.gradle`
- Create: `src/test/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacityTest.java`

- [ ] **Step 1: Add test-only dependencies**

Replace the empty dependency block in `gradle/scripts/dependencies.gradle` with:

```groovy
dependencies {
    testImplementation platform('org.junit:junit-bom:5.11.4')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testImplementation 'org.objenesis:objenesis:3.4'
}
```

- [ ] **Step 2: Enable JUnit Platform**

Append this focused test configuration to `build.gradle`:

```groovy
tasks.named('test', Test).configure {
    useJUnitPlatform()
}
```

- [ ] **Step 3: Write the failing behavior test**

Create `src/test/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacityTest.java`:

```java
package dev.anvilcraft.rg.sd.mixin;

import dev.anvilcraft.rg.sd.entity.FakePlayer;
import net.minecraft.server.level.ServerPlayer;
import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerCapacityTest {
    private final ObjenesisStd objenesis = new ObjenesisStd();

    @Test
    void countsOnlyRealPlayers() {
        ServerPlayer realOne = objenesis.newInstance(ServerPlayer.class);
        ServerPlayer realTwo = objenesis.newInstance(ServerPlayer.class);
        FakePlayer fakeOne = objenesis.newInstance(FakePlayer.class);
        FakePlayer fakeTwo = objenesis.newInstance(FakePlayer.class);

        assertEquals(
            2,
            PlayerCapacity.countRealPlayers(List.of(fakeOne, realOne, fakeTwo, realTwo))
        );
    }

    @Test
    void handlesNoRealPlayers() {
        FakePlayer fake = objenesis.newInstance(FakePlayer.class);

        assertEquals(0, PlayerCapacity.countRealPlayers(List.of(fake)));
        assertEquals(0, PlayerCapacity.countRealPlayers(List.of()));
    }

    @Test
    void fourFakePlayersDoNotReduceEightRealSlots() {
        List<ServerPlayer> players = new ArrayList<>();
        for (int index = 0; index < 4; index++) {
            players.add(objenesis.newInstance(FakePlayer.class));
        }
        for (int index = 0; index < 8; index++) {
            players.add(objenesis.newInstance(ServerPlayer.class));
        }

        assertEquals(8, PlayerCapacity.countRealPlayers(players));
    }
}
```

- [ ] **Step 4: Run the test and verify the missing implementation failure**

Run:

```bash
CI_BUILD=false ./gradlew-curl test --tests dev.anvilcraft.rg.sd.mixin.PlayerCapacityTest --no-daemon
```

Expected: compilation fails because `PlayerCapacity` does not exist.

### Task 2: Exclude fake players only from the server-full comparison

**Files:**
- Create: `src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacity.java`
- Modify: `src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerListMixin.java`
- Test: `src/test/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacityTest.java`

- [ ] **Step 1: Implement the focused counter**

Create `src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacity.java`:

```java
package dev.anvilcraft.rg.sd.mixin;

import dev.anvilcraft.rg.sd.entity.FakePlayer;
import net.minecraft.server.level.ServerPlayer;

final class PlayerCapacity {
    private PlayerCapacity() {
    }

    static int countRealPlayers(Iterable<? extends ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (!(player instanceof FakePlayer)) {
                count++;
            }
        }
        return count;
    }
}
```

- [ ] **Step 2: Wrap the exact vanilla capacity count**

Add `java.util.List` to the imports in `PlayerListMixin.java`, then add this handler alongside the existing network-handler wrapper:

```java
    @WrapOperation(
        method = "canPlayerLogin",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;size()I",
            ordinal = 0
        )
    )
    private int excludeFakePlayersFromCapacity(
        List<ServerPlayer> players,
        Operation<Integer> original
    ) {
        return PlayerCapacity.countRealPlayers(players);
    }
```

Do not alter `getPlayerCount`, `/list`, `placeNewPlayer`, or the backing `players` collection.

- [ ] **Step 3: Run the focused tests**

Run:

```bash
CI_BUILD=false ./gradlew-curl test --tests dev.anvilcraft.rg.sd.mixin.PlayerCapacityTest --no-daemon
```

Expected: both tests pass.

- [ ] **Step 4: Build and validate mixin application metadata**

Run:

```bash
CI_BUILD=false ./gradlew-curl clean test build --no-daemon
unzip -t build/libs/SiliconeDolls-neoforge-26.2-1.0.0.jar
javap -classpath build/libs/SiliconeDolls-neoforge-26.2-1.0.0.jar \
  -p dev.anvilcraft.rg.sd.mixin.PlayerCapacity
```

Expected: Gradle succeeds, the JAR is valid, and `javap` prints `countRealPlayers`.

- [ ] **Step 5: Commit the behavior change in the SiliconeDolls submodule**

```bash
git add build.gradle gradle/scripts/dependencies.gradle \
  src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacity.java \
  src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerListMixin.java \
  src/test/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacityTest.java
git commit -m "fix: exclude fake players from server capacity"
```

### Task 3: Publish an immutable SiliconeDolls 1.0.1 artifact

**Files:**
- Modify: `gradle.properties`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/tools/build-silicone-dolls.sh`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/.github/workflows/release.yml`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/tools/build-ci-release.sh`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/tools/verify-release.sh`

- [ ] **Step 1: Bump the mod version**

Change the `mod_version` line in `gradle.properties` to:

```properties
mod_version=1.0.1
```

- [ ] **Step 2: Update parent pipeline filename and metadata checks**

Replace every active pipeline reference to:

```text
SiliconeDolls-neoforge-26.2-1.0.0.jar
```

with:

```text
SiliconeDolls-neoforge-26.2-1.0.1.jar
```

in the four parent files listed above. In `tools/build-silicone-dolls.sh`, also change the metadata assertion to:

```bash
grep -Fq 'version = "1.0.1"' <<<"$metadata" || {
  echo "SiliconeDolls artifact has the wrong version" >&2
  exit 1
}
```

Extend its required-entry loop with:

```bash
  dev/anvilcraft/rg/sd/mixin/PlayerCapacity.class \
```

- [ ] **Step 3: Build the new immutable artifact directly**

Run from the SiliconeDolls repository:

```bash
CI_BUILD=false ./gradlew-curl clean test build --no-daemon
jar=build/libs/SiliconeDolls-neoforge-26.2-1.0.1.jar
test -f "$jar"
unzip -t "$jar"
shasum -a 256 "$jar"
```

Expected: all tests pass and the final command prints one concrete SHA-256 value.

- [ ] **Step 4: Commit the version bump in the submodule**

```bash
git add gradle.properties
git commit -m "build: release SiliconeDolls 1.0.1"
```

### Task 4: Pin the new server-only artifact in the parent repository

**Files:**
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/manifests/source-inventory.tsv`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/manifests/server-mods.tsv`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/pack/server/mods.lock.tsv`
- Modify: `/Users/nkanf/NeoMCServer-longsur-core/projects/vendor/silicone-dolls` gitlink
- Modify: parent pipeline files from Task 3

- [ ] **Step 1: Replace the three pinned inventory rows**

Compute and print the three exact replacement rows:

```bash
new_sha="$(shasum -a 256 projects/vendor/silicone-dolls/build/libs/SiliconeDolls-neoforge-26.2-1.0.1.jar | awk '{print $1}')"
printf 'local-silicone-dolls\tport/minecraft-26.2\tSiliconeDolls-neoforge-26.2-1.0.1.jar\t%s\t跨维度持久假人\n' "$new_sha"
printf 'local-silicone-dolls\tport/minecraft-26.2\tSiliconeDolls-neoforge-26.2-1.0.1.jar\t%s\tserver\t跨维度持久假人\ttrue\n' "$new_sha"
```

Use `apply_patch` to put the five-column output into
`manifests/source-inventory.tsv` and the seven-column output into both
`manifests/server-mods.tsv` and `pack/server/mods.lock.tsv`.

- [ ] **Step 2: Stage through the canonical retrying builder**

Run from the parent repository:

```bash
LONGSUR_MOD_SOURCE=/Users/nkanf/NeoMCServer/artifacts/mods \
  tools/build-silicone-dolls.sh
```

Expected: it reports `SiliconeDolls-neoforge-26.2-1.0.1.jar`, prints the same SHA, and exits successfully.

- [ ] **Step 3: Validate the complete inventories**

```bash
LONGSUR_MOD_SOURCE=/Users/nkanf/NeoMCServer/artifacts/mods \
  tools/validate-layout.sh
```

Expected: `neolongsur layout validation passed`.

- [ ] **Step 4: Commit the parent pin and submodule revision**

```bash
git add .github/workflows/release.yml manifests/source-inventory.tsv \
  manifests/server-mods.tsv pack/server/mods.lock.tsv \
  projects/vendor/silicone-dolls tools/build-ci-release.sh \
  tools/build-silicone-dolls.sh tools/verify-release.sh
git commit -m "fix: preserve real-player slots for fake players"
```

### Task 5: Validate the dedicated-server artifact before deployment

**Files:**
- Verify: `/Users/nkanf/NeoMCServer/artifacts/mods/SiliconeDolls-neoforge-26.2-1.0.1.jar`
- Verify: server runtime logs generated by the NeoForge run configuration

- [ ] **Step 1: Inspect the packaged mixin and implementation classes**

```bash
jar=/Users/nkanf/NeoMCServer/artifacts/mods/SiliconeDolls-neoforge-26.2-1.0.1.jar
unzip -Z1 "$jar" | rg 'PlayerListMixin.class|PlayerCapacity.class|silicone_dolls.mixins.json'
unzip -p "$jar" silicone_dolls.mixins.json | rg 'PlayerListMixin|"required": true|"defaultRequire": 1'
```

Expected: all three entries and all three required mixin settings are present.

- [ ] **Step 2: Start the dedicated-server development run**

Run from the SiliconeDolls repository:

```bash
CI_BUILD=false ./gradlew-curl runServer --no-daemon
```

Accept the EULA in the generated `run/eula.txt` if this isolated development
directory has not been initialized, then rerun. Wait for `Done (` and issue
`stop` on standard input.

Expected: no mixin injection failure, SiliconeDolls initializes, and the server exits cleanly.

- [ ] **Step 3: Verify that only the intended admission method is targeted**

```bash
rg -n -C 4 'method = "canPlayerLogin"|countRealPlayers' \
  src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerListMixin.java \
  src/main/java/dev/anvilcraft/rg/sd/mixin/PlayerCapacity.java
```

Expected: the wrapper targets only `canPlayerLogin`; no global player-count method is modified.

### Task 6: Deploy as a server-only hotfix and verify health

**Files:**
- Deploy: `/Users/nkanf/NeoMCServer/artifacts/mods/SiliconeDolls-neoforge-26.2-1.0.1.jar`
- Remote staging: `/srv/neolongsur/incoming/0.2.3-server.1`
- Preserve: `/srv/neolongsur/current/config/longsur-core/server-policy.json`

- [ ] **Step 1: Confirm the live baseline and save the world**

```bash
ssh neolongsur 'cat /srv/neolongsur/ACTIVE_RELEASE; systemctl is-active neolongsur.service'
ssh neolongsur 'sudo python3 - <<'"'"'PY'"'"'
import importlib.util
p = "/srv/neolongsur/incoming/0.2.3/.longsur/neolongsur-maintenance.py"
spec = importlib.util.spec_from_file_location("maintenance", p)
maintenance = importlib.util.module_from_spec(spec)
spec.loader.exec_module(maintenance)
password = open("/etc/neolongsur-console/rcon-password").read().strip()
rcon = maintenance.Rcon("127.0.0.1", 25575, password, timeout=20)
try:
    print(rcon.command("save-all flush"))
finally:
    rcon.close()
PY'
ssh neolongsur "sudo python3 /srv/neolongsur/incoming/0.2.3/.longsur/neolongsur-maintenance.py \
  --host 127.0.0.1 --port 25575 \
  --password-file /etc/neolongsur-console/rcon-password \
  --release-id 0.2.3-server.1"
```

Expected: active baseline is `0.2.3`, service is active, players receive the
normal maintenance countdown, the world is saved, and players are disconnected
with the maintenance reason.

- [ ] **Step 2: Create a complete server-only incoming release from the active runtime**

Run this exact remote preparation command:

```bash
ssh neolongsur '
set -eu
src=/srv/neolongsur/current
dst=/srv/neolongsur/incoming/0.2.3-server.1
sudo rm -rf "$dst"
sudo install -d -o nkanf -g nkanf "$dst"
for path in mods libraries config/longsur-core config/voicechat config/openallay \
            .longsur/updater .longsur/credentials; do
  install -d "$dst/$path"
  rsync -a "$src/$path/" "$dst/$path/"
done
for file in run.sh server.jar user_jvm_args.txt unix_args.txt win_args.txt whitelist.json; do
  test ! -e "$src/$file" || cp -a "$src/$file" "$dst/$file"
done
rm -f "$dst"/mods/SiliconeDolls-neoforge-26.2-*.jar
'
```

- [ ] **Step 3: Upload the new JAR and activate with automatic rollback**

```bash
rsync -az --checksum -e 'ssh -o ConnectTimeout=15' \
  /Users/nkanf/NeoMCServer/artifacts/mods/SiliconeDolls-neoforge-26.2-1.0.1.jar \
  neolongsur:/srv/neolongsur/incoming/0.2.3-server.1/mods/
ssh neolongsur 'sudo /usr/local/sbin/neolongsur-activate 0.2.3-server.1'
```

Expected: activation succeeds. If startup health fails, `neolongsur-activate`
automatically restores the previous mods and runtime before returning failure.

- [ ] **Step 4: Verify policy preservation, fake-player restoration, and performance**

```bash
ssh neolongsur '
set -eu
test "$(cat /srv/neolongsur/ACTIVE_RELEASE)" = "0.2.3-server.1"
grep -Eq '"releaseId"[[:space:]]*:[[:space:]]*"0.2.3"' /srv/neolongsur/current/config/longsur-core/server-policy.json
systemctl is-active neolongsur.service
journalctl -u neolongsur.service -n 350 --no-pager | grep -F "Done (" | tail -1
ls -1 /srv/neolongsur/current/mods/SiliconeDolls-neoforge-26.2-1.0.1.jar
'
nc -vz 43.248.3.147 20266
```

Then query RCON with the repository helper for `list`, `tick query`, and `tps`.
Expected: the four resident fake players return, `/list` still displays them,
target tick rate is 20, TPS is 20, and the public port accepts connections.

- [ ] **Step 5: Record final evidence**

Capture the submodule commit, parent commit, JAR SHA-256, active release marker,
startup `Done (` line, `/list`, and TPS output in the handoff. Do not publish a
client manifest or client archive for this server-only hotfix.
