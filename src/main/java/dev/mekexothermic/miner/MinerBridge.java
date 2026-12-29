package dev.mekexothermic.miner;

import java.util.List;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.world.item.ItemStack;

public interface MinerBridge {
    VirtualMiner mekexothermic$miner();
    void mekexothermic$deliver(List<ItemStack> stacks);

    static VirtualMiner of(TileEntityDigitalMiner tile) {
        return ((MinerBridge) tile).mekexothermic$miner();
    }
}
