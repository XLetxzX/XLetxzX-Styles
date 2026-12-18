package de.xletxzx.visuals;

import net.minecraft.resources.Identifier;

/** Extras > Icon: which mod icon this player uses everywhere (0 = star, 1 = star with Christmas hat). */
public final class ModLogo {
    private ModLogo() {}

    private static final Identifier ICON = Identifier.fromNamespaceAndPath("xletxzx", "icon.png");
    private static final Identifier ICON_HAT = Identifier.fromNamespaceAndPath("xletxzx", "icon_hat.png");
    private static final Identifier SMALL = Identifier.fromNamespaceAndPath("xletxzx", "textures/font/modicon.png");
    private static final Identifier SMALL_HAT = Identifier.fromNamespaceAndPath("xletxzx", "textures/font/modicon_hat.png");

    public static boolean hat() {
        try { return Config.get().icon == 1; } catch (Throwable t) { return false; }
    }

    /** The big icon (256 x 256): title screen, menu, updates, inventory button. */
    public static Identifier icon() { return hat() ? ICON_HAT : ICON; }

    /** The small icon (54 x 54) next to names. */
    public static Identifier small() { return hat() ? SMALL_HAT : SMALL; }

    /** The font with the icon letter for names, tab list and chat. */
    public static String font() { return hat() ? "modicon_hat" : "modicon"; }

    /** The big icon as a file inside the jar (window icon). */
    public static String path() { return hat() ? "/assets/xletxzx/icon_hat.png" : "/assets/xletxzx/icon.png"; }
}
