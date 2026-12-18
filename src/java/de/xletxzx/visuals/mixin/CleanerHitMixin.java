package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Extras > Cleaner Hit: the hit swing of Bedrock Edition. Java twists the item around while it swings; Bedrock only
 * moves it down and forward in a clean chop. Same resting place, so only the swing itself looks different.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class CleanerHitMixin {
    @Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$bedrockSwing(PoseStack pose, HumanoidArm arm, float swing, CallbackInfo ci) {
        try {
            Config.CleanerHit c = Config.get().chit;
            if (c == null || !de.xletxzx.visuals.CleanerHit.use()) return;
            ci.cancel();
            if (swing <= 0f) return;
            // like the clip: first the flat side turns to you and the item comes up a bit, then the tip tilts up
            // towards the middle of the screen and the item goes a little away, then back. No chop down.
            float k = c.strength / 100f;
            int i = arm == HumanoidArm.RIGHT ? 1 : -1;
            float fast = Mth.sin(Mth.sqrt(swing) * (float) Math.PI) * k;   // up quickly, down slowly
            float mid = Mth.sin(swing * (float) Math.PI) * k;              // even curve
            float late = Mth.sin(swing * swing * (float) Math.PI) * k;     // strongest in the second half
            pose.translate(-i * 0.06f * fast, 0.07f * fast, -0.10f * late);
            pose.mulPose(Axis.YP.rotationDegrees(-i * 30f * fast));
            pose.mulPose(Axis.ZP.rotationDegrees(i * 40f * mid));
            pose.mulPose(Axis.XP.rotationDegrees(12f * late));
        } catch (Throwable ignored) {}
    }
}
