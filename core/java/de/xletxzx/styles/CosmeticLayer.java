package de.xletxzx.styles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the 3D cosmetics on YOUR player only (in the world and in the menu preview). */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

    @Override
    public void submit(PoseStack ps, SubmitNodeCollector col, int light, AvatarRenderState st, float yRot, float xRot) {
        try {
            if (!SelfArmor.isMine(st) || st.isInvisible) return;
            Config.Cosmetics c = Config.get().cos;
            if (c.slot.isEmpty()) return;
            for (String slot : Cosmetics3D.SLOTS) {
                String v = c.slot.get(slot);
                if (v == null || v.isEmpty()) continue;
                if (slot.equals("hat") && c.hideUnderHelmet && st.headEquipment != null && !st.headEquipment.isEmpty()) continue;
                Cosmetics3D.Shape s = Cosmetics3D.resolve(v);
                if (s == null) continue;
                Identifier pic = Cosmetics3D.picture(c.slotPic.get(slot));
                ModelPart part = Cosmetics3D.onBody(slot) ? getParentModel().body : getParentModel().head;
                ps.pushPose();
                part.translateAndRotate(ps);
                Cosmetics3D.place(ps, slot, s);
                if (pic != null) {
                    col.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(pic), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, true, light));
                } else if (s.imported) {
                    for (int i = 0; i < s.textures.size(); i++) {
                        final int ti = i;
                        col.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(s.textures.get(i)), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, ti, false, light));
                    }
                } else {
                    col.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(Cosmetics3D.white()), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, false, light));
                }
                ps.popPose();
            }
        } catch (Throwable ignored) {}
    }
}
