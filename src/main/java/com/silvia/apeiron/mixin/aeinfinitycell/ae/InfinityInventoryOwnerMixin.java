package com.silvia.apeiron.mixin.aeinfinitycell.ae;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.silvia.apeiron.ae.storage.BigMEInventory;
import com.silvia.apeiron.api.aeinfinitycell.InfinityInventoryOwner;

import cn.dancingsnow.aeinfinitycell.ae.AbstractInfinityInventoryHandler;

@Pseudo
@Mixin(targets = "cn.dancingsnow.aeinfinitycell.ae.InfinityCellInventory", remap = false)
public abstract class InfinityInventoryOwnerMixin implements InfinityInventoryOwner {

    @Shadow
    private AbstractInfinityInventoryHandler<?> handler;

    @Override
    public BigMEInventory apeiron$getInfinityOwner() {
        return (BigMEInventory) handler;
    }
}
