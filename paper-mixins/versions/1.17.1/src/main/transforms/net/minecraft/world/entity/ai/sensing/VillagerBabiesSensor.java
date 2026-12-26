package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerBabiesSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head VillagerBabiesSensor/getNearestVillagerBabies(LivingEntity)", "tail VillagerBabiesSensor/getNearestVillagerBabies(LivingEntity)", """
                // Paper start - remove streams
                List<LivingEntity> list = new java.util.ArrayList<>();
                List<LivingEntity> visibleEntities = this.getVisibleEntities(entities);
                for (int i = 0; i < visibleEntities.size(); i++) {
                    LivingEntity livingEntity = visibleEntities.get(i);
                    if (this.isVillagerBaby(livingEntity)) {
                        list.add(livingEntity);
                    }
                }
                return list;
                // Paper end - remove streams
        """);
    }
}
