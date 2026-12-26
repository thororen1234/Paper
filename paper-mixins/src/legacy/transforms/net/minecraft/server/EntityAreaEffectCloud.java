package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAreaEffectCloud implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access UUID", """

        import org.bukkit.craftbukkit.entity.CraftLivingEntity; // CraftBukkit
        import org.bukkit.entity.LivingEntity; // CraftBukkit

        """);
        source.insert("after EntityAreaEffectCloud/a(MobEffect)", """

            // CraftBukkit start accessor methods
            public void refreshEffects() {
                if (!this.hasColor) {
                    this.getDataWatcher().set(EntityAreaEffectCloud.b, Integer.valueOf(PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects)))); // PAIL: rename
                }
            }

            public String getType() {
                return ((MinecraftKey) PotionRegistry.a.b(this.potionRegistry)).toString(); // PAIL: rename
            }

            public void setType(String string) {
                a(PotionRegistry.a.get(new MinecraftKey(string))); // PAIL: rename
            }
            // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before EntityAreaEffectCloud/A_()/block [27/36]",
            //?} else {
            /*"before EntityAreaEffectCloud/m()/block [27/36]",
            *///?}
            """
                                List<LivingEntity> entities = new ArrayList<LivingEntity>(); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before EntityAreaEffectCloud/A_()/call put",
            //?} else {
            /*"before EntityAreaEffectCloud/m()/call put",
            *///?}
            """
                                            // CraftBukkit start
                                            entities.add((LivingEntity) entityliving.getBukkitEntity());
                                        }
                                    }
                                }
                                org.bukkit.event.entity.AreaEffectCloudApplyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callAreaEffectCloudApplyEvent(this, entities);
                                if (true) { // Preserve NMS spacing and bracket count for smallest diff
                                    for (LivingEntity entity : event.getAffectedEntities()) {
                                        if (entity instanceof CraftLivingEntity) {
                                            EntityLiving entityliving = ((CraftLivingEntity) entity).getHandle();
                                            // CraftBukkit end
        """);
    }
}
