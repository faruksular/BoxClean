package com.boxclean.home;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;

/**
 * The home activity. It shows the layout picked with the Layout button (Layouts, LayoutPicker) and forwards
 * its lifecycle to it. Plain framework views, no AndroidX, no network.
 */
public class MainActivity extends Activity {
    /** Set by KeyService for the remote's Apps button: open with the "all apps" part focused. */
    static final String EXTRA_SHOW_APPS = "com.boxclean.home.SHOW_APPS";

    private HomeLayout home;
    private boolean moving;
    private String held;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        switch (Layouts.saved(this)) {
            case Layouts.CLASSIC: home = new ClassicHome(this); break;
            case Layouts.RIBBON: home = new RibbonHome(this); break;
            case Layouts.SPOTLIGHT: home = new SpotlightHome(this); break;
            case Layouts.EDITORIAL: home = new EditorialHome(this); break;
            case Layouts.RAIL: home = new RailHome(this); break;
            default: home = new BentoHome(this); break;
        }
        home.handleIntent(getIntent());
    }

    /**
     * Restores nothing: after the picker's recreate() the saved views are the old layout's, matched by id (a
     * ScrollView's state handed to a HorizontalScrollView crashes), and every layout rebuilds itself on resume.
     */
    @Override
    protected void onRestoreInstanceState(Bundle state) {}

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        home.handleIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        home.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        moving = false;
        held = null;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        home.back();
    }

    /** The Wi-Fi button's new job: turns the reorder mode on or off. */
    void toggleMoveMode() {
        moving = !moving;
        held = null;
        toast(moving
                ? "Sıralama AÇIK: OK ile tut, yön tuşlarıyla taşı, tekrar OK ile bırak. Çıkış: Geri"
                : "Sıralama kapalı");
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (!moving) return super.dispatchKeyEvent(e);
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        boolean first = down && e.getRepeatCount() == 0;

        if (k == KeyEvent.KEYCODE_BACK) {
            if (first) {
                if (held != null) {
                    held = null;
                    toast("Bırakıldı");
                } else {
                    toggleMoveMode();
                }
            }
            return true;
        }

        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER
                || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        boolean dpad = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT
                || k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN;

        if (held != null) {
            if (ok) {
                if (first) {
                    held = null;
                    toast("Bırakıldı");
                }
                return true;
            }
            if (dpad) {
                if (down) {
                    boolean back = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_UP;
                    home.move(held, back ? -1 : 1);
                }
                return true;
            }
            return super.dispatchKeyEvent(e);
        }

        if (ok) {
            View focus = getCurrentFocus();
            Object tag = focus == null ? null : focus.getTag();
            if (tag instanceof String) {
                if (first) {
                    held = (String) tag;
                    toast("Tutuldu: yön tuşlarıyla taşı");
                }
                return true;   // swallowed, so OK does not launch the app
            }
        }
        return super.dispatchKeyEvent(e);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
