package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAgeable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityAgeable/bn", """
            public boolean ageLocked = false; // CraftBukkit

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
        source.replace("after EntityAgeable/a(EntityHuman)/float_literal", "before EntityAgeable/a(EntityHuman)/call hasName", """
                                this.world.addEntity(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // CraftBukkit
        """);
        source.replace("after EntityAgeable/a(EntityHuman)/prefix_decrement", "before EntityAgeable/a(EntityHuman)/type_cast", """
                                    if (itemstack.count == 0) { // CraftBukkit - allow less than 0 stacks as "infinite"
        """);
        source.insert("tail EntityAgeable/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("AgeLocked", this.ageLocked); // CraftBukkit
        """);
        source.insert("tail EntityAgeable/a(NBTTagCompound)", """
                this.ageLocked = nbttagcompound.getBoolean("AgeLocked"); // CraftBukkit
        """);
        source.replace("after EntityAgeable/m()/call m", "after EntityAgeable/m()/access isClientSide", """
                if (this.world.isClientSide || ageLocked) { // CraftBukkit
        """);
        source.replace("before EntityAgeable/setSize(float, float)", "head EntityAgeable/setSize(float, float)", """
            public final void setSize(float f, float f1) { // CraftBukkit - protected to public
        """);
    }
}
