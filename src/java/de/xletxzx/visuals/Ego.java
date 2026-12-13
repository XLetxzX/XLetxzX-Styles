package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;

import java.util.List;

/**
 * "Hide in first person" of the Extras pages: while you look through your own eyes nothing of that extra is drawn,
 * in F5 it is there as always. Pages that only exist in first person (crosshair, view model, small hand ...) or draw
 * nothing in the game have no such switch.
 */
public final class Ego {
    private Ego() {}

    public static final int DROPS = ExtrasPanel.DROPS, PHYS = ExtrasPanel.PHYS;
    static final String LABEL = "Hide in first person";

    static final List<Integer> PAGES = List.of(ExtrasPanel.HUD, ExtrasPanel.ARMORT, ExtrasPanel.WAYPOINTS, ExtrasPanel.SPOTIFY, ExtrasPanel.SCORE,
        ExtrasPanel.POP, ExtrasPanel.CHAMS, ExtrasPanel.HIT, ExtrasPanel.BLOCK, ExtrasPanel.DROPS, ExtrasPanel.PHYS, ExtrasPanel.BLUR, ExtrasPanel.SATU,
        ExtrasPanel.COS, ExtrasPanel.AURA, ExtrasPanel.EFFECTS, ExtrasPanel.KILL, ExtrasPanel.SCHAT);

    static boolean can(int page) { return PAGES.contains(page); }

    /** Is the switch of this page on? (The aura had its own switch before, it is still used.) */
    static boolean on(int page) { return page == ExtrasPanel.AURA ? !Config.get().trail.firstPerson : Config.get().ego.contains(page); }

    static void set(int page, boolean hide) {
        if (page == ExtrasPanel.AURA) Config.get().trail.firstPerson = !hide;
        else if (hide) Config.get().ego.add(page);
        else Config.get().ego.remove(page);
        Config.save();
    }

    /** True while this extra must not be drawn: its switch is on and you are in first person. */
    public static boolean hidden(int page) {
        return on(page) && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }
}
