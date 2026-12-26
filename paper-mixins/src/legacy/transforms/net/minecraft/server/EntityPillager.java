package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityPillager/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        //? if < 1.15.2 {
        /*source.replace("after EntityPillager/isTypeNotPersistent(double)/d0", "tail EntityPillager/isTypeNotPersistent(double)", """
                return super.isTypeNotPersistent(d0) && this.getInventory() != null && this.getInventory().isNotEmpty(); // CraftBukkit - null in constructor
        """);
        *///?}
    }
}
