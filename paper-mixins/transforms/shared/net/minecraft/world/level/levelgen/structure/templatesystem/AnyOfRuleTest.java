package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AnyOfRuleTest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after AnyOfRuleTest/rules", "    private final RuleTest[] rulesArray; // Paper - optimise chunk generation\n");
            source.insert("after AnyOfRuleTest/<init>(List<RuleTest>)/use this", """
                    this.rulesArray = rules.toArray(new RuleTest[0]); // Paper - optimise chunk generation
            """);
            source.replace("AnyOfRuleTest/test(BlockState, BlockPos, RandomSource)/rule", """
                    for (final RuleTest rule : this.rulesArray) { // Paper - optimise chunk generation
            """);
        } else {
            source.replace("AnyOfRuleTest/test(BlockState, BlockPos, RandomSource)/rule", """
                    for (int i = 0, len = this.rules.size(); i < len; ++i) { // Paper - optimise chunk generation - avoid iterator allocation
                        final RuleTest rule = this.rules.get(i); // Paper - optimise chunk generation - avoid iterator allocation
            """);
        }
    }
}
