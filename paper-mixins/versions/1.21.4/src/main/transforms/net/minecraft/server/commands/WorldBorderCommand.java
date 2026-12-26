package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorderCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldBorderCommand/setDamageBuffer(CommandSourceStack, float)", "after WorldBorderCommand/setDamageBuffer(CommandSourceStack, float)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/setDamageAmount(CommandSourceStack, float)", "after WorldBorderCommand/setDamageAmount(CommandSourceStack, float)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/setWarningTime(CommandSourceStack, int)", "after WorldBorderCommand/setWarningTime(CommandSourceStack, int)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/setWarningDistance(CommandSourceStack, int)", "after WorldBorderCommand/setWarningDistance(CommandSourceStack, int)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/getSize(CommandSourceStack)", "after WorldBorderCommand/getSize(CommandSourceStack)/size", """
                double size = source.getLevel().getWorldBorder().getSize(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/setCenter(CommandSourceStack, Vec2)", "after WorldBorderCommand/setCenter(CommandSourceStack, Vec2)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
        source.replace("head WorldBorderCommand/setSize(CommandSourceStack, double, long)", "after WorldBorderCommand/setSize(CommandSourceStack, double, long)/worldBorder", """
                WorldBorder worldBorder = source.getLevel().getWorldBorder(); // CraftBukkit
        """);
    }
}
