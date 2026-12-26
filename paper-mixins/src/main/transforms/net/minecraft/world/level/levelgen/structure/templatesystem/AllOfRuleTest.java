package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AllOfRuleTest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after AllOfRuleTest/rules", "    private final RuleTest[] rulesArray; // Paper - optimise chunk generation\n");
            source.insert("after AllOfRuleTest/<init>(List<RuleTest>)/use this", """
                    this.rulesArray = rules.toArray(new RuleTest[0]); // Paper - optimise chunk generation
            """);
            source.replace("AllOfRuleTest/test(BlockState, BlockPos, RandomSource)/rule", """
                    for (final RuleTest rule : this.rulesArray) { // Paper - optimise chunk generation
            """);
        } else {
            source.replace("AllOfRuleTest/test(BlockState, BlockPos, RandomSource)/rule", """
                    for (int i = 0, len = this.rules.size(); i < len; ++i) { // Paper - optimise chunk generation - avoid iterator allocation
                        final RuleTest rule = this.rules.get(i); // Paper - optimise chunk generation - avoid iterator allocation
            """);
        }
    }
}
