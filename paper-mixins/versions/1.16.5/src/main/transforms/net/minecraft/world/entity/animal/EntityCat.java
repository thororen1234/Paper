package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityCat/bv", "head EntityCat/block", """
            public static final Map<Integer, MinecraftKey> bq = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.replace("EntityCat/b(EntityHuman, EnumHand)/equal_to", """
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) { // CraftBukkit
        """);
        source.replace("EntityCat/b/h()/call sin", """
                        // CraftBukkit start
                        EntityItem entityitem = new EntityItem(this.a.world, (double) blockposition_mutableblockposition.getX() - (double) MathHelper.sin(this.a.aA * 0.017453292F), (double) blockposition_mutableblockposition.getY(), (double) blockposition_mutableblockposition.getZ() + (double) MathHelper.cos(this.a.aA * 0.017453292F), itemstack);
                        org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.a.getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                        entityitem.world.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            continue;
                        }
                        this.a.world.addEntity(entityitem);
                        // CraftBukkit end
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
