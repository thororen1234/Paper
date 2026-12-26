package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEnderPearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemEnderPearl/a(World, EntityHuman, EnumHand)/access abilities", """
                // CraftBukkit start - change order
                if (!world.isClientSide) {
                    EntityEnderPearl entityenderpearl = new EntityEnderPearl(world, entityhuman);

                    entityenderpearl.a(entityhuman, entityhuman.pitch, entityhuman.yaw, 0.0F, 1.5F, 1.0F);
                    if (!world.addEntity(entityenderpearl)) {
                        if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                        return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                    }
                }

        """);
        source.replace(
            //? if >= 1.12.2 {
            "after ItemEnderPearl/a(World, EntityHuman, EnumHand)/call getCooldownTracker", "after ItemEnderPearl/a(World, EntityHuman, EnumHand)/if [2/2]",
            //?} else {
            /*"after ItemEnderPearl/a(World, EntityHuman, EnumHand)/call di", "after ItemEnderPearl/a(World, EntityHuman, EnumHand)/if [2/2]",
            *///?}
            """
                // CraftBukkit end
        """);
    }
}
