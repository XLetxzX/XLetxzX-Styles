package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

import java.util.HashMap;
import java.util.Map;

/**
 * Not Enough Animations (own version of the ideas): nicer third person poses for players -
 * eating / drinking at the mouth, climbing ladders, rowing a boat, reins on horses and a pose per item
 * (forward, both hands, raised up, at the chest). Poses blend in and out smoothly and follow the head.
 * Only the pose of the model changes; nothing is sent to the server.
 */
public final class Nea {
    private Nea() {}

    public static final String[] POSES = {"Normal", "Forward", "Both hands", "Raised up", "At the chest"};

    private static final int RA = 0, LA = 1, RL = 2, LL = 3;

    /** Per player: how far each limb is blended into its pose (0..1) and the last pose it had. */
    private static final class St {
        final float[] w = new float[4];
        final float[][] t = new float[4][3];
        long last = System.nanoTime();
        long seen;
    }

    private static final Map<Integer, St> STATES = new HashMap<>();
    private static long lastClean;

    // pose of this call
    private static final float[][] T = new float[4][3];
    private static final boolean[] ON = new boolean[4];

    public static int pose(ItemStack st) {
        if (st == null || st.isEmpty()) return 0;
        Config.Nea c = Config.get().nea;
        if (c == null || c.poses == null) return 0;
        Integer p = c.poses.get(BuiltInRegistries.ITEM.getKey(st.getItem()).getPath());
        return p != null ? p : c.allPose;   // own pose first, else the "All items" pose
    }

    // ---- status for the tab: does the hook run, and did something go wrong?
    static volatile long lastRun, lastPose;
    static volatile String lastError = "";
    private static int errors;

    /** Something went wrong while posing: written to the log (first 5 times, with where it happened) and shown in the tab. */
    public static void error(Throwable t) {
        lastError = t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
        if (errors++ < 5) {
            System.err.println("[XLetxzX] Not Enough Animations failed: " + t);
            StackTraceElement[] st = t.getStackTrace();
            for (int i = 0; i < Math.min(6, st.length); i++) System.err.println("    at " + st[i]);
        }
    }

