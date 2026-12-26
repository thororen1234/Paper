package io.papermc.paper.transforms.net.minecraft.world.level.gameevent.vibrations;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VibrationSystem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VibrationSystem/Data/call fieldOf", """
                            VibrationSelector.CODEC.optionalFieldOf("selector").xmap(o -> o.orElseGet(VibrationSelector::new), Optional::of).forGetter(VibrationSystem.Data::getSelectionStrategy), // Paper - fix MapLike spam for missing "selector" in 1.19.2
        """);
        source.replace("VibrationSystem/Listener/handleGameEvent(ServerLevel, Holder<GameEvent>, GameEvent.Context, Vec3)/call containing", """
                    // CraftBukkit start
                    boolean defaultCancel = !user.canReceiveVibration(level, BlockPos.containing(sourcePosition), event, context);
                    Entity entity = context.sourceEntity();
                    org.bukkit.event.block.BlockReceiveGameEvent event1 = new org.bukkit.event.block.BlockReceiveGameEvent(org.bukkit.craftbukkit.CraftGameEvent.minecraftHolderToBukkit(event), org.bukkit.craftbukkit.block.CraftBlock.at(level, BlockPos.containing(destination)), (entity == null) ? null : entity.getBukkitEntity());
                    event1.setCancelled(defaultCancel);
                    level.getCraftServer().getPluginManager().callEvent(event1);
                    if (event1.isCancelled()) {
                        // CraftBukkit end
        """);
    }
}
