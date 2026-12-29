package dev.mekexothermic.tests;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("mekexothermicstressqa")
@PrefixGameTestTemplate(false)
public final class IndustrialStressTest {
    @GameTest(template = "phase2", batch = "industrialStress", timeoutTicks = 2000)
    public static void sixteenRunningFactories(GameTestHelper test) {
        BulkEjectionTest.industrialStress(test);
    }
}