    /** Called after Minecraft has posed a humanoid model. */
    public static void apply(HumanoidModel<?> m, HumanoidRenderState s) {
        lastRun = System.currentTimeMillis();
        Config.Nea c = Config.get().nea;
        if (c == null || !c.on || !(s instanceof AvatarRenderState a)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (!c.others && (mc.player == null || a.id != mc.player.getId())) return;
        for (int i = 0; i < 4; i++) ON[i] = false;
        boolean special = s.isFallFlying || s.isVisuallySwimming || s.hasPose(net.minecraft.world.entity.Pose.SLEEPING);
        boolean swing = hitTime(s) > 0.0f;
        if (!special) build(m, s, a, c, mc, swing);
        if (ON[0] || ON[1] || ON[2] || ON[3]) lastPose = System.currentTimeMillis();
        blend(m, s, a.id, c.smooth, special);
    }

    private static float crouch, bob;

    private static void set(int limb, float x, float y, float z) { ON[limb] = true; T[limb][0] = x + (limb < 2 ? crouch : 0f); T[limb][1] = y; T[limb][2] = z; }

    /** The item in the right / left hand (before 1.21.11 the render state does not know it: then from the player). */
    private static ItemStack handItem(HumanoidRenderState s, Entity e, boolean right) {
        //#if MC >= 1.21.11
        return right ? s.rightHandItemStack : s.leftHandItemStack;
        //#else
        //$$ if (!(e instanceof LivingEntity le)) return ItemStack.EMPTY;
        //$$ return (s.mainArm == HumanoidArm.RIGHT) == right ? le.getMainHandItem() : le.getOffhandItem();
        //#endif
    }

    /** The item that is being used (eaten, drunk ...) with this arm. */
    private static ItemStack usedItem(HumanoidRenderState s, Entity e, HumanoidArm arm) {
        //#if MC >= 1.21.11
        return s.getUseItemStackForArm(arm);
        //#else
        //$$ return e instanceof LivingEntity le ? le.getUseItem() : ItemStack.EMPTY;
        //#endif
    }

    private static void build(HumanoidModel<?> m, HumanoidRenderState s, AvatarRenderState a, Config.Nea c, Minecraft mc, boolean swing) {
        Entity e = mc.level.getEntity(a.id);
        float head = clampHead(m.head.xRot), hy = clampYaw(m.head.yRot);
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        // sneaking bends the body forward: Minecraft adds 0.4 to the arms then, so our arm poses keep that too
        crouch = s.isCrouching ? 0.4f : 0f;
        // a small bob while walking, like the arms still move a little (Not Enough Animations keeps that too)
        bob = c.still ? 0f : (float) Math.cos(s.walkAnimationPos * 0.6662f) * 0.08f * Math.min(1f, s.walkAnimationSpeed);

        // ---- eating / drinking: the hand comes to the mouth (food is chewed)
        if (c.eat && s.isUsingItem && s.useItemHand != null) {
            HumanoidArm arm = s.useItemHand == InteractionHand.MAIN_HAND ? s.mainArm : s.mainArm.getOpposite();
            ItemStack st = usedItem(s, e, arm);
            ItemUseAnimation an = st == null ? ItemUseAnimation.NONE : st.getUseAnimation();
            if (an == ItemUseAnimation.EAT || an == ItemUseAnimation.DRINK) {
                boolean right = arm == HumanoidArm.RIGHT;
                float side = right ? 1f : -1f;
                boolean drink = an == ItemUseAnimation.DRINK;
                float x = head - (drink ? 1.85f : 1.65f);
                if (!drink) x += 0.08f * (float) Math.sin(s.ticksUsingItem * 1.9f);   // chewing
                set(right ? RA : LA, x, hy - 0.62f * side, 0f);
                if (c.still) rest(right ? LA : RA, s, true);
                return;
            }
        }

        // ---- climbing a ladder / vine: arms reach up one after another, legs step
        if (c.ladder && e instanceof LivingEntity le && le.onClimbable() && !le.onGround() && !s.isPassenger) {
            float ph = (float) (e.getPosition(pt).y * 3.2);
            float sw = (float) Math.sin(ph);
            set(RA, -2.45f + sw * 0.35f, 0f, 0.1f);
            set(LA, -2.45f - sw * 0.35f, 0f, -0.1f);
            set(RL, -0.6f * Math.max(0f, sw), 0f, 0f);
            set(LL, -0.6f * Math.max(0f, -sw), 0f, 0f);
            return;
        }

        // ---- falling: the arms go up and flail a little (only a real fall, not a normal jump)
        if (c.fall && e != null && !s.isPassenger && !e.onGround() && e.getDeltaMovement().y < -0.55 && !e.isInWater()
                && !(e instanceof LivingEntity fl && fl.onClimbable())) {
            float k = (float) Math.min(1.0, (-e.getDeltaMovement().y - 0.55) * 2.5);
            float t = (e.tickCount + pt) * 0.9f;
            set(RA, -2.5f * k + (float) Math.sin(t) * 0.25f * k, 0f, 0.55f * k);
            set(LA, -2.5f * k + (float) Math.cos(t) * 0.25f * k, 0f, -0.55f * k);
            set(RL, (float) Math.sin(t * 0.7f) * 0.3f * k, 0f, 0.12f * k);
            set(LL, -(float) Math.sin(t * 0.7f) * 0.3f * k, 0f, -0.12f * k);
            return;
        }

        Entity v = e == null ? null : e.getVehicle();
        String vt = v == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).getPath();
        // ---- boat: both hands on the paddles, they row while the boat moves
        if (c.boat && s.isPassenger && v != null && (vt.endsWith("boat") || vt.endsWith("raft")) && !s.isUsingItem) {
            boolean moving = v.getDeltaMovement().horizontalDistanceSqr() > 1.0e-4;
            float t = (e.tickCount + pt) * 0.45f;
            float r = moving ? (float) Math.sin(t) : 0f, r2 = moving ? (float) Math.cos(t) : 0f;
            set(RA, -0.95f + r * 0.45f, 0.2f, 0.15f + r2 * 0.1f);
            set(LA, -0.95f + r * 0.45f, -0.2f, -0.15f - r2 * 0.1f);
            return;
        }
        // ---- horse, donkey, mule, camel: hands on the reins
        if (c.horse && s.isPassenger && (vt.contains("horse") || vt.equals("donkey") || vt.equals("mule") || vt.contains("camel")) && !s.isUsingItem) {
            float bob = (float) Math.sin(s.walkAnimationPos * 0.6f) * 0.08f * Math.min(1f, s.walkAnimationSpeed * 2f);
            set(RA, -0.6f + bob, -0.28f, 0f);
            set(LA, -0.6f + bob, 0.28f, 0f);
            return;
        }

        // ---- still hands: arms that hold an item and have no other pose hang down calmly instead of swinging with every step
        if (c.still && !s.isPassenger) { rest(RA, s, false); rest(LA, s, false); }
        if (!c.held || s.isUsingItem) return;
        // ---- pose per item (the list at the top of the tab)
        ItemStack ir = handItem(s, e, true), il = handItem(s, e, false);
        int pr = pose(ir), pl = pose(il);
        boolean emptyR = ir.isEmpty(), emptyL = il.isEmpty();
        // both hands: only if the other hand is free (or holds the same pose)
        if ((pr == 2 && (emptyL || pl == 2)) || (pl == 2 && (emptyR || pr == 2))) {
            // both hands hold it in front of the body (like a map): arms come together and follow where you look
            float hx = head * 0.75f - 1.0f + bob * 0.3f;
            set(RA, hx, hy * 0.9f - 0.38f, 0.05f);
            set(LA, hx, hy * 0.9f + 0.38f, -0.05f);
            return;
        }
        // "Normal" leaves special poses alone (loaded crossbow ...)
        boolean two = s.rightArmPose.isTwoHanded() || s.leftArmPose.isTwoHanded();
        one(RA, emptyR || pr == 0 && (two || s.rightArmPose != HumanoidModel.ArmPose.ITEM) ? -1 : pr, 1f, head, hy);
        one(LA, emptyL || pl == 0 && (two || s.leftArmPose != HumanoidModel.ArmPose.ITEM) ? -1 : pl, -1f, head, hy);
    }

