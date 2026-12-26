package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAgeable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityAgeable/d", """
            public boolean ageLocked; // CraftBukkit
        """);
        source.insert("after EntityAgeable/<init>(EntityTypes<? extends EntityAgeable>, World)", """

            // Spigot start
            @Override
            public void inactiveTick()
            {
                super.inactiveTick();
                if ( this.world.isClientSide || this.ageLocked )
                { // CraftBukkit
                    this.updateSize();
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
        source.insert("head EntityAgeable/setAge(int, boolean)", """
                if (ageLocked) return; // Paper - GH-1459
        """);
        source.insert("tail EntityAgeable/saveData(NBTTagCompound)", """
                nbttagcompound.setBoolean("AgeLocked", this.ageLocked); // CraftBukkit
        """);
        source.insert("tail EntityAgeable/loadData(NBTTagCompound)", """
                this.ageLocked = nbttagcompound.getBoolean("AgeLocked"); // CraftBukkit
        """);
        source.replace("after EntityAgeable/movementTick()/call movementTick", "after EntityAgeable/movementTick()/access isClientSide", """
                if (this.world.isClientSide || ageLocked) { // CraftBukkit
        """);
    }
}
