package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

/**
 * Shield Fixes: shows the shield of other players the way it really is.
 *
 * Servers often send "is blocking" late, wrong or not at all, so the shield of an opponent can stay raised
 * while he is not blocking, or stay down while he blocks. This fixes the picture (only what YOU see):
 *  - stuck shield: a player who starts attacking while his shield is shown up cannot be blocking - the shield
 *    is shown down while he attacks (a hit from behind or during the first 0.25 s of blocking does NOT count:
 *    that happens with a real raised shield too)
 *  - missing shield: when the "shield block" sound plays at a player, his shield is shown raised for a moment
 *  - not blocking = the shield is simply held in the hand
 */
public final class ShieldSync {
    private ShieldSync() {}

    /** true while Minecraft fills the render state of an entity (only then the shown state is changed) */
    public static boolean rendering;
    public static boolean hookLogged;
    private static int changeLogs;

    private static final class St {
        boolean prevRaw, down, prevSwinging;
        long upUntil, downUntil;
        int rawTicks, prevSwingTime;
    }

    private static final Map<Integer, St> STATE = new HashMap<>();
    private static double[] blockSound;   // x, y, z, time of the last shield block sound

    static boolean on() {
        Config.ShieldFix f = Config.get().shieldFix;
        return f != null && f.on;
    }

    /** Called for every sound that starts. */
    public static void sound(String path, double x, double y, double z) {
        if (path != null && path.contains("shield.block")) blockSound = new double[]{x, y, z, System.currentTimeMillis()};
    }

    private static boolean shield(ItemStack s) { return s != null && s.is(Items.SHIELD); }

    private static InteractionHand shieldHand(LivingEntity e) {
        if (shield(e.getOffhandItem())) return InteractionHand.OFF_HAND;
        if (shield(e.getMainHandItem())) return InteractionHand.MAIN_HAND;
        return null;
    }

    /** Every tick: works out for every other player whether his shield is really up. */
    private static boolean swinging(Player p) {
        //#if MC >= 26.3
        //$$ return p.isSwinging();
        //#else
        return p.swinging;
        //#endif
    }

    /** Only compared with the value of the last tick: smaller = a new swing has started. */
    private static int swingTime(Player p) {
        //#if MC >= 26.3
        //$$ return (int) (p.getSwingAnimation(1f) * 1000f);
        //#else
        return p.swingTime;
        //#endif
    }

    static void tick(Minecraft mc) {
        if (!on() || mc.level == null || mc.player == null) { STATE.clear(); return; }
        Config.ShieldFix f = Config.get().shieldFix;
        long now = System.currentTimeMillis();
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            seen.add(p.getId());
            St s = STATE.computeIfAbsent(p.getId(), k -> new St());
            boolean raw = p.isUsingItem() && shield(p.getUseItem());   // what the server says (outside rendering)
            InteractionHand hand = shieldHand(p);
            s.rawTicks = raw ? s.rawTicks + 1 : 0;
            // a NEW swing (not one that started before the shield went up - "hit, then block" is normal)
            boolean swingStart = swinging(p) && (!s.prevSwinging || swingTime(p) < s.prevSwingTime);
            boolean blockedJustNow = blockSound != null && now - (long) blockSound[3] < 500
                && p.distanceToSqr(blockSound[0], blockSound[1], blockSound[2]) < 3 * 3;
            // stuck shield: attacking while the shield is up is impossible, so a player who starts a new swing
            // after his shield has been up for a moment is not blocking - shown down while he keeps attacking,
            // up again half a second after his last swing (he may block again without the server telling us)
            if (f.unstick && raw && s.rawTicks > 3 && swingStart) s.downUntil = now + f.downMs;
            s.down = raw && now < s.downUntil;
            // a hit was blocked at this player but the server never said he blocks: show it up for a moment
            if (f.blockSound && blockedJustNow && hand != null && !raw) s.upUntil = now + f.upMs;
            if (blockedJustNow) { s.down = false; s.downUntil = 0; }
            if (raw) s.upUntil = 0;   // the server says it again: nothing to add
            s.prevRaw = raw;
            s.prevSwinging = swinging(p);
            s.prevSwingTime = swingTime(p);
        }
        STATE.keySet().retainAll(seen);
    }

    /** -1 = leave it, 0 = shown down, 1 = shown up (only while rendering another player). */
    private static int forced(LivingEntity e) {
        if (!rendering || !(e instanceof Player) || !on()) return -1;
        Minecraft mc = Minecraft.getInstance();
        if (e == mc.player) return -1;
        St s = STATE.get(e.getId());
        if (s == null) return -1;
        int r = -1;
        if (s.down) r = 0;
        else if (System.currentTimeMillis() < s.upUntil && shieldHand(e) != null) r = 1;
        if (r >= 0 && changeLogs < 6) { changeLogs++; System.out.println("[XLetxzX] shield fixes: " + e.getName().getString() + " shown " + (r == 1 ? "blocking" : "not blocking")); }
        return r;
    }

    // ---- used by the mixin on LivingEntity (null = do not change)
    public static Boolean isUsing(LivingEntity e) {
        int f = forced(e);
        return f < 0 ? null : f == 1;
    }

    public static ItemStack useItem(LivingEntity e) {
        int f = forced(e);
        if (f < 0) return null;
        if (f == 0) return ItemStack.EMPTY;
        return e.getItemInHand(shieldHand(e));
    }

    public static InteractionHand hand(LivingEntity e) {
        return forced(e) == 1 ? shieldHand(e) : null;
    }

    public static Integer ticks(LivingEntity e) {
        int f = forced(e);
        return f < 0 ? null : (f == 1 ? 10 : 0);
    }
}
