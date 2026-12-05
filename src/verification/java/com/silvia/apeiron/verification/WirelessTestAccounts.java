package com.silvia.apeiron.verification;

import java.math.BigInteger;
import java.util.UUID;

import com.gtnewhorizon.gtnhlib.teams.TeamManager;
import com.silvia.apeiron.compat.DependencyCapabilities;

import gregtech.common.misc.WirelessNetworkManager;

/** Funds synthetic owners in the isolated verification process, including on team-backed GregTech. */
public final class WirelessTestAccounts {

    private static final boolean TEAM_ACCOUNTS = DependencyCapabilities
        .hasClass("gregtech.common.misc.WirelessTeamData");

    private WirelessTestAccounts() {}

    public static void setBalance(UUID owner, BigInteger balance) {
        if (TEAM_ACCOUNTS) TeamManager.getOrCreateTeam("Apeiron QA", owner);
        WirelessNetworkManager.setUserEU(owner, balance);
    }

    public static BigInteger getBalance(UUID owner) {
        return TEAM_ACCOUNTS && TeamManager.getTeamByPlayer(owner) == null ? BigInteger.ZERO
            : WirelessNetworkManager.getUserEU(owner);
    }

    public static boolean addBalance(UUID owner, BigInteger amount) {
        if (TEAM_ACCOUNTS) TeamManager.getOrCreateTeam("Apeiron QA", owner);
        return WirelessNetworkManager.addEUToGlobalEnergyMap(owner, amount);
    }
}
