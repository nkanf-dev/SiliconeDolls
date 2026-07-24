package dev.anvilcraft.rg.sd.compat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.jetbrains.annotations.NotNull;

public final class PermissionRule {
    private PermissionRule() {
    }

    public static boolean hasPermission(String rule, @NotNull CommandSourceStack source) {
        return switch (rule) {
            case "0" -> Commands.LEVEL_ALL.check(source.permissions());
            case "1" -> Commands.LEVEL_MODERATORS.check(source.permissions());
            case "ops", "2" -> Commands.LEVEL_GAMEMASTERS.check(source.permissions());
            case "3" -> Commands.LEVEL_ADMINS.check(source.permissions());
            case "4" -> Commands.LEVEL_OWNERS.check(source.permissions());
            case "true", "TRUE" -> true;
            default -> false;
        };
    }
}
