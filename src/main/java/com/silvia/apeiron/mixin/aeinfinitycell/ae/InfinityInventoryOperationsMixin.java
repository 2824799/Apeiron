package com.silvia.apeiron.mixin.aeinfinitycell.ae;

import java.math.BigInteger;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.silvia.apeiron.ae.stack.BigAEStackValues;
import com.silvia.apeiron.ae.storage.BigMEInventory;
import com.silvia.apeiron.api.aeinfinitycell.BigInfinityCellRecord;
import com.silvia.apeiron.api.aeinfinitycell.InfinityInventoryOwner;

import appeng.api.config.Actionable;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IItemList;
import cn.dancingsnow.aeinfinitycell.storage.InfinityCellRecord;

/** Hooks the class that owns inventory operations in each supported Infinity Cell layout. */
@Pseudo
@Mixin(
    targets = { "cn.dancingsnow.aeinfinitycell.ae.AbstractInfinityInventoryHandler",
        "cn.dancingsnow.aeinfinitycell.ae.InfinityCellInventory" },
    remap = false)
public abstract class InfinityInventoryOperationsMixin {

    @Invoker("record")
    protected abstract InfinityCellRecord apeiron$record();

    @Shadow
    public abstract IAEStackType<?> getStackType();

    @Unique
    private BigMEInventory apeiron$exactHandler() {
        return this instanceof BigMEInventory ? (BigMEInventory) this
            : ((InfinityInventoryOwner) this).apeiron$getInfinityOwner();
    }

    @Inject(method = "injectItems", at = @At("HEAD"), cancellable = true, require = 1)
    private void apeiron$inject(final IAEStack<?> input, final Actionable mode, final BaseActionSource source,
        final CallbackInfoReturnable<IAEStack<?>> cir) {
        if (BigAEStackValues.isBig(input))
            cir.setReturnValue(apeiron$exactHandler().injectItemsBig(input, mode, source));
    }

    @Inject(method = "extractItems", at = @At("HEAD"), cancellable = true, require = 1)
    private void apeiron$extract(final IAEStack<?> request, final Actionable mode, final BaseActionSource source,
        final CallbackInfoReturnable<IAEStack<?>> cir) {
        if (BigAEStackValues.isBig(request))
            cir.setReturnValue(apeiron$exactHandler().extractItemsBig(request, mode, source));
    }

    @Inject(method = "getAvailableItems", at = @At("HEAD"), cancellable = true, require = 1)
    private void apeiron$available(final IItemList<?> out, final int iteration,
        final CallbackInfoReturnable<IItemList<?>> cir) {
        final InfinityCellRecord backing = apeiron$record();
        cir.setReturnValue(
            backing == null ? out
                : ((BigInfinityCellRecord) (Object) backing).getAvailableStacksBig(getStackType(), out));
    }

    @Inject(method = "getAvailableItem", at = @At("HEAD"), cancellable = true, require = 1)
    private void apeiron$lookup(final IAEStack<?> request, final int iteration,
        final CallbackInfoReturnable<IAEStack<?>> cir) {
        final InfinityCellRecord backing = request == null || !request.getStackType()
            .getId()
            .equals(getStackType().getId()) ? null : apeiron$record();
        final BigInteger amount = backing == null ? BigInteger.ZERO
            : ((BigInfinityCellRecord) (Object) backing).getAmountBig(request);
        cir.setReturnValue(amount.signum() == 0 ? null : BigAEStackValues.copyWithSize(request, amount));
    }
}
