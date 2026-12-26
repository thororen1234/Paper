package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EyeOfEnder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EyeOfEnder/signalTo(BlockPos)", """
                // Paper start - Change EnderEye target without changing other things
                this.signalTo(pos, true);
            }
            public void signalTo(BlockPos pos, boolean update) {
                // Paper end - Change EnderEye target without changing other things
        """);
        source.insert("before EyeOfEnder/signalTo(BlockPos)/access life", """
                if (update) { // Paper - Change EnderEye target without changing other things
        """);
        source.insert("tail EyeOfEnder/signalTo(BlockPos)", """
                } // Paper - Change EnderEye target without changing other things
        """);
        source.replace("EyeOfEnder/tick()/call discard", """
                        this.discard(this.surviveAfterDeath ? org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP : org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("EyeOfEnder/readAdditionalSaveData(CompoundTag)/call parse", """
                    // CraftBukkit start - SPIGOT-6103 summon, see also SPIGOT-5474
                    ItemStack itemStack = ItemStack.parse(this.registryAccess(), compound.getCompound("Item")).orElse(this.getDefaultItem());
                    if (!itemStack.isEmpty()) {
                        this.setItem(itemStack);
                    }
                    // CraftBukkit end
        """);
    }
}
