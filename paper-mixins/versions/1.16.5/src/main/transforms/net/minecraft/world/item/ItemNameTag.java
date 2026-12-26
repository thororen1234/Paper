package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemNameTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access EnumHand", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("after access player", """

        // Paper start
        import io.papermc.paper.adventure.PaperAdventure;
        import io.papermc.paper.event.player.PlayerNameEntityEvent;
        // Paper end
        """);
        source.replace("after ItemNameTag/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/call isAlive", "after ItemNameTag/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/type_cast", """
                        // Paper start
                        PlayerNameEntityEvent event = new PlayerNameEntityEvent(((EntityPlayer) entityhuman).getBukkitEntity(), entityliving.getBukkitLivingEntity(), PaperAdventure.asAdventure(itemstack.getName()), true);
                        if (!event.callEvent()) return EnumInteractionResult.PASS;
                        EntityLiving newEntityLiving = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getEntity()).getHandle();
                        newEntityLiving.setCustomName(event.getName() != null ? PaperAdventure.asVanilla(event.getName()) : null);
                        if (event.isPersistent() && newEntityLiving instanceof EntityInsentient) {
                            ((EntityInsentient) newEntityLiving).setPersistent();
        """);
        source.replace("after ItemNameTag/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/if [3/3]", "before ItemNameTag/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/int_literal", """
                        // Paper end
        """);
    }
}
