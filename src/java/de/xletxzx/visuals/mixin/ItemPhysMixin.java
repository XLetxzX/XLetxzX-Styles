package de.xletxzx.visuals.mixin;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dropped items: Item Physics (lie flat) and Fancy Loot (styles: 2D, 2D spinning, lying flat, still, flat tiles, size, speed).
 * Fancy Loot wins when both are on.
 */
@Mixin(targets = "net.minecraft.client.renderer.entity.ItemEntityRenderer")
public abstract class ItemPhysMixin {
    @Unique private static boolean xletxzx$pushed;

    //#if MC >= 1.21.9
    @Inject(method = "submit", at = @At("HEAD"), require = 0)
    private void xletxzx$head(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes, net.minecraft.client.renderer.state.CameraRenderState cam, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$head(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#endif
        xletxzx$pushed = false;
        Config c = Config.get();
        Config.Loot l = c.loot;
        if (l != null && l.on && !de.xletxzx.visuals.Ego.hidden(de.xletxzx.visuals.Ego.DROPS)) {
            pose.pushPose();
            xletxzx$pushed = true;
            float s = Math.max(0.3f, Math.min(3f, l.size / 100f));
            float speed = Math.max(0f, l.speed / 100f);
            switch (l.style) {
                case 1 -> {   // 2D: a flat picture that always turns to you, no bobbing
                    double yaw = xletxzx$yawToCam(state);
                    state.ageInTicks = 0f; state.bobOffset = 0f;
                    pose.mulPose(Axis.YP.rotation((float) yaw));
                    pose.scale(s, s, s * 0.04f);
                }
                case 2 -> {   // 2D spinning: a flat picture that spins and bobs (spin done here, so it can be flat)
                    float age = state.ageInTicks * speed, off = state.bobOffset;
                    state.ageInTicks = 0f; state.bobOffset = 0f;
                    pose.translate(0f, (float) Math.sin(age / 10f + off) * 0.1f, 0f);
                    pose.mulPose(Axis.YP.rotation(age / 20f + off));
                    pose.scale(s, s, s * 0.04f);
                }
                case 3 -> {   // lying flat on the ground, each item turned a bit differently
                    xletxzx$onGround(state, pose, s, 1f, true, true);
                }
                case 4 -> {   // standing still: no spinning, no bobbing
                    state.ageInTicks = 0f;
                    pose.scale(s, s, s);
                }
                case 5 -> {   // flat tiles: lying flat and paper thin
                    xletxzx$onGround(state, pose, s, 0.04f, true, true);
                }
                default -> {  // normal, only size and speed
                    state.ageInTicks *= speed;
                    pose.scale(s, s, s);
                }
            }
            return;
        }
        Config.Phys p = c.phys;
        if (!p.on || de.xletxzx.visuals.Ego.hidden(de.xletxzx.visuals.Ego.PHYS)) return;
        pose.pushPose();
        xletxzx$pushed = true;
        float size = Math.max(0.3f, Math.min(3f, p.size / 100f));
        if (p.flat) xletxzx$onGround(state, pose, size, 1f, p.turn, p.upright);
        else pose.scale(size, size, size);
    }

    /**
     * Puts the item exactly on the ground, each one turned a bit differently. Flat items lie on their back,
     * blocks stay upright on their bottom. depth < 1 presses everything flat (tiles).
     * Minecraft moves the model up after this, so that height is taken off again inside the turned space.
     */
    @Unique
    private static void xletxzx$onGround(ItemEntityRenderState state, PoseStack pose, float s, float depth, boolean turned, boolean upright) {
        float turn = turned ? state.bobOffset : 0f;
        state.ageInTicks = 0f; state.bobOffset = 0f;   // no spinning, no bobbing
        if (state.item.isEmpty()) return;
        final float gap = 0.004f;                      // no flicker with the block below
        //#if MC >= 1.21.5
        net.minecraft.world.phys.AABB b = state.item.getModelBoundingBox();
        float zs = (float) b.getZsize(), ys = (float) b.getYsize();
        pose.translate(0f, gap, 0f);
        pose.mulPose(Axis.YP.rotation(turn));
        if (upright && depth >= 1f && zs >= ys * 0.6f) {          // a block: Minecraft lets its bottom hover at 0.1 + 0.0625
            pose.scale(s, s, s);
            pose.translate(0f, -0.1625f, 0f);
            return;
        }
        float half = zs / 2f;
        if (zs <= 0.0625f) half += zs * 1.5f * (Math.max(1, state.count) - 1) / 2f;   // a stack is a small pile
        pose.translate(0f, half * s * depth, 0f);
        pose.mulPose(Axis.XP.rotationDegrees(-90f));
        pose.scale(s, s, s * depth);
        float up = 0.1625f - (float) b.minY;
        pose.translate(-(float) (b.minX + b.maxX) / 2f, -(float) (b.minY + b.maxY) / 2f - up, -(float) (b.minZ + b.maxZ) / 2f);
        //#else
        //$$ boolean block = state.item.isGui3d();
        //$$ pose.translate(0f, gap, 0f);
        //$$ pose.mulPose(Axis.YP.rotation(turn));
        //$$ if (block && upright && depth >= 1f) { pose.scale(s, s, s); pose.translate(0f, -0.225f, 0f); return; }
        //$$ pose.translate(0f, (block ? 0.125f : 0.016f) * s * depth, 0f);
        //$$ pose.mulPose(Axis.XP.rotationDegrees(-90f));
        //$$ pose.scale(s, s, s * depth);
        //$$ pose.translate(0f, -0.35f, 0f);
        //#endif
    }

    /** Angle around Y that turns the item's front (+z) to the camera. */
    @Unique
    private static double xletxzx$yawToCam(ItemEntityRenderState state) {
        try {
            net.minecraft.world.phys.Vec3 cp = de.xletxzx.visuals.V.camPos(net.minecraft.client.Minecraft.getInstance());
            return Math.atan2(cp.x - state.x, cp.z - state.z);
        } catch (Throwable t) {
            return 0;
        }
    }

    //#if MC >= 1.21.9
    @Inject(method = "submit", at = @At("RETURN"), require = 0)
    private void xletxzx$tail(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes, net.minecraft.client.renderer.state.CameraRenderState cam, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$tail(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#endif
        if (xletxzx$pushed) { pose.popPose(); xletxzx$pushed = false; }
    }
}
