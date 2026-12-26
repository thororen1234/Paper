package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAI implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PiglinAI", """
        // CraftBukkit start
        import java.util.stream.Collectors;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.entity.PiglinBarterEvent;
        // CraftBukkit end

        """);
        source.replace("after PiglinAI/b(EntityPiglin, BehaviorController<EntityPiglin>)/return", "tail PiglinAI/b(EntityPiglin, BehaviorController<EntityPiglin>)", """
                    // CraftBukkit - decompile error
                }), new BehaviorRunIf<>((l) -> PiglinAI.c((EntityLiving) l), new BehaviorRetreat<>(5, 0.75F)), new BehaviorWalkAwayOutOfRange(1.0F), new BehaviorAttack(20), new BehaviorCrossbowAttack<>(), new BehaviorRememberHuntedHoglin<>(), new BehaviorRemoveMemory<>(PiglinAI::j, MemoryModuleType.ATTACK_TARGET)), MemoryModuleType.ATTACK_TARGET);
        """);
        source.replace("head PiglinAI/f(BehaviorController<EntityPiglin>)", "tail PiglinAI/f(BehaviorController<EntityPiglin>)", """
                // CraftBukkit - decompile error
                behaviorcontroller.a(Activity.RIDE, 10, ImmutableList.of(new BehaviorStartRiding<>(0.8F), new BehaviorLookTarget(PiglinAI::b, 8.0F), new BehaviorRunIf<>(Entity::isPassenger, a()), new BehaviorStopRiding<EntityPiglin, Entity>(8, PiglinAI::a)), MemoryModuleType.RIDE_TARGET);
        """);
        source.replace("head PiglinAI/b()", "tail PiglinAI/b()", """
                // CraftBukkit - decompile error
                return new BehaviorGateSingle<>(ImmutableList.of(Pair.of(new BehaviorStrollRandomUnconstrained(0.6F), 2), Pair.of(BehaviorInteract.a(EntityTypes.PIGLIN, 8, MemoryModuleType.INTERACTION_TARGET, 0.6F, 2), 2), Pair.of(new BehaviorRunIf<>((java.util.function.Predicate<EntityLiving>) PiglinAI::g, new BehaviorLookWalk(0.6F, 3)), 2), Pair.of(new BehaviorNop(30, 60), 1)));
        """);
        source.replace("PiglinAI/b(EntityPiglin)/activity", """
                Activity activity = (Activity) behaviorcontroller.f().orElse(null); // CraftBukkit - decompile error
        """);
        source.replace("after PiglinAI/b(EntityPiglin)/call a", "after PiglinAI/b(EntityPiglin)/activity1", """
                Activity activity1 = (Activity) behaviorcontroller.f().orElse(null); // CraftBukkit - decompile error
        """);
        source.replace("PiglinAI/a(EntityPiglin, EntityItem)/equal_to", """
                // CraftBukkit start
                if (entityitem.getItemStack().getItem() == Items.GOLD_NUGGET && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(entitypiglin, entityitem, 0, false).isCancelled()) {
        """);
        source.replace("after PiglinAI/a(EntityPiglin, EntityItem)/call die", "before PiglinAI/a(EntityPiglin, EntityItem)/int_literal", """
                } else if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(entitypiglin, entityitem, entityitem.getItemStack().getCount() - 1, false).isCancelled()) {
        """);
        source.insert("tail PiglinAI/a(EntityPiglin, EntityItem)/block [3/7]", """
                } else {
                    return;
        """);
        source.insert("after PiglinAI/a(EntityPiglin, EntityItem)/if [1/3]", """
                // CraftBukkit end
        """);
        source.replace("before PiglinAI/a(EntityPiglin, EntityItem)/if [2/4]", "before PiglinAI/a(EntityPiglin, EntityItem)/call removeMemory", """
                if (isLovedByPiglin(item, entitypiglin)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.replace("PiglinAI/a(EntityPiglin, EntityItem)/flag", """
                    boolean flag = entitypiglin.g(itemstack, entityitem); // CraftBukkit
        """);
        source.replace("after PiglinAI/a(EntityPiglin, boolean)/call eM", "before PiglinAI/a(EntityPiglin, boolean)/conditional_and", """
                    flag1 = isBarterItem(itemstack.getItem(), entitypiglin); // CraftBukkit - Changes to allow custom payment for bartering
        """);
        source.replace("PiglinAI/a(EntityPiglin, boolean)/call i", """
                        // CraftBukkit start
                        PiglinBarterEvent event = CraftEventFactory.callPiglinBarterEvent(entitypiglin, i(entitypiglin), itemstack);
                        if (!event.isCancelled()) {
                            a(entitypiglin, event.getOutcome().stream().map(CraftItemStack::asNMSCopy).collect(Collectors.toList()));
                        }
                        // CraftBukkit end
        """);
        source.replace("before PiglinAI/a(EntityPiglin, boolean)/if [6/6]", "head PiglinAI/a(EntityPiglin, boolean)/block [8/9]", """
                        if (isLovedByPiglin(itemstack1.getItem(), entitypiglin)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.replace("PiglinAI/a(EntityPiglin, ItemStack)/call b", """
                } else if (isBarterItem(item, entitypiglin)) { // CraftBukkit
        """);
        source.replace("PiglinAI/a(EntityPiglin, ItemStack)/call c", """
                    return item == Items.GOLD_NUGGET ? flag : (c(item) ? !u(entitypiglin) && flag : (!isLovedByPiglin(item, entitypiglin) ? entitypiglin.o(itemstack) : z(entitypiglin) && flag)); //CraftBukkit
        """);
        source.insert("after PiglinAI/a(EntityPiglin, ItemStack)", """

            // CraftBukkit start - Added method to allow checking for custom payment items
            protected static boolean isLovedByPiglin(Item item, EntityPiglin piglin) {
                return a(item) || (piglin.interestItems.contains(item) || piglin.allowedBarterItems.contains(item));
            }
            // CraftBukkit end
        """);
        source.replace("head PiglinAI/a(EntityHuman, boolean)", "after PiglinAI/a(EntityHuman, boolean)/list", """
                List<EntityPiglinAbstract> list = entityhuman.world.a(EntityPiglin.class, entityhuman.getBoundingBox().g(16.0D)); // CraftBukkit - decompile error
        """);
        source.replace("head PiglinAI/b(EntityPiglin, ItemStack)", "tail PiglinAI/b(EntityPiglin, ItemStack)", """
                return !x(entitypiglin) && !v(entitypiglin) && entitypiglin.eM() && isBarterItem(itemstack.getItem(), entitypiglin); // CraftBukkit
        """);
        source.replace("PiglinAI/o(EntityPiglin)/call p", """
                    return entitytypes == EntityTypes.HOGLIN ? p(entitypiglin) : (a(entitytypes) ? !behaviorcontroller.b(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, entityliving) : false); // CraftBukkit - decompile error
        """);
        source.insert("before PiglinAI/b(Item)", """
            // CraftBukkit start - Changes to allow custom payment for bartering
            private static boolean isBarterItem(Item item, EntityPiglin piglin) {
                return b(item) || piglin.allowedBarterItems.contains(item);
            }
            // CraftBukkit end

        """);
        source.replace("head PiglinAI/b(EntityLiving)", "tail PiglinAI/b(EntityLiving)", """
                return entityliving.getEntityType() == EntityTypes.PLAYER && entityliving.a((java.util.function.Predicate<Item>) PiglinAI::a); // CraftBukkit - decompile error
        """);
        source.replace("head PiglinAI/z(EntityPiglin)", "tail PiglinAI/z(EntityPiglin)", """
                return entitypiglin.getItemInOffHand().isEmpty() || !isLovedByPiglin(entitypiglin.getItemInOffHand().getItem(), entitypiglin); // CraftBukkit - Changes to allow custom payment for bartering
        """);
    }
}
