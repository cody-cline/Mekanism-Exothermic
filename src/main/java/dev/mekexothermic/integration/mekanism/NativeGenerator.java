package dev.mekexothermic.integration.mekanism;

import mekanism.common.inventory.container.MekanismContainer;

/** A generator with a Mekanism energy buffer. */
public interface NativeGenerator {
    default void mekexothermic$trackOutput(MekanismContainer menu) {
    }

    interface OutputLimit extends NativeGenerator {
        long mekexothermic$maxOutput();
    }

    interface Gas extends NativeGenerator {
        long mekexothermic$lastEfficientGasProduction();
    }

    interface LiquidFuel extends NativeGenerator {
    }

    interface ThermalConversion extends NativeGenerator {
    }

    interface SteamTurbine extends ThermalConversion {
        long getProductionRate();

        double getMaxProduction();
    }

    interface Heat extends LiquidFuel, ThermalConversion {
    }

    interface BioFuel extends LiquidFuel {
        long mekexothermic$lastBioProduction();

        void mekexothermic$trackBioProduction(MekanismContainer menu);
    }

    interface Renewable extends NativeGenerator {
        long mekexothermic$lastProduction();
    }

    interface ProductionMeter extends Renewable {
        void mekexothermic$recordProduction(long accepted);
    }

    interface BoostableRenewable extends Renewable {
    }

    interface Solar extends BoostableRenewable {
    }

    interface Lunar extends BoostableRenewable {
    }

    interface Wind extends Renewable {
        long mekexothermic$displayWindProduction(long nominal);
    }
}
