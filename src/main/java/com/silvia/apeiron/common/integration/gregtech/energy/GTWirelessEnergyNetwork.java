package com.silvia.apeiron.common.integration.gregtech.energy;

import java.math.BigInteger;
import java.util.Objects;
import java.util.UUID;

import com.gtnewhorizon.gtnhlib.teams.TeamManager;
import com.silvia.apeiron.api.machine.energy.WirelessEnergyNetwork;
import com.silvia.apeiron.compat.DependencyCapabilities;

import gregtech.common.misc.GlobalEnergyWorldSavedData;
import gregtech.common.misc.WirelessNetworkManager;

/** Uses GregTech's team-aware BigInteger API and existing world save; never changes its map directly. */
public enum GTWirelessEnergyNetwork implements WirelessEnergyNetwork {

    INSTANCE;

    private static final boolean TEAM_ACCOUNTS = DependencyCapabilities
        .hasClass("gregtech.common.misc.WirelessTeamData");

    @Override
    public BigInteger getAvailableEUBig(final UUID owner) {
        Objects.requireNonNull(owner, "owner");
        return hasAccount(owner) ? WirelessNetworkManager.getUserEU(owner) : BigInteger.ZERO;
    }

    @Override
    public boolean consumeEUBig(final UUID owner, final BigInteger amount) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) throw new IllegalArgumentException("Wireless EU debit must be nonnegative");
        if (amount.signum() == 0) return true;
        return hasAccount(owner) && WirelessNetworkManager.addEUToGlobalEnergyMap(owner, amount.negate());
    }

    private static boolean hasAccount(UUID owner) {
        // In newer GT, an unassigned machine owner has no team account to query or debit.
        return GlobalEnergyWorldSavedData.INSTANCE != null
            && (!TEAM_ACCOUNTS || TeamManager.getTeamByPlayer(owner) != null);
    }
}
