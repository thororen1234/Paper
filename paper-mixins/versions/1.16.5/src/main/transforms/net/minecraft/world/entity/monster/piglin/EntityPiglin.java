package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityPiglin", """
        // CraftBukkit start
        import java.util.stream.Collectors;
        import java.util.HashSet;
        import java.util.Set;
        import net.minecraft.core.IRegistry;
        import net.minecraft.nbt.NBTTagList;
        import net.minecraft.nbt.NBTTagString;
        import net.minecraft.nbt.NBTBase;
        import net.minecraft.resources.MinecraftKey;
        import net.minecraft.world.item.Item;
        // CraftBukkit end

        """);
        source.replace("after EntityPiglin/bt", "after EntityPiglin/bu", """
            public final InventorySubcontainer bu = new InventorySubcontainer(8); // PAIL private -> public
        """);
        source.insert("after EntityPiglin/bo", """
            // CraftBukkit start - Custom bartering and interest list
            public Set<Item> allowedBarterItems = new HashSet<>();
            public Set<Item> interestItems = new HashSet<>();
            // CraftBukkit end
        """);
        source.insert("tail EntityPiglin/saveData(NBTTagCompound)", """
                // CraftBukkit start
                NBTTagList barterList = new NBTTagList();
                allowedBarterItems.stream().map(IRegistry.ITEM::getKey).map(MinecraftKey::toString).map(NBTTagString::a).forEach(barterList::add);
                nbttagcompound.set("Bukkit.BarterList", barterList);
                NBTTagList interestList = new NBTTagList();
                interestItems.stream().map(IRegistry.ITEM::getKey).map(MinecraftKey::toString).map(NBTTagString::a).forEach(interestList::add);
                nbttagcompound.set("Bukkit.InterestList", interestList);
                // CraftBukkit end
        """);
        source.insert("tail EntityPiglin/loadData(NBTTagCompound)", """
                // CraftBukkit start
                this.allowedBarterItems = nbttagcompound.getList("Bukkit.BarterList", 8).stream().map(NBTBase::asString).map(MinecraftKey::a).map(IRegistry.ITEM::get).collect(Collectors.toCollection(HashSet::new));
                this.interestItems = nbttagcompound.getList("Bukkit.InterestList", 8).stream().map(NBTBase::asString).map(MinecraftKey::a).map(IRegistry.ITEM::get).collect(Collectors.toCollection(HashSet::new));
                // CraftBukkit end
        """);
        source.replace("head EntityPiglin/getBehaviorController()/block", "tail EntityPiglin/getBehaviorController()", """
                return (BehaviorController<EntityPiglin>) super.getBehaviorController(); // CraftBukkit - Decompile error
        """);
        source.replace("EntityPiglin/mobTick()/call a", """
                this.getBehaviorController().a((WorldServer) this.world, (EntityPiglin) this); // CraftBukkit - decompile error
        """);
        source.replace("head EntityPiglin/n(ItemStack)", "after EntityPiglin/n(ItemStack)/equal_to", """
                if (itemstack.getItem() == PiglinAI.a || allowedBarterItems.contains(itemstack.getItem())) { // CraftBukkit - Changes to accept custom payment items
        """);
        source.replace("before EntityPiglin/a(ItemStack, ItemStack)/flag", "after EntityPiglin/a(ItemStack, ItemStack)/flag1", """
                    boolean flag = PiglinAI.isLovedByPiglin(itemstack.getItem(), this) || itemstack.getItem() == Items.CROSSBOW; // CraftBukkit
                    boolean flag1 = PiglinAI.isLovedByPiglin(itemstack1.getItem(), this) || itemstack1.getItem() == Items.CROSSBOW; // CraftBukkit
        """);
        source.replace("head EntityPiglin/getSoundAmbient()/block", "tail EntityPiglin/getSoundAmbient()", """
                return this.world.isClientSide ? null : (SoundEffect) PiglinAI.d(this).orElse(null); // CraftBukkit - Decompile error
        """);
    }
}
