package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("after EntityCat/bE", "head EntityCat/block", """
            public static final Map<Integer, MinecraftKey> bz = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("after EntityCat/bH", "head EntityCat/block", """
            public static final Map<Integer, MinecraftKey> bC = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        *///?}
        source.replace("EntityCat/a(EntityHuman, EnumHand)/equal_to", """
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) { // CraftBukkit
        """);
        source.replace("after EntityCat/PathfinderGoalTemptChance/annotation", "before EntityCat/PathfinderGoalTemptChance/d", """
                private EntityLiving chosenTarget; // CraftBukkit
        """);
        source.replace("head EntityCat/a/<init>(EntityCat, Class<T>, float, double, double)", "after EntityCat/a/<init>(EntityCat, Class<T>, float, double, double)/predicate", """
                    // Predicate predicate = IEntitySelector.e; // CraftBukkit - decompile error
        """);
        source.replace("EntityCat/a/<init>(EntityCat, Class<T>, float, double, double)/call super", """
                    super(entitycat, oclass, f, d0, d1, IEntitySelector.e::test); // CraftBukkit - decompile error
        """);
    }
}
