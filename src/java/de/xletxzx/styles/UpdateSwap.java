package de.xletxzx.styles;

/**
 * Bridge for builds before this one: their updater starts the helper of the new jar under this old name.
 * Without it their update would never be installed. Everything happens in {@link de.xletxzx.visuals.UpdateSwap}.
 */
public final class UpdateSwap {
    private UpdateSwap() {}

    public static void main(String[] a) throws Exception { de.xletxzx.visuals.UpdateSwap.main(a); }
}