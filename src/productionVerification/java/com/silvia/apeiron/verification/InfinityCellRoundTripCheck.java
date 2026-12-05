package com.silvia.apeiron.verification;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.silvia.apeiron.ae.stack.BigAEStackValues;
import com.silvia.apeiron.ae.storage.BigMEInventories;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.data.AEStackTypeRegistry;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IItemList;
import appeng.util.item.AEFluidStack;
import appeng.util.item.AEItemStack;
import cn.dancingsnow.aeinfinitycell.item.ItemInfinityStorageCell;
import cn.dancingsnow.aeinfinitycell.storage.InfinityCellRecord;
import cn.dancingsnow.aeinfinitycell.storage.InfinityCellStorage;
import cpw.mods.fml.common.Loader;
import thaumcraft.api.aspects.Aspect;
import thaumicenergistics.common.storage.AEEssentiaStack;

/** Exercise the real cell registry and its native inventory handler from a running server. */
final class InfinityCellRoundTripCheck {

    private static final BigInteger AMOUNT = BigInteger.TEN.pow(40)
        .add(BigInteger.valueOf(19));

    private InfinityCellRoundTripCheck() {}

    static void verify() {
        Item diamond;
        try {
            diamond = (Item) Items.class.getField("field_151045_i")
                .get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(
                "Cannot find the vanilla diamond for the Infinity Cell verification",
                failure);
        }
        ItemStack cell = new ItemStack(new ItemInfinityStorageCell());
        UUID id = ItemInfinityStorageCell.getOrCreateStorageId(cell);
        List<IAEStack<?>> identities = new ArrayList<>();
        identities.add(AEItemStack.create(new ItemStack(diamond)));
        identities.add(AEFluidStack.create(new FluidStack(FluidRegistry.WATER, 1)));
        identities.add(new AEEssentiaStack(Aspect.AIR, 1));
        if (Loader.isModLoaded("appeu")) {
            IAEStackType<?> eu = AEStackTypeRegistry.getType("appeu.eu");
            check(eu != null, "AppEU channel registration");
            identities.add(eu.getTestStack());
        }
        for (IAEStack<?> identity : identities) roundTrip(cell, identity, id);
        System.out.println(
            "Production Infinity Cell verification passed: exact round trip in " + identities.size()
                + " channels, including native NBT and a one-unit extraction");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void roundTrip(ItemStack cell, IAEStack identity, UUID id) {
        IAEStackType type = identity.getStackType();
        String label = type.getId();
        IMEInventoryHandler handler = AEApi.instance()
            .registries()
            .cell()
            .getCellInventory(cell, ignored -> {}, type);
        check(handler != null && BigMEInventories.hasUnlimitedCapacity(handler), label + " cell handler");
        IAEStack amount = BigAEStackValues.copyWithSize(identity, AMOUNT);
        check(handler.injectItems(amount, Actionable.SIMULATE, null) == null, label + " simulated insertion");
        check(handler.getAvailableItem(identity, 0) == null, label + " simulation must leave no entries");
        check(handler.injectItems(amount, Actionable.MODULATE, null) == null, label + " insertion");
        check(
            BigAEStackValues.get(handler.getAvailableItem(identity, 0))
                .equals(AMOUNT),
            label + " lookup");
        IItemList list = handler.getAvailableItems(type.createList(), 0);
        check(
            BigAEStackValues.get((IAEStack<?>) list.findPrecise(identity))
                .equals(AMOUNT),
            label + " listing");

        InfinityCellRecord record = InfinityCellStorage.getInstance()
            .getOrCreate(id);
        record.readFromNBT(record.writeToNBT());
        IAEStack one = BigAEStackValues.copyWithSize(identity, BigInteger.ONE);
        BigInteger remaining = AMOUNT.subtract(BigInteger.ONE);
        check(
            BigAEStackValues.get(handler.extractItems(one, Actionable.MODULATE, null))
                .equals(BigInteger.ONE),
            label + " one-unit extraction");
        check(
            BigAEStackValues.get(handler.extractItems(amount, Actionable.SIMULATE, null))
                .equals(remaining),
            label + " simulated extraction after NBT reload");
        check(
            BigAEStackValues.get(handler.extractItems(amount, Actionable.MODULATE, null))
                .equals(remaining),
            label + " exact extraction");
        check(handler.getAvailableItem(identity, 0) == null, label + " drained cell");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new IllegalStateException("Infinity Cell round trip failed: " + label);
    }
}
