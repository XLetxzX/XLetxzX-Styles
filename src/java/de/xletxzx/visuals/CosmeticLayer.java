package de.xletxzx.visuals;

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
    private void effect(PoseStack ps, Out col, int light, AvatarRenderState st, Config.Cosmetics c) {
        shellFx(ps, col, light, st, c.effect, c.effectColor, c.effectRainbow, c.effectStrength, c.effectSpeed);
    }

    /** One shell effect over your skin. type: creeper, wither, wind, glint, glow, pulse, lightningglow. */
    private void shellFx(PoseStack ps, Out col, int light, AvatarRenderState st, String e, int baseColor, boolean rainbow, int strength, int speed) {
        if (e == null || e.isEmpty()) return;
        //#if MC >= 1.21.9
        boolean isSlim = st.skin != null && st.skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        //#else
        //$$ boolean isSlim = st.skin != null && st.skin.model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        //#endif
        PlayerModel m = shell(isSlim);
        float t = st.ageInTicks * speed / 100f;
        int rgb = Tone.rgb(ExtrasPanel.COS, rainbow ? Ui.hsv((t * 0.01f) % 1f, 0.8f, 1f) : baseColor);
        float k = Math.max(0.05f, Math.min(1f, strength / 100f));
        int color = 0xFF000000 | (Ui.mix(0xFF000000, rgb | 0xFF000000, k) & 0xFFFFFF);
        int nol = net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
        if (e.equals("glow") || e.equals("pulse") || e.equals("lightningglow")) {
            // a soft glowing outline of your whole body, always bright; "pulse" breathes in and out
            float p = e.equals("pulse") ? 0.5f + 0.5f * (float) Math.sin(t * 0.15f) : 1f;
            int a = (int) (Math.max(0.12f, k * 0.55f) * 255 * (e.equals("pulse") ? 0.35f + 0.65f * p : 1f));
            int gc = (Math.min(255, a) << 24) | (rgb & 0xFFFFFF);
            ps.pushPose();
            if (e.equals("pulse")) {   // grows a little around the middle of the body
                float s = 1.0f + 0.05f * p;
                ps.translate(0, 0.75f, 0); ps.scale(s, s, s); ps.translate(0, -0.75f, 0);
            }
            col.model(2, m, st, ps, RenderTypes.entityTranslucentEmissive(Cosmetics3D.white()), 15728880, nol, gc);
            ps.popPose();
            if (!e.equals("lightningglow")) return;
            e = "creeper";
        }
        net.minecraft.client.renderer.rendertype.RenderType rt;
        switch (e) {
            case "wither": rt = RenderTypes.energySwirl(WITHER, (float) Math.cos(t * 0.02f) * 3 % 1f, t * 0.01f % 1f); break;
            case "wind": rt = RenderTypes.breezeWind(WIND, t * 0.02f % 1f, 0); break;
            //#if MC >= 26.3
            //$$ case "glint": rt = RenderTypes.trimmedArmorGlint(); color = 0xFFFFFFFF; break;
            //#else
            case "glint": rt = RenderTypes.entityGlint(); color = 0xFFFFFFFF; break;
            //#endif
            default: rt = RenderTypes.energySwirl(CREEPER, t * 0.01f % 1f, t * 0.01f % 1f); break;
        }
        col.model(1, m, st, ps, rt, light, nol, color);
    }

    @Override
    //#if MC >= 1.21.9
    public void submit(PoseStack ps, SubmitNodeCollector nodes, int light, AvatarRenderState st, float yRot, float xRot) {
    //#else
    //$$ public void render(PoseStack ps, SubmitNodeCollector nodes, int light, AvatarRenderState st, float yRot, float xRot) {
    //#endif
        Out col = new Out(nodes);
        try {
            if (!SelfArmor.isMine(st) || st.isInvisible) return;
            Config.Cosmetics c = Config.get().cos;
            try { effect(ps, col, light, st, c); } catch (Throwable ignored) {}
            try { shellFx(ps, col, light, st, c.bodyAura, c.bodyAuraColor, c.bodyAuraRainbow, c.bodyAuraStrength, c.bodyAuraSpeed); } catch (Throwable ignored) {}
            if (c.slot.isEmpty()) return;
            for (String slot : Cosmetics3D.SLOTS) {
                String v = c.slot.get(slot);
                if (v == null || v.isEmpty()) continue;
                if ((slot.equals("hat") || slot.equals("bandana")) && c.hideUnderHelmet && st.headEquipment != null && !st.headEquipment.isEmpty()) continue;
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
                    final int tint = c.auraTint ? (c.auraRainbow ? 1 : (c.auraColor | 0xFF000000)) : 0;
                    if (s.imported && !usePic) {
                        for (int i = 0; i < s.textures.size(); i++) {
                            final int ti = i;
                            col.geo(ps, RenderTypes.entityTranslucent(s.textures.get(i)), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, ti, false, glow));
                        }
                    } else col.geo(ps, RenderTypes.entityTranslucent(tex), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, usePic, glow, tint, 0));
                    ps.popPose();
                    continue;
                }
                ModelPart part = Cosmetics3D.onBody(slot) ? getParentModel().body : getParentModel().head;
                part.translateAndRotate(ps);
                Cosmetics3D.place(ps, slot, s);
                final float phase = slot.equals("shoulderR") ? 1.7f : 0;
                if (slot.startsWith("shoulder") && c.shoulderMove && c.animate) shoulderMotion(ps, st, s, phase);
                if (!s.imported && pic == null) {
                    col.geo(ps, RenderTypes.entityCutoutNoCull(Cosmetics3D.white()), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, false, light, 0, phase));
                } else if (pic != null) {
                    col.geo(ps, RenderTypes.entityCutoutNoCull(pic), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, true, light));
                } else if (s.imported) {
                    for (int i = 0; i < s.textures.size(); i++) {
                        final int ti = i;
                        col.geo(ps, RenderTypes.entityCutoutNoCull(s.textures.get(i)), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, ti, false, light));
                    }
                } else {
                    col.geo(ps, RenderTypes.entityCutoutNoCull(Cosmetics3D.white()), (pose, vc) -> Cosmetics3D.draw(pose, vc, s, 0, false, light));
                }
                ps.popPose();
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Shoulder buddies are alive: they breathe, sway a little, hop with your steps
     * and floating ones (ghost, drone) hover above the shoulder. The origin is the buddy's feet.
     */
    private static void shoulderMotion(PoseStack ps, AvatarRenderState st, Cosmetics3D.Shape s, float phase) {
        float t = st.ageInTicks / 20f + phase;
        float walk = Math.min(1f, st.walkAnimationSpeed * 1.5f);
        float hop = (float) Math.abs(Math.sin(st.walkAnimationPos * 0.6662f)) * walk * 1.3f;
        float up = s.floaty ? 2.2f + (float) Math.sin(t * 2.2) * 0.8f : hop;
        ps.translate(0, -up / 16f, 0);
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float) Math.sin(t * 0.6) * 8));
        ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) Math.sin(t * 1.1) * 3 + (s.floaty ? (float) Math.sin(t * 1.6) * 6 : 0)));
        float br = 1f + 0.03f * (float) Math.sin(t * 2.6);   // breathing
        ps.scale(1f / (float) Math.sqrt(br), br, 1f / (float) Math.sqrt(br));
    }

    /** Where the cosmetics are drawn to (1.21.9+: submit nodes, older: straight into the buffers). */
    static final class Out {
        final SubmitNodeCollector n;
        Out(SubmitNodeCollector n) { this.n = n; }
        void geo(PoseStack ps, net.minecraft.client.renderer.rendertype.RenderType rt, V.Geo g) {
            //#if MC >= 1.21.9
            n.submitCustomGeometry(ps, rt, g::draw);
            //#else
            //$$ g.draw(ps.last(), n.getBuffer(rt));
            //#endif
        }
        void model(int order, PlayerModel m, AvatarRenderState st, PoseStack ps, net.minecraft.client.renderer.rendertype.RenderType rt, int light, int overlay, int color) {
            //#if MC >= 26.3
            //$$ n.order(order).submitModel(m, st, ps, rt, light, overlay, color, null, 0);
            //#elif MC >= 1.21.9
            n.order(order).submitModel(m, st, ps, rt, light, overlay, color, null, 0, null);
            //#else
            //$$ m.setupAnim(st);
            //$$ m.renderToBuffer(ps, n.getBuffer(rt), light, overlay, color);
            //#endif
        }
    }
}