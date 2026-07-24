package dev.anvilcraft.rg.sd;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class SiliconeDollsConfig {
    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.ConfigValue<String> COMMAND_PLAYER;
    private static final ModConfigSpec.ConfigValue<String> COMMAND_BOT;
    private static final ModConfigSpec.BooleanValue ALLOW_LISTING_FAKE_PLAYERS;
    private static final ModConfigSpec.BooleanValue ALLOW_SPAWNING_OFFLINE_PLAYERS;
    private static final ModConfigSpec.BooleanValue OPEN_FAKE_PLAYER_INVENTORY;
    private static final ModConfigSpec.ConfigValue<String> OPEN_REAL_PLAYER_INVENTORY;
    private static final ModConfigSpec.ConfigValue<String> OPEN_FAKE_PLAYER_ENDER_CHEST;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_RESIDENT;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_RELOAD_ACTION;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_AUTO_REPLENISHMENT;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_AUTO_REPLENISHMENT_FROM_SHULKER_BOX;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_AUTO_FISH;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_AUTO_REPLACE_TOOL;
    private static final ModConfigSpec.ConfigValue<String> FAKE_PLAYER_NAME_PREFIX;
    private static final ModConfigSpec.ConfigValue<String> FAKE_PLAYER_NAME_SUFFIX;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER_SPAWN_NO_KNOCKBACK;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        List<String> permissionRules = List.of("ops", "true", "false", "0", "1", "2", "3", "4");
        List<String> enderChestRules = List.of("true", "false", "ender_chest");

        builder.push("commands");
        COMMAND_PLAYER = builder
            .comment("Permission rule for /player: ops, true, false, or level 0-4.")
            .define("player", "ops", value -> value instanceof String text && permissionRules.contains(text));
        COMMAND_BOT = builder
            .comment("Permission rule for /bot: ops, true, false, or level 0-4.")
            .define("bot", "ops", value -> value instanceof String text && permissionRules.contains(text));
        builder.pop();

        builder.push("players");
        ALLOW_LISTING_FAKE_PLAYERS = builder.define("allowListingFakePlayers", false);
        ALLOW_SPAWNING_OFFLINE_PLAYERS = builder
            .comment("Allow /player to create names that are not present in the profile service.")
            .define("allowSpawningOfflinePlayers", true);
        OPEN_FAKE_PLAYER_INVENTORY = builder.define("openFakePlayerInventory", false);
        OPEN_REAL_PLAYER_INVENTORY = builder
            .define(
                "openRealPlayerInventory",
                "false",
                value -> value instanceof String text && permissionRules.contains(text)
            );
        OPEN_FAKE_PLAYER_ENDER_CHEST = builder
            .define(
                "openFakePlayerEnderChest",
                "false",
                value -> value instanceof String text && enderChestRules.contains(text)
            );
        FAKE_PLAYER_RESIDENT = builder
            .comment("Restore fake players after a server restart.")
            .define("fakePlayerResident", true);
        FAKE_PLAYER_RELOAD_ACTION = builder
            .comment("Restore continuous and interval actions with resident fake players.")
            .define("fakePlayerReloadAction", true);
        FAKE_PLAYER_SPAWN_NO_KNOCKBACK = builder.define("fakePlayerSpawnNoKnockback", false);
        FAKE_PLAYER_NAME_PREFIX = builder.define("fakePlayerNamePrefix", "#none");
        FAKE_PLAYER_NAME_SUFFIX = builder.define("fakePlayerNameSuffix", "#none");
        builder.pop();

        builder.push("automation");
        FAKE_PLAYER_AUTO_REPLENISHMENT = builder.define("fakePlayerAutoReplenishment", false);
        FAKE_PLAYER_AUTO_REPLENISHMENT_FROM_SHULKER_BOX =
            builder.define("fakePlayerAutoReplenishmentFromShulkerBox", false);
        FAKE_PLAYER_AUTO_FISH = builder.define("fakePlayerAutoFish", false);
        FAKE_PLAYER_AUTO_REPLACE_TOOL = builder.define("fakePlayerAutoReplaceTool", false);
        builder.pop();

        SPEC = builder.build();
    }

    private SiliconeDollsConfig() {
    }

    public static void apply() {
        SiliconeDollsServerRules.commandPlayer = COMMAND_PLAYER.get();
        SiliconeDollsServerRules.commandBot = COMMAND_BOT.get();
        SiliconeDollsServerRules.allowListingFakePlayers = ALLOW_LISTING_FAKE_PLAYERS.get();
        SiliconeDollsServerRules.allowSpawningOfflinePlayers = ALLOW_SPAWNING_OFFLINE_PLAYERS.get();
        SiliconeDollsServerRules.openFakePlayerInventory = OPEN_FAKE_PLAYER_INVENTORY.get();
        SiliconeDollsServerRules.openRealPlayerInventory = OPEN_REAL_PLAYER_INVENTORY.get();
        SiliconeDollsServerRules.openFakePlayerEnderChest = OPEN_FAKE_PLAYER_ENDER_CHEST.get();
        SiliconeDollsServerRules.fakePlayerResident = FAKE_PLAYER_RESIDENT.get();
        SiliconeDollsServerRules.fakePlayerReloadAction = FAKE_PLAYER_RELOAD_ACTION.get();
        SiliconeDollsServerRules.fakePlayerAutoReplenishment = FAKE_PLAYER_AUTO_REPLENISHMENT.get();
        SiliconeDollsServerRules.fakePlayerAutoReplenishmentFromShulkerBox =
            FAKE_PLAYER_AUTO_REPLENISHMENT_FROM_SHULKER_BOX.get();
        SiliconeDollsServerRules.fakePlayerAutoFish = FAKE_PLAYER_AUTO_FISH.get();
        SiliconeDollsServerRules.fakePlayerAutoReplaceTool = FAKE_PLAYER_AUTO_REPLACE_TOOL.get();
        SiliconeDollsServerRules.fakePlayerNamePrefix = FAKE_PLAYER_NAME_PREFIX.get();
        SiliconeDollsServerRules.fakePlayerNameSuffix = FAKE_PLAYER_NAME_SUFFIX.get();
        SiliconeDollsServerRules.fakePlayerSpawnNoKnockback = FAKE_PLAYER_SPAWN_NO_KNOCKBACK.get();
    }
}
