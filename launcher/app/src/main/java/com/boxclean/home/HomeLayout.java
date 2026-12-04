package com.boxclean.home;

import android.content.Intent;

/** One home screen design. MainActivity builds the chosen one and forwards its lifecycle to it. */
interface HomeLayout {
    /** Home pressed again, or the remote's Apps button ({@link MainActivity#EXTRA_SHOW_APPS}). */
    void handleIntent(Intent intent);

    void resume();

    /** This is Home: Back returns to the layout's first app. */
    void back();

    /** Moves an app by delta places in the saved order and redraws. */
    boolean move(String pkg, int delta);

    /** Reorder mode turned on or off for pkg. A layout may hold its "all apps" view open while it is on. */
    default void sorting(boolean on, String pkg) {}

    /** A reorder key (D-pad) pressed while pkg is held, for layouts whose moves are not plain steps (Bento). */
    default boolean arrange(String pkg, int keyCode) { return false; }

    /** The app OK would open when no card has focus of its own (Spotlight's stage); null if none. */
    default String focusedApp() { return null; }
}
