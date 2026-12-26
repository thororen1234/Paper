package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AbstractHorse/equipSaddle(SoundSource)/sound", "before AbstractHorse/equipSaddle(SoundSource)/if", """
                // Paper start - Fix saddles losing nbt data - MC-191591
                this.equipSaddle(sound, null);
            }
            @Override
            public void equipSaddle(@Nullable SoundSource sound, @Nullable ItemStack stack) {
                this.inventory.setItem(0, stack != null ? stack : new ItemStack(Items.SADDLE));
                // Paper end
        """);
        source.replace("after AbstractHorse/equipArmor(Player, ItemStack)/call isArmor", "after AbstractHorse/equipArmor(Player, ItemStack)/call setItem", """
                    this.inventory.setItem(1, stack.copyWithCount(1)); // Paper - fix equipping items with nbt - MC-258360, MC-191591
        """);
        source.replace("head AbstractHorse/isPushable()", "head AbstractHorse/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.replace("AbstractHorse/createInventory()/type_cast", """
                // Paper start
                this.inventory = new SimpleContainer(this.getInventorySize(), (org.bukkit.entity.AbstractHorse) this.getBukkitEntity()) // CraftBukkit
                {
                    @Override
                    public org.bukkit.Location getLocation() {
                        return AbstractHorse.this.getBukkitEntity().getLocation();
                    }
                };
                // Paper end
        """);
        source.insert("before AbstractHorse/mobInteract(Player, InteractionHand)", """
            // Paper Start - Horse API
            public void setMouthOpen(boolean open) {
                this.setFlag(FLAG_OPEN_MOUTH, open);
            }
            public boolean isMouthOpen() {
                return this.getFlag(FLAG_OPEN_MOUTH);
            }
            // Paper End - Horse API

        """);
        source.insert("before AbstractHorse/setStanding(boolean)", """
            // Paper Start - Horse API
            public void setForceStanding(boolean standing) {
                this.setFlag(FLAG_STANDING, standing);
            }
            // Paper End - Horse API
        """);
    }
}
