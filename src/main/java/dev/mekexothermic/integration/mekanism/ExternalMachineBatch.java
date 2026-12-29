package dev.mekexothermic.integration.mekanism;

/** Marks a cache whose baseline is an external, standalone-machine batch-size multiplier. */
public interface ExternalMachineBatch {
    void mekexothermic$markExternalBatch();

    boolean mekexothermic$hasExternalBatch();
}
