package io.papermc.paper.transforms.net.minecraft.world.level.gameevent.vibrations;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VibrationSystem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VibrationSystem/Listener/handleGameEvent(ServerLevel, Holder<GameEvent>, GameEvent.Context, Vec3)/use BlockPos", """
                            // CraftBukkit start
                            boolean defaultCancel = !vibrationUser.canReceiveVibration(level, BlockPos.containing(pos), gameEvent, context);
                            Entity entity = context.sourceEntity();
                            org.bukkit.event.block.BlockReceiveGameEvent event1 = new org.bukkit.event.block.BlockReceiveGameEvent(org.bukkit.craftbukkit.CraftGameEvent.minecraftToBukkit(gameEvent.value()), org.bukkit.craftbukkit.block.CraftBlock.at(level, BlockPos.containing(vec3)), (entity == null) ? null : entity.getBukkitEntity());
                            event1.setCancelled(defaultCancel);
                            level.getCraftServer().getPluginManager().callEvent(event1);
                            if (event1.isCancelled()) {
                                // CraftBukkit end
        """);
    }
}
