package com.silvia.apeiron.api.aeinfinitycell;

import com.silvia.apeiron.ae.storage.BigMEInventory;

/** The inventory delegate can share the exact transfer implementation on its owning handler. */
public interface InfinityInventoryOwner {

    BigMEInventory apeiron$getInfinityOwner();
}
