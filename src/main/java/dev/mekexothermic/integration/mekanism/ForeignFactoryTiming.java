package dev.mekexothermic.integration.mekanism;

import java.util.List;
import mekanism.api.inventory.IInventorySlot;

/** An optional factory that uses the Mekanism recipe cache with its own tile base. */
public interface ForeignFactoryTiming {
    int mekexothermic$baseTicks();

    boolean mekexothermic$hasPaidLine();

    int[] mekexothermic$progress();

    int mekexothermic$operationsPerTick();

    List<IInventorySlot> mekexothermic$inputs();

    List<IInventorySlot> mekexothermic$outputs();

    default int mekexothermic$nativeBatches() {
        return 1;
    }
}
