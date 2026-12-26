package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPanda implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.entity.EntityTargetEvent; // CraftBukkit
        """);
        source.insert("after EntityPanda/eV()/call eL", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper
        """);
        source.insert("after EntityPanda/eV()/call jump", """
                        } else { this.setJumping(false); } // Paper - setJumping(false) stops a potential loop
        """);
        source.replace("before EntityPanda/a(EntityItem)/if", "after EntityPanda/a(EntityItem)/call test", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, 0, !(this.getEquipment(EnumItemSlot.MAINHAND).isEmpty() && EntityPanda.PICKUP_PREDICATE.test(entityitem))).isCancelled()) { // CraftBukkit
        """);
        source.replace("after EntityPanda/e/a(EntityInsentient, EntityLiving)/call em", "after EntityPanda/e/a(EntityInsentient, EntityLiving)/call setGoalTarget", """
                        entityinsentient.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit
        """);
        source.replace("head EntityPanda/c/<init>(EntityPanda, Class<T>, float, double, double)", "after EntityPanda/c/<init>(EntityPanda, Class<T>, float, double, double)/predicate", """
                    // Predicate predicate = IEntitySelector.f; // CraftBukkit - decompile error
        """);
        source.replace("EntityPanda/c/<init>(EntityPanda, Class<T>, float, double, double)/call super", """
                    super(entitypanda, oclass, f, d0, d1, IEntitySelector.f::test); // CraftBukkit - decompile error
        """);
    }
}
