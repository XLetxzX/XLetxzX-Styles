package de.xletxzx.visuals;

/** Shared flag between NameBgMixin and NameBgStorageMixin (render thread only). */
public final class NameBgState {
    private NameBgState() {}
    public static boolean noBg;
}
