package com.tridevmc.compound.drop;

/**
 * A self-contained compatibility or feature module that is only loaded when its required mod
 * is present. Register implementations with {@link RegisterDrop} and load them through
 * {@link ModDrops}.
 */
public interface IModDrop {

    /**
     * Called once when the drop is loaded, during the host mod's construction.
     */
    default void onLoad() {
    }

    /**
     * Called during the host mod's common setup phase.
     */
    default void onCommonSetup() {
    }

    /**
     * Called during the host mod's client setup phase. Never invoked on a dedicated server.
     */
    default void onClientSetup() {
    }

}
