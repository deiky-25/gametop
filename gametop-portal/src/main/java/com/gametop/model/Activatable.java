package com.gametop.model;

/**
 * Interface untuk objek yang dapat diaktifkan / dinonaktifkan (Game, TopUpProduct).
 */
public interface Activatable {
    void activate();
    void deactivate();
    boolean isActive();

    /** Default method: membalik status aktif. */
    default void toggleActive() {
        if (isActive()) deactivate(); else activate();
    }
}