    /**
     * The calm arm: Minecraft's own standing pose without the walking swing. Only for a simply held
     * item - an empty hand stays completely normal, and bow, crossbow, shield, trident ... keep the pose Minecraft gives them.
     */
    private static void rest(int limb, HumanoidRenderState s, boolean always) {
        HumanoidModel.ArmPose own = limb == RA ? s.rightArmPose : s.leftArmPose, other = limb == RA ? s.leftArmPose : s.rightArmPose;
        if (own == HumanoidModel.ArmPose.EMPTY) return;   // nothing in this hand: normal Minecraft arm
        boolean item = own == HumanoidModel.ArmPose.ITEM;
        if (!always && (!item || other.isTwoHanded())) return;
        float side = limb == RA ? 1f : -1f, age = s.ageInTicks;
        // the tiny breathing movement stays, so the arms do not look frozen
        set(limb, (item ? -0.314f : 0f) + (float) Math.sin(age * 0.067f) * 0.05f * side, 0f,
            ((float) Math.cos(age * 0.09f) * 0.05f + 0.05f) * side);
    }

    /** Pose of one arm (side 1 = right, -1 = left, p -1 = empty hand). The arm follows the head up / down and left / right. */
    private static void one(int limb, int p, float side, float head, float hy) {
        switch (p) {
            // Normal: the item is held up in front at shoulder height, a bit to the side (like the user's picture)
            case 0 -> set(limb, -1.3f + head * 0.5f + bob * side * 0.4f, hy * 0.6f, 0.1f * side);
            case 1, 2 -> set(limb, head * 0.8f - 0.95f + bob * side * 0.5f, hy * 0.8f - 0.1f * side, 0f);   // held in front (2 = other hand busy)
            case 3 -> set(limb, -2.6f + head * 0.2f, hy * 0.3f, 0.15f * side);                                  // raised up high
            case 4 -> set(limb, -1.0f + head * 0.3f + bob * 0.3f, -0.75f * side + hy * 0.3f, 0f);                // at the chest
            default -> { }
        }
    }

