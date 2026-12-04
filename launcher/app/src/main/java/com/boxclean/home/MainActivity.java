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
    private String layoutId;
    /** The app being moved, or null when not reordering. */
    private String held;
    /** The OK press that started or ended reordering: its repeats and release must not reach the app. */
    private boolean swallowOk;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        layoutId = Layouts.saved(this);
        switch (layoutId) {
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
        stopMoving(false);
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
        stopMoving(false);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        home.back();
    }

    private void startMoving(String pkg) {
        held = pkg;
        home.sorting(true, pkg);
        toast("Sıralama: yön tuşlarıyla taşı, OK ile bitir");
    }

    private void stopMoving(boolean announce) {
        if (held == null) return;
        String pkg = held;
        held = null;
        home.sorting(false, pkg);
        if (announce) toast("Sıra kaydedildi");
    }

    /** How far a D-pad key moves the held app in the order; 0 when the layout does not use that key. */
    private int delta(int k) {
        boolean left = k == KeyEvent.KEYCODE_DPAD_LEFT, right = k == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean up = k == KeyEvent.KEYCODE_DPAD_UP, down = k == KeyEvent.KEYCODE_DPAD_DOWN;
        switch (layoutId) {
            case Layouts.RIBBON:
            case Layouts.SPOTLIGHT:
                return left ? -1 : right ? 1 : 0;
            case Layouts.RAIL:
            case Layouts.EDITORIAL:
                return up ? -1 : down ? 1 : 0;
            default:   // Classic: four to a row (Bento uses arrange)
                return left ? -1 : right ? 1 : up ? -4 : down ? 4 : 0;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        int repeat = e.getRepeatCount();
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER
                || k == KeyEvent.KEYCODE_NUMPAD_ENTER;

        if (held == null) {
            if (!ok) return super.dispatchKeyEvent(e);
            if (swallowOk) {
                if (!down) swallowOk = false;
                return true;
            }
            if (down && repeat >= 1) {   // OK held down on an app: start reordering
                View focus = getCurrentFocus();
                Object tag = focus == null ? null : focus.getTag();
                String pkg = tag instanceof String ? (String) tag : home.focusedApp();
                if (pkg != null) {
                    if (focus != null) focus.setPressed(false);   // so releasing OK does not launch it
                    swallowOk = true;
                    startMoving(pkg);
                    return true;
                }
            }
            return super.dispatchKeyEvent(e);
        }

        // Reordering
        if (k == KeyEvent.KEYCODE_BACK) {
            if (down && repeat == 0) stopMoving(true);
            return true;
        }
        if (ok) {
            if (down && repeat == 0 && !swallowOk) {
                stopMoving(true);
                swallowOk = true;   // swallow this press's release too
            } else if (!down) {
                swallowOk = false;
            }
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT
                || k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (down) {
                if (Layouts.BENTO.equals(layoutId)) home.arrange(held, k);
                else {
                    int d = delta(k);
                    if (d != 0) home.move(held, d);
                }
            }
            return true;   // keys the layout does not use are swallowed too
        }
        return super.dispatchKeyEvent(e);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
