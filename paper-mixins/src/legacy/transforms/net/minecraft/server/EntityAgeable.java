package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAgeable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.10.2 {
            "after EntityAgeable/bz",
            //?} else {
            /*"after EntityAgeable/by",
            *///?}
            """
            public boolean ageLocked; // CraftBukkit

            // Spigot start
            @Override
            public void inactiveTick()
            {
                super.inactiveTick();
                if ( this.world.isClientSide || this.ageLocked )
                { // CraftBukkit
                    this.a( this.isBaby() );
                } else
                {
                    int i = this.getAge();

                    if ( i < 0 )
                    {
                        ++i;
                        this.setAgeRaw( i );
                    } else if ( i > 0 )
                    {
                        --i;
                        this.setAgeRaw( i );
                    }
                }
            }
            // Spigot end
        """);
        source.replace("after EntityAgeable/a(EntityHuman, EnumHand, ItemStack)/float_literal", "before EntityAgeable/a(EntityHuman, EnumHand, ItemStack)/call hasName", """
                                this.world.addEntity(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // CraftBukkit
        """);
        source.insert("after EntityAgeable/a(EntityHuman, EnumHand, ItemStack)/prefix_decrement",
        //? if >= 1.10.2 {
            """
                                    // CraftBukkit start - allow less than 0 stacks as "infinite"
                                    if (itemstack.count == 0) {
                                        entityhuman.setHeldItem(enumhand, null); // Paper
                                    }
                                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                                    if (itemstack.count == 0) { // CraftBukkit - allow less than 0 stacks as "infinite"
                                        entityhuman.inventory.setItem(entityhuman.inventory.itemInHandIndex, (ItemStack) null);
                                    }
        """);
        *///?}
        source.insert("tail EntityAgeable/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("AgeLocked", this.ageLocked); // CraftBukkit
        """);
        source.insert("tail EntityAgeable/a(NBTTagCompound)", """
                this.ageLocked = nbttagcompound.getBoolean("AgeLocked"); // CraftBukkit
        """);
        source.replace("after EntityAgeable/n()/call n", "after EntityAgeable/n()/access isClientSide", """
                if (this.world.isClientSide || ageLocked) { // CraftBukkit
        """);
    }
}