    /** Blends every limb from Minecraft's pose to ours; when a pose ends it fades out instead of snapping. */
    private static void blend(HumanoidModel<?> m, HumanoidRenderState s, int id, boolean smooth, boolean snapArmsOff) {
        long now = System.nanoTime();
        if (now - lastClean > 5_000_000_000L) {
            lastClean = now;
            STATES.values().removeIf(st -> now - st.seen > 5_000_000_000L);
        }
        St st = STATES.get(id);
        boolean any = ON[0] || ON[1] || ON[2] || ON[3];
        if (st == null) {
            if (!any) return;
            st = new St();
            STATES.put(id, st);
        }
        st.seen = now;
        float dt = Math.min(0.1f, (now - st.last) / 1.0e9f);
        boolean adv = dt > 0.0005f;          // the armor models pose again in the same frame: count time once
        if (adv) st.last = now;
        float step = !smooth ? 1f : adv ? dt * 7f : 0f;
        ModelPart[] parts = {m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
        for (int i = 0; i < 4; i++) {
            if (ON[i]) {
                st.t[i][0] = T[i][0]; st.t[i][1] = T[i][1]; st.t[i][2] = T[i][2];
                st.w[i] = Math.min(1f, st.w[i] + step);
            } else {
                st.w[i] = (snapArmsOff && i < 2) ? 0f : Math.max(0f, st.w[i] - step);
            }
            float w = ease(st.w[i]);
            if (w <= 0f) continue;
            ModelPart p = parts[i];
            p.xRot = lerp(p.xRot, st.t[i][0], w);
            p.yRot = lerp(p.yRot, st.t[i][1], w);
            p.zRot = lerp(p.zRot, st.t[i][2], w);
            if (i < 2 && hitTime(s) > 0f) swing(m, s, p, i == RA, w);   // hitting: the swing is added on top of the pose
        }
    }

    /**
     * Minecraft's hit swing as an offset (same maths as vanilla). The pose replaced the arm, so the part of
     * the swing that was lost (w = how much of the pose is shown) is added again - the pose stays while hitting.
     */
    private static void swing(HumanoidModel<?> m, HumanoidRenderState s, ModelPart p, boolean right, float w) {
        float at = hitTime(s);
        boolean leftHits = hitsLeft(s);
        float bodyY = (float) Math.sin(Math.sqrt(at) * Math.PI * 2) * 0.2f * (leftHits ? -1f : 1f);
        float dx = 0f, dy = bodyY, dz = 0f;
        if (!right) dx += bodyY;
        if (right != leftHits) {   // this arm is the one that hits
            float f = 1f - at; f *= f; f *= f; f = 1f - f;
            float f1 = (float) Math.sin(f * Math.PI);
            float f2 = (float) Math.sin(at * Math.PI) * -(m.head.xRot - 0.7f) * 0.75f;
            dx -= f1 * 1.2f + f2;
            dy += bodyY * 2f;
            dz += (float) Math.sin(at * Math.PI) * -0.4f;
        }
        p.xRot += dx * w; p.yRot += dy * w; p.zRot += dz * w;
    }

    /** How far the hit swing is (0 = no swing, 1 = done) and which arm does it. */
    private static float hitTime(HumanoidRenderState s) {
        //#if MC >= 26.3
        //$$ return s.swingAnimation;
        //#else
        return s.attackTime;
        //#endif
    }
    private static boolean hitsLeft(HumanoidRenderState s) {
        //#if MC >= 26.3
        //$$ boolean off = s.currentSwing != null && s.currentSwing.hand() == net.minecraft.world.InteractionHand.OFF_HAND;
        //$$ return (s.mainArm == HumanoidArm.LEFT) != off;
        //#else
        return s.attackArm == HumanoidArm.LEFT;
        //#endif
    }

    private static float ease(float t) { return t * t * (3f - 2f * t); }
    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private static float clampHead(float x) { return Math.max(-1.0f, Math.min(1.0f, x)); }
    private static float clampYaw(float x) { return Math.max(-0.8f, Math.min(0.8f, x)); }
}
