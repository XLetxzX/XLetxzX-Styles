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

    private static final Identifier CREEPER = Identifier.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
    private static final Identifier WITHER = Identifier.withDefaultNamespace("textures/entity/wither/wither_armor.png");
    private static final Identifier WIND = Identifier.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
    private PlayerModel wide, slim;

    /** A slightly bigger copy of the player model for the effect "shell" (like the charged creeper). */
    private PlayerModel shell(boolean isSlim) {
        if (isSlim) {
            if (slim == null) slim = new PlayerModel(net.minecraft.client.model.geom.builders.LayerDefinition.create(
                PlayerModel.createMesh(new net.minecraft.client.model.geom.builders.CubeDeformation(0.55f), true), 64, 64).bakeRoot(), true);
            return slim;
        }
        if (wide == null) wide = new PlayerModel(net.minecraft.client.model.geom.builders.LayerDefinition.create(
            PlayerModel.createMesh(new net.minecraft.client.model.geom.builders.CubeDeformation(0.55f), false), 64, 64).bakeRoot(), false);
        return wide;
    }

    /** Body effects: Creeper Charge, Wither shield, Wind, Enchanted shine - over your whole skin. */
    private void effect(PoseStack ps, SubmitNodeCollector col, int light, AvatarRenderState st, Config.Cosmetics c) {
        String e = c.effect;
        if (e == null || e.isEmpty()) return;
        boolean isSlim = st.skin != null && st.skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        PlayerModel m = shell(isSlim);
        float t = st.ageInTicks * c.effectSpeed / 100f;
        int rgb = c.effectRainbow ? Ui.hsv((t * 0.01f) % 1f, 0.8f, 1f) : c.effectColor;
        float k = Math.max(0.05f, Math.min(1f, c.effectStrength / 100f));
        int color = 0xFF000000 | (Ui.mix(0xFF000000, rgb | 0xFF000000, k) & 0xFFFFFF);
        net.minecraft.client.renderer.rendertype.RenderType rt;
        switch (e) {
            case "wither": rt = RenderTypes.energySwirl(WITHER, (float) Math.cos(t * 0.02f) * 3 % 1f, t * 0.01f % 1f); break;
            case "wind": rt = RenderTypes.breezeWind(WIND, t * 0.02f % 1f, 0); break;
            case "glint": rt = RenderTypes.entityGlint(); color = 0xFFFFFFFF; break;
            default: rt = RenderTypes.energySwirl(CREEPER, t * 0.01f % 1f, t * 0.01f % 1f); break;
        }
        col.order(1).submitModel(m, st, ps, rt, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, color, null, 0, null);
    }

    @Override
    public void submit(PoseStack ps, SubmitNodeCollector col, int light, AvatarRenderState st, float yRot, float xRot) {
        try {
            if (!SelfArmor.isMine(st) || st.isInvisible) return;
            Config.Cosmetics c = Config.get().cos;
            try { effect(ps, col, light, st, c); } catch (Throwable ignored) {}
            if (c.slot.isEmpty()) return;
            for (String slot : Cosmetics3D.SLOTS) {
                String v = c.slot.get(slot);
                if (v == null || v.isEmpty()) continue;
                if (slot.equals("hat") && c.hideUnderHelmet && st.headEquipment != null && !st.headEquipment.isEmpty()) continue;
                Cosmetics3D.Shape s = Cosmetics3D.resolve(v);
                if (s == null) continue;
                Identifier pic = Cosmetics3D.picture(c.slotPic.get(slot));
                ps.pushPose();
                if (Cosmetics3D.isAura(slot)) {
                    // the aura is around the whole player (not on a body part), glows and is see-through
                    Cosmetics3D.place(ps, slot, s);
                    final int glow = 15728880;
                    Identifier tex = pic != null ? pic : Cosmetics3D.white();
                    final boolean usePic = pic != null;
                    if (s.imported && !usePic) {
                        for (int i = 0; i < s.textures.size(); i++) {
                            final int ti = i;
                            col.submitCustomGeometry(ps, RenderTypes.entityTranslucent(s.textures.get(i)), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, ti, false, glow));
                        }
                    } else col.submitCustomGeometry(ps, RenderTypes.entityTranslucent(tex), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, usePic, glow));
                    ps.popPose();
                    continue;
                }
                ModelPart part = Cosmetics3D.onBody(slot) ? getParentModel().body : getParentModel().head;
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
