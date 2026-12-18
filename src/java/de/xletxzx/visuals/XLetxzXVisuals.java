/*
 * XLetxzX Visual´s - All Rights Reserved. Copyright (c) 2026 XLetxzX.
 * YOU MAY NOT COPY, REDISTRIBUTE, RE-UPLOAD, SELL OR GIVE AWAY THIS MOD OR ITS SOURCE CODE,
 * IN WHOLE OR IN PART. See LICENSE.txt.
 */
package de.xletxzx.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Random;

/** XLetxzX Visual´s - entry point. */
public class XLetxzXVisuals implements ClientModInitializer {
    static final long START = System.currentTimeMillis();
    static final String[] KILL_TYPES = {"Lightning", "Totem Burst", "Flames", "Souls", "Hearts", "Fireworks"};
    static volatile double speed;
    static volatile int combo;

    private static boolean prevL, prevR;
    private static double px, pz;
    private static boolean hasPos;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> clicksL = new ArrayDeque<>(), clicksR = new ArrayDeque<>();

    private static boolean fbApplied;
    private static int prevHurt;
    private static LivingEntity lastTarget;
    private static long lastHit;
    private static final Random RNG = new Random();
    private static boolean englishDone;

    /** True while the configured menu key is held. */
    static boolean menuKeyDown(long w) {
        int k = Bridge.menuKey;
        return w != 0 && k > 0 && GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS;
    }

    /** Switches the game language to English (en_us) if it is not already. */
    static void forceEnglish(Minecraft mc) { setLang(mc, "en_us"); }

    /** Switches the game language (e.g. de_de) if it is not already selected. */
    static void setLang(Minecraft mc, String code) {
        try {
            if (code.equals(mc.options.languageCode)) return;
            mc.options.languageCode = code;
            mc.getLanguageManager().setSelected(code);
            mc.options.save();
            mc.reloadResourcePacks();
        } catch (Exception e) {
            System.err.println("[XLetxzX] Could not switch language: " + e);
        }
    }

    @Override
    public void onInitializeClient() {
        Config.get();
        Tweaks.markApplied();
        PackManager.install();
        // the resource pack scan starts once the title screen is there (not while Minecraft is still loading:
        // that made the start slower on PCs with little memory) - see tick()
        DiscordRpc.setEnabled(Config.get().fx.discord);
        Updater.init();   // a downloaded update is installed when the game is closed

        // everything you do in a fight: hitting anything (also crystals), using items (bow, spear, pearl ...),
        // using / placing blocks (crystals, anchors, lava ...)
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) lastFight = System.currentTimeMillis();
            return InteractionResult.PASS;
        });
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClientSide()) lastFight = System.currentTimeMillis();
            return InteractionResult.PASS;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide()) lastFight = System.currentTimeMillis();
            if (world.isClientSide()) try { KillFx.onMaceHit(Minecraft.getInstance(), entity); } catch (Throwable ignored) {}
            if (world.isClientSide() && entity instanceof LivingEntity le) {
                lastTarget = le;
                lastHit = System.currentTimeMillis();
                lastPos = new double[]{le.getX(), le.getY(), le.getZ(), le.getBbHeight()};
                lastHealth = le.getHealth();
                lastName = le.getName().getString();
                lastWasPlayer = le instanceof net.minecraft.world.entity.player.Player;
                combo++;
            }
            return InteractionResult.PASS;
        });

        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            try { if (!overlay) onChat(msg.getString()); } catch (Throwable ignored) {}
        });
        ClientTickEvents.END_CLIENT_TICK.register(XLetxzXVisuals::tick);
        // Cosmetics: 3D hats, wings, shoulder animals ... on your own player
        try { registerCosmeticLayer(); } catch (Throwable t) { System.out.println("[XLetxzX] cosmetics layer not available: " + t); }
        // save everything once more when the game closes, so nothing you changed is lost
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            try { Waypoints.save(); } catch (Throwable ignored) {}
            try { Config.save(); System.out.println("[XLetxzX] settings saved on exit - " + Config.handInfo()); } catch (Throwable ignored) {}        });
        //#if MC >= 26.1
        //$$ net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
        //$$     net.minecraft.resources.Identifier.fromNamespaceAndPath("xletxzx_visuals", "hud"), (g, delta) -> hud(g));
        //#else
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((g, delta) -> hud(g));
        //#endif
        Crosshair.register();
        ItemHighlighter.register();
        DropLock.register();
        InvseeCounter.register();
        ChatMove.register();
        InvIcon.register();
        DisconnectGuard.register();
        SecondChat.register();
        //#if MC >= 26.1
        //$$ net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BEFORE_BLOCK_OUTLINE
        //$$     .register((wctx, st) -> BlockHighlight.render(wctx, st.pos(), st.shape()));
        //$$ net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AFTER_SOLID_FEATURES
        //$$     .register(ctx -> { try { PopChams.render(ctx); } catch (Throwable ignored) {} BlockHighlight.renderEntity(ctx); });
        //#elif MC >= 1.21.11
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BEFORE_BLOCK_OUTLINE
            .register((wctx, st) -> BlockHighlight.render(wctx, st.pos(), st.shape()));
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES
            .register(ctx -> { try { PopChams.render(ctx); } catch (Throwable ignored) {} BlockHighlight.renderEntity(ctx); });
        //#else
        //$$ net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((wctx, hit) -> {
        //$$     Minecraft mc = Minecraft.getInstance();
        //$$     if (!(hit instanceof net.minecraft.world.phys.BlockHitResult bh) || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || mc.level == null) return true;
        //$$     net.minecraft.core.BlockPos pos = bh.getBlockPos();
        //$$     var shape = mc.level.getBlockState(pos).getShape(mc.level, pos,
        //$$         mc.getCameraEntity() == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(mc.getCameraEntity()));
        //$$     return BlockHighlight.render(wctx, pos, shape);
        //$$ });
        //$$ net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES
        //$$     .register(ctx -> { try { PopChams.render(ctx); } catch (Throwable ignored) {} BlockHighlight.renderEntity(ctx); });
        //#endif
    }

    /** Everything the mod draws on the HUD (every frame). */
    private static void hud(net.minecraft.client.gui.GuiGraphics g) {
        try { Zoom.drawOverlay(g); } catch (Throwable ignored) {}
        try { AuctionScreen.hud(g); } catch (Throwable ignored) {}
        Tone.begin(ExtrasPanel.WAYPOINTS);
        try { Waypoints.renderHud(g); } catch (Throwable ignored) {}
        Tone.reset();
        HudRenderer.render(g);
        try { DropLock.hotbar(g); } catch (Throwable ignored) {}
        HudCache.draw(g, XLetxzXVisuals::hudStill);
        Tone.reset();
    }

    /** The parts of the HUD that do not follow the world. */
    private static void hudStill(net.minecraft.client.gui.GuiGraphics g) {
        Tone.reset();
        HudRenderer.renderStill(g);
        Tone.begin(ExtrasPanel.ARMORT);
        try { ArmorWarn.render(g); } catch (Throwable ignored) {}
        Tone.begin(ExtrasPanel.SCHAT);
        try { SecondChat.render(g); } catch (Throwable ignored) {}
        Tone.reset();
    }

    /** Cosmetics: 3D hats, wings, shoulder animals ... drawn on your own player. */
    private static void registerCosmeticLayer() {
        //#if MC >= 26.1
        //$$ net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
        //#elif MC >= 1.21.9
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
        //#else
        //$$ net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
        //$$     if (renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer pr) helper.register(new CosmeticLayer(pr));
        //$$ });
        //#endif
        //#if MC >= 1.21.9
            if (renderer instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> ar) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> p = (net.minecraft.client.renderer.entity.RenderLayerParent) ar;
                helper.register(new CosmeticLayer(p));
            }
        });
        //#endif
    }

    private static void tick(Minecraft mc) {
        HudRenderer.newTick();
        try { Auction.tick(); } catch (Throwable ignored) {}
        try { Giveaway.tick(); } catch (Throwable ignored) {}
        try { ChatGames.tick(); } catch (Throwable ignored) {}
        Tps.tick(mc);
        HitColor.tick(mc);
        Stats.tick(mc);
        try { Scoreboard.tick(mc); } catch (Throwable ignored) {}
        Particles.tick();
        try { ChatHotkeys.tick(mc); } catch (Throwable ignored) {}
        try { Cosmetics.tick(mc); } catch (Throwable ignored) {}
        try { ArmorWarn.tick(mc); } catch (Throwable ignored) {}
        try { Waypoints.tick(mc); } catch (Throwable ignored) {}
        try { AuraTrail.tick(mc); } catch (Throwable ignored) {}
        PostFx.tick(mc);
        Cpvp.tick(mc);
        Glow.tick(mc);
        OnlineCounter.tick(mc);
        XTitleScreen.ensure(mc);
        Updater.tick(mc);
        OnlineCounter.checkUsers(mc);
        KillFx.tick(mc);
        trackPlayers(mc);
        mobDeaths(mc);
        pendingKills(mc);
        PopCounter.tick(mc);
        ShieldSync.rendering = false;   // (safety: never left on outside drawing)
        ShieldSync.tick(mc);
        Config.autosave();
        long w = GLFW.glfwGetCurrentContext();
        if (w == 0) return;
        Config c = Config.get();
        long now = System.currentTimeMillis();
        if (!startDone) { startDone = true; try { Presets.startup(); } catch (Throwable ignored) {} }
        if (!packScanStarted && de.xletxzx.visuals.V.overlay(mc) == null && (de.xletxzx.visuals.V.screen(mc) instanceof TitleScreen || mc.level != null)) {
            packScanStarted = true;
            PacksPanel.rescanPacks();   // find every resource pack - now that Minecraft has finished loading
        }
        if (!c.packMerged && mc.level != null) { c.packMerged = true; Config.save(); Tweaks.rebuild(true); }
        if (c.legacyTweaks && mc.level != null) { c.legacyTweaks = false; if (c.fx != null) { Tweaks.apply(); } Config.save(); }
        // (no automatic FPS boost any more: Minecraft's video settings stay exactly as the player set them)
        if (c.fx.noBob && mc.options.bobView().get()) mc.options.bobView().set(false);
        if (c.fx.noSprintFov && mc.options.fovEffectScale().get() > 0.0) mc.options.fovEffectScale().set(0.0);

        // CPS: every single click is counted the moment it happens (not only 20 times per second)
        hookClicks(mc);
        trimClicks(now);

        // Speed
        if (mc.player != null) {
            double x = mc.player.getX(), z = mc.player.getZ();
            if (hasPos) speed = speed * 0.7 + Math.hypot(x - px, z - pz) * 20.0 * 0.3;
            px = x; pz = z; hasPos = true;
            if (mc.player.hurtTime > 0 && prevHurt == 0) combo = 0;
            // no hit for 3 seconds: the combo starts again
            if (combo > 0 && now - lastHit > 3000) combo = 0;
            prevHurt = mc.player.hurtTime;
        } else {
            hasPos = false;
        }

        // English: only ONCE ever (the very first start) - after that the language stays what you choose
        if (!englishDone && c.fx.forceEnglish && !c.fx.englishSet && de.xletxzx.visuals.V.overlay(mc) == null
                && (de.xletxzx.visuals.V.screen(mc) instanceof TitleScreen || mc.player != null)) {
            englishDone = true;
            c.fx.englishSet = true;
            Config.save();
            forceEnglish(mc);
        }

        zoom(mc, w, c);
        fullbright(mc, c);
        killWatch(mc, c, now);

        // Spotify / lyrics
        Config.Hud lyr = c.hud.get("lyrics");
        boolean lyricsWanted = lyr.on;
        boolean media = c.hud.get("spotify").on || lyricsWanted;
        SpotifyService.setWanted(media);
        Lyrics.tick(lyricsWanted ? SpotifyService.get() : null);
        LyricsOverlay.update(false);
    }

    // ---------------------------------------------------------------- zoom
    private static void zoom(Minecraft mc, long w, Config c) {
        // the key itself is a normal Minecraft key binding (Controls > Key Binds > XLetxzX Visual´s)
        Zoom.tick(mc);
    }

    // ---------------------------------------------------------------- fullbright
    private static void fullbright(Minecraft mc, Config c) {
        if (mc.player == null) { fbApplied = false; return; }
        if (c.fx.fullbright) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
                fbApplied = true;
            }
        } else if (fbApplied) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            fbApplied = false;
        }
    }

    // ---------------------------------------------------------------- kill animation
    // last known spot / health / name of the one you hit (servers often remove a "dead" player instead of letting him die)
    private static double[] lastPos;
    private static float lastHealth = 20;
    private static String lastName = "";
    private static boolean lastWasPlayer;
    private static long lastKillAt;

    private static void killWatch(Minecraft mc, Config c, long now) {
        if (lastTarget == null) return;
        if (now - lastHit > 6000) { lastTarget = null; return; }
        boolean removed = lastTarget.isRemoved() || (mc.level != null && mc.level.getEntity(lastTarget.getId()) != lastTarget);
        if (!removed) {
            lastPos = new double[]{lastTarget.getX(), lastTarget.getY(), lastTarget.getZ(), lastTarget.getBbHeight()};
            lastHealth = lastTarget.getHealth();
            lastName = lastTarget.getName().getString();
            lastWasPlayer = lastTarget instanceof net.minecraft.world.entity.player.Player;
        }
        boolean dead = !removed && (lastTarget.isDeadOrDying() || lastTarget.getHealth() <= 0f);
        // duel servers: the beaten player is taken away right after the last hit, while he was low
        // (a mace or spear hit can kill from full health: right after a hit it counts at any health)
        // (only when he was really low: a player who just pearls away or walks out of sight is not dead -
        //  a real death from full health is seen as "dead" above, Minecraft sends it before removing him)
        boolean vanished = removed && lastHealth <= 6f && now - lastHit < 1500;
        if (dead || vanished) {
            killNow(mc, c);
            lastTarget = null;
        }
    }

    private static double[] lastKillPos;

    private static void killNow(Minecraft mc, Config c) {
        long now = System.currentTimeMillis();
        if (lastPos == null) return;
        // only once per death (two ways can notice the same one), but two deaths at once both play
        if (now - lastKillAt < 1500 && lastKillPos != null
                && Math.abs(lastKillPos[0] - lastPos[0]) + Math.abs(lastKillPos[2] - lastPos[2]) < 3) return;
        lastKillPos = lastPos.clone();
        Config.Kill k = c.kill;
        if (k == null || !k.on || (k.players && !lastWasPlayer)) return;
        lastKillAt = now;
        // checked again a moment later: if a totem was popped there and the player is still alive, it was no death
        PENDING.add(new double[]{lastPos[0], lastPos[1], lastPos[2], lastPos[3], now});
    }

    /** A player near this spot (you too) popped a totem just now and is still alive: that was a pop, no death. */
    private static boolean popAround(Minecraft mc, double[] p) {
        for (net.minecraft.world.entity.player.Player pl : mc.level.players()) {
            if (KillFx.poppedRecently(pl.getId()) && pl.isAlive() && !pl.isDeadOrDying() && pl.getHealth() > 0f
                    && pl.distanceToSqr(p[0], p[1], p[2]) < 10 * 10) return true;
        }
        return false;
    }

    /** A living player stands on this spot (within one block): then nobody died there. */
    private static boolean aliveAt(Minecraft mc, double[] p) {
        for (net.minecraft.world.entity.player.Player pl : mc.level.players()) {
            if (pl.isAlive() && !pl.isDeadOrDying() && pl.getHealth() > 0f && pl.distanceToSqr(p[0], p[1], p[2]) < 1.0) return true;
        }
        return false;
    }

    /** Deaths right where a totem was popped: checked again after a moment. */
    private static final java.util.List<double[]> PENDING = new java.util.ArrayList<>();

    private static void pendingKills(Minecraft mc) {
        if (PENDING.isEmpty()) return;
        if (mc.level == null) { PENDING.clear(); return; }
        long now = System.currentTimeMillis();
        java.util.Iterator<double[]> it = PENDING.iterator();
        while (it.hasNext()) {
            double[] p = it.next();
            if (now - (long) p[4] < 300) continue;   // the totem signal may come a moment after the hit
            boolean pop = KillFx.popNear(p[0], p[1], p[2]) || popAround(mc, p);
            if (pop && now - (long) p[4] < 700) continue;   // after a pop: wait a bit longer, then look who is alive
            it.remove();
            // a totem pop is never a kill: a player (or you) near the spot who popped and is still alive -> no animation
            // (the totem pop sound is played by itself, it is not touched here)
            if (popAround(mc, p)) { System.out.println("[XLetxzX] totem pop - no kill animation"); continue; }
            // last check: somebody is still standing right there, alive -> nobody died here
            if (aliveAt(mc, p)) { System.out.println("[XLetxzX] player still alive there - no kill animation"); continue; }
            System.out.println("[XLetxzX] kill detected - playing " + KillFx.ANIMS[Math.max(0, Math.min(KillFx.ANIMS.length - 1, Config.get().kill.anim))]);
            KillFx.playAt(mc, p[0], p[1], p[2], p[3]);
        }
    }

    /** Kill messages in the chat ("XLetxzX hat Void_Fighter besiegt", "... was slain by ...") count as a kill too. */
    private static final String[] KILL_WORDS = {"besiegt", "getötet", "getoetet", "killed", "slain", "eliminated", "defeated",
        "was shot", "died", "won the duel", "gewonnen", "gestorben"};

    /** Players near you: name -> {x, y, z, height, time seen}. Kept a few seconds after they disappear. */
    private static final java.util.Map<String, double[]> NEAR = new java.util.HashMap<>();

    /** Last time you did something in a fight (hit, used an item, used / placed a block). */
    private static long lastFight;
    private static double[] myPos;
    private static Object myLevel;
    private static long ignoreUntil;
    private static boolean wasDying;
    /** Players near you: entity id -> {x, y, z, height, last time hurt, health, distance to you} */
    private static final java.util.Map<Integer, double[]> WATCH = new java.util.HashMap<>();

    /** Every tick: remember where the players around you are (for kills by spear, mace, bow ... and chat kill messages). */
    private static void trackPlayers(Minecraft mc) {
        if (mc.level == null || mc.player == null) { NEAR.clear(); WATCH.clear(); return; }
        long now = System.currentTimeMillis();
        // when YOU die, respawn or get teleported (new duel, lobby ...) everybody "vanishes" - that is no kill
        double[] me = {mc.player.getX(), mc.player.getY(), mc.player.getZ()};
        boolean meDying = mc.player.isDeadOrDying() || mc.player.getHealth() <= 0f;
        Config.Kill kc = Config.get().kill;
        boolean any = kc != null && kc.anyDeath;
        // "Any death": your own death counts too
        if (any && meDying && !wasDying) {
            lastPos = new double[]{me[0], me[1], me[2], mc.player.getBbHeight()};
            lastWasPlayer = true;
            killNow(mc, Config.get());
        }
        wasDying = meDying;
        // a real teleport (duel end, lobby ...) - not an ender pearl or a wind charge jump
        boolean jumped = myPos != null && Math.abs(me[0] - myPos[0]) + Math.abs(me[1] - myPos[1]) + Math.abs(me[2] - myPos[2]) > 80;
        // duel servers: the loser is removed and YOU are teleported away in the same moment - the one who was
        // hurt and low just before still counts as a death (only the lowest one, and not when you died yourself)
        if (jumped && !meDying && now >= ignoreUntil) {
            double[] best = null;
            for (double[] w : WATCH.values()) {
                if (now - (long) w[4] < 1500 && w[5] <= 6f && w[6] < 48 && (best == null || w[5] < best[5])) best = w;
            }
            if (best != null) {
                lastPos = new double[]{best[0], best[1], best[2], best[3]};
                lastWasPlayer = true;
                killNow(mc, Config.get());
            }
        }
        if (jumped) ignoreUntil = now + 2500;
        if (meDying || mc.level != myLevel) ignoreUntil = now + 2500;
        myPos = me;
        myLevel = mc.level;
        if (now < ignoreUntil) { WATCH.clear(); }
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (net.minecraft.world.entity.player.Player p : mc.level.players()) {
            if (p == mc.player || p.distanceToSqr(mc.player) > 64 * 64) continue;
            NEAR.put(p.getGameProfile().name().toLowerCase(java.util.Locale.ROOT), new double[]{p.getX(), p.getY(), p.getZ(), p.getBbHeight(), now});
            seen.add(p.getId());
            double[] w = WATCH.get(p.getId());
            double hurtAt = w == null ? 0 : w[4];
            if (p.hurtTime > 0 || (w != null && p.getHealth() < w[5])) hurtAt = now;
            double dist = Math.sqrt(p.distanceToSqr(mc.player));
            boolean dead = p.isDeadOrDying() || p.getHealth() <= 0f;
            if (dead && w != null && w[5] > 0) { maybeFightKill(mc, w, now, p.getName().getString()); WATCH.remove(p.getId()); continue; }
            WATCH.put(p.getId(), new double[]{p.getX(), p.getY(), p.getZ(), p.getBbHeight(), hurtAt, p.getHealth(), dist});
        }
        // players that are gone this tick: on many servers that is how a killed player disappears
        java.util.Iterator<java.util.Map.Entry<Integer, double[]>> it = WATCH.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<Integer, double[]> e = it.next();
            if (seen.contains(e.getKey())) continue;
            maybeFightKill(mc, e.getValue(), now, null);
            it.remove();
        }
        NEAR.values().removeIf(v -> now - v[4] > 8000);
    }

    /** "Any death" with "Only players" off: mobs that die near you get the effect too (once, when they start dying). */
    private static void mobDeaths(Minecraft mc) {
        Config.Kill k = Config.get().kill;
        if (k == null || !k.on || !k.anyDeath || k.players || mc.level == null || mc.player == null) return;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || le instanceof net.minecraft.world.entity.player.Player) continue;
            if (le.deathTime != 1 || le.distanceToSqr(mc.player) > 32 * 32) continue;
            lastPos = new double[]{le.getX(), le.getY(), le.getZ(), le.getBbHeight()};
            lastWasPlayer = false;
            killNow(mc, Config.get());
        }
    }

    /** A player near you died or vanished right after taking damage while you were fighting: your kill. */
    private static void maybeFightKill(Minecraft mc, double[] w, long now, String name) {
        Config.Kill k = Config.get().kill;
        boolean any = k != null && k.anyDeath;
        boolean dead = name != null;   // really died in front of you
        // "Any death": every real death counts; a player who vanishes counts when he was hurt in the last
        // 3 seconds (or was low) - vanishing at full health without a hit is somebody leaving, not dying
        // a player who only disappears (pearl, out of sight, vanish, leaving) is NOT dead - only when he was
        // really low and hit just before (duel servers that take the loser away at once)
        boolean hurtJustNow = now - (long) w[4] < 1500;
        boolean youFought = any || now - lastFight < 3000;   // "Any death": who killed does not matter
        boolean close = w[6] < (any ? 64 : 24);
        boolean low = w[5] <= 6f;
        boolean ok = dead || (hurtJustNow && low);
        if (ok && youFought && close) {
            lastPos = new double[]{w[0], w[1], w[2], w[3]};
            lastWasPlayer = true;
            killNow(mc, Config.get());
        }
    }

    static void onChat(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String t = text.toLowerCase(java.util.Locale.ROOT);
        // "XY popped a totem by ...", "XY hat ein Totem verbraucht": a totem pop is never a kill
        if (t.contains("totem") || t.contains(" pop") || t.contains("popped")) return;
        String me = mc.player.getName().getString().toLowerCase(java.util.Locale.ROOT);
        // "Any death": every death message about a player near you (not normal chat lines)
        Config.Kill kk = Config.get().kill;
        boolean chatLine = t.contains("»") || t.startsWith("<") || t.matches("^[^ ]{3,16}: .*");
        if (kk != null && kk.anyDeath && !chatLine) {
            // only real death messages: a kill word must be in it ("by" / "von" alone is in many normal messages)
            boolean deathMsg = false;
            for (String w : KILL_WORDS) if (t.contains(w) && !w.equals("gewonnen") && !w.equals("won the duel")) { deathMsg = true; break; }
            if (deathMsg) {
                int cut = t.indexOf(" by ");
                if (cut < 0) cut = t.indexOf(" von ");
                String victim = cut > 0 ? t.substring(0, cut) : t;
                // you are the one who died ("XLetxzX was slain by ...")
                if (me.length() >= 3 && victim.contains(me) && cut > 0) {
                    lastPos = new double[]{mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getBbHeight()};
                    lastWasPlayer = true;
                    killNow(mc, Config.get());
                    return;
                }
                for (java.util.Map.Entry<String, double[]> e : NEAR.entrySet()) {
                    if (e.getKey().length() < 3 || e.getKey().equals(me) || !victim.contains(e.getKey())) continue;
                    double[] v = e.getValue();
                    lastPos = new double[]{v[0], v[1], v[2], v[3]};
                    lastWasPlayer = true;
                    killNow(mc, Config.get());
                    return;
                }
            }
        }
        // Minecraft death messages: "<victim> was blown up by <killer>", "<victim> was slain by <killer>",
        // German "<victim> wurde von <killer> ..." - any death "by YOU" is your kill (crystals, anchors, spear, mace, bow ...)
        int by = Math.max(t.indexOf(" by " + me), t.indexOf(" von " + me));
        // a Minecraft death message always says "was ..." / "wurde ..." ("Kit by XLetxzX" is none)
        if (by > 0 && !chatLine && (t.contains(" was ") || t.contains(" wurde ") || t.contains(" got "))) {
            String before = t.substring(0, by);
            for (java.util.Map.Entry<String, double[]> e : NEAR.entrySet()) {
                if (e.getKey().length() < 3 || !before.contains(e.getKey())) continue;
                double[] v = e.getValue();
                lastPos = new double[]{v[0], v[1], v[2], v[3]};
                lastWasPlayer = true;
                killNow(mc, Config.get());
                lastTarget = null;
                return;
            }
            // the victim is not known (too far away): play it where you hit last, if that was just now
            if (lastPos != null && System.currentTimeMillis() - lastHit < 8000) { lastWasPlayer = true; killNow(mc, Config.get()); lastTarget = null; }
            return;
        }
        boolean killWord = false;
        for (String w : KILL_WORDS) if (t.contains(w)) { killWord = true; break; }
        if (!killWord || chatLine) return;
        // the one you hit last
        if (lastName != null && !lastName.isEmpty() && System.currentTimeMillis() - lastHit < 8000
                && t.contains(lastName.toLowerCase(java.util.Locale.ROOT))) {
            killNow(mc, Config.get());
            lastTarget = null;
            return;
        }
        // "XLetxzX hat Void_Fighter besiegt": your name + a player who was near you
        if (!t.contains(mc.player.getName().getString().toLowerCase(java.util.Locale.ROOT))) return;
        for (java.util.Map.Entry<String, double[]> e : NEAR.entrySet()) {
            if (e.getKey().length() < 3 || !t.contains(e.getKey())) continue;
            double[] v = e.getValue();
            lastPos = new double[]{v[0], v[1], v[2], v[3]};
            lastWasPlayer = true;
            killNow(mc, Config.get());
            lastTarget = null;
            return;
        }
    }

    /** Plays the selected kill effect at an entity (also used for the menu preview). */
    static void playKill(Minecraft mc, Entity e, int type, boolean sound) {
        if (mc.level == null) return;
        double x = e.getX(), y = e.getY() + e.getBbHeight() / 2.0, z = e.getZ();
        int n = 28;
        for (int i = 0; i < n; i++) {
            double dx = (RNG.nextDouble() - 0.5) * 0.5, dy = RNG.nextDouble() * 0.45, dz = (RNG.nextDouble() - 0.5) * 0.5;
            double ox = (RNG.nextDouble() - 0.5) * 0.8, oy = (RNG.nextDouble() - 0.5) * e.getBbHeight(), oz = (RNG.nextDouble() - 0.5) * 0.8;
            switch (type) {
                case 1: mc.level.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x + ox, y + oy, z + oz, dx, dy + 0.2, dz); break;
                case 2: mc.level.addParticle(ParticleTypes.FLAME, x + ox, y + oy, z + oz, dx * 0.4, dy * 0.6, dz * 0.4); break;
                case 3: mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + ox, y + oy, z + oz, dx * 0.2, dy + 0.1, dz * 0.2); break;
                case 4: mc.level.addParticle(ParticleTypes.HEART, x + ox, y + oy + 0.3, z + oz, 0, 0.05, 0); break;
                case 5: mc.level.addParticle(ParticleTypes.FIREWORK, x + ox, y + oy, z + oz, dx, dy, dz); break;
                default: mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, x + ox, y + oy, z + oz, dx * 2, dy * 2, dz * 2); break;
            }
        }
        if (sound) {
            if (type == 0 || type == 2) mc.level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.6f, 1.2f, false);
            else if (type == 1) mc.level.playLocalSound(x, y, z, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6f, 1.0f, false);
            else mc.level.playLocalSound(x, y, z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.0f, false);
        }
    }

    // ---------------------------------------------------------------- performance
    private static boolean autoDone;

    private static boolean startDone, packScanStarted;

    /**
     * Settings > Performance: 1 = Low (weak PCs, most FPS), 2 = Middle, 3 = Hard (strong PCs, best look). Sets Minecraft's
     * video settings and the engine boost both ways, so a higher level brings everything back. Render and simulation
     * distance only change when "Keep my render and simulation distance" is off; the Extras stay as they are.
     */
    static void applyLevel(Minecraft mc, int lv) {
        Config.Perf p = Config.get().perf;
        boolean low = lv == 1, hard = lv == 3;
        p.level = lv;
        p.renderDistance = low ? 6 : hard ? 16 : 10;
        p.simDistance = low ? 5 : hard ? 10 : 7;
        p.vsyncOff = true; p.unlimitedFps = true;
        p.shadowsOff = !hard; p.particlesMin = low; p.cloudsOff = low; p.aoOff = low;
        p.fastLeaves = !hard; p.noImprovedTrans = true; p.noFade = !hard; p.noMenuBlur = low;
        p.biomeBlend = low ? 0 : hard ? 3 : 1;
        p.mipmap = low ? 0 : hard ? 4 : 2;
        p.weather = low ? 3 : hard ? 10 : 5;
        p.entityDistance = low ? 75 : 100;
        // inside the game engine: far, small things are not made or drawn (players themselves are always drawn)
        p.bgFps = true; p.bgFpsLimit = low ? 15 : 30;
        p.particleCap = true; p.particleMax = low ? 500 : hard ? 6000 : 2000;
        p.particleCull = !hard; p.particleDist = low ? 20 : 40;
        p.beCull = !hard; p.beDist = low ? 24 : 48;
        p.layerLod = !hard; p.layerDist = low ? 24 : 48;
        p.itemCull = !hard; p.itemDist = low ? 16 : 32;
        p.noAnim = low; p.cullEntities = false;
        p.hudRate = low ? 20 : hard ? 60 : 30;
        Config.save();
        // what the boost only switches off has to come back on the higher levels
        var o = mc.options;
        o.particles().set(low ? net.minecraft.server.level.ParticleStatus.MINIMAL : hard ? net.minecraft.server.level.ParticleStatus.ALL : net.minecraft.server.level.ParticleStatus.DECREASED);
        o.cloudStatus().set(low ? net.minecraft.client.CloudStatus.OFF : hard ? net.minecraft.client.CloudStatus.FANCY : net.minecraft.client.CloudStatus.FAST);
        o.ambientOcclusion().set(!low);
        //#if MC >= 1.21.11
        o.cutoutLeaves().set(hard);
        if (hard) o.chunkSectionFadeInTime().set(0.75);
        //#endif
        applyFpsBoost(mc);
        if (mc.level != null) V.reloadChunks(mc);
    }
    static void applyFpsBoost(Minecraft mc) {
        Config.Perf p = Config.get().perf;
        if (p.particlesMin) mc.options.particles().set(net.minecraft.server.level.ParticleStatus.MINIMAL);
        if (p.cloudsOff) mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        if (p.aoOff) mc.options.ambientOcclusion().set(false);
        //#if MC >= 1.21.11
        if (p.fastLeaves) mc.options.cutoutLeaves().set(false);
        if (p.noImprovedTrans) mc.options.improvedTransparency().set(false);
        if (p.noFade) mc.options.chunkSectionFadeInTime().set(0.0);
        //#endif
        if (p.noMenuBlur) mc.options.menuBackgroundBlurriness().set(0);
        mc.options.mipmapLevels().set(p.mipmap);
        //#if MC >= 1.21.11
        mc.options.weatherRadius().set(p.weather);
        //#endif
        if (!p.keepDistances) {
            mc.options.renderDistance().set(p.renderDistance);
            mc.options.simulationDistance().set(p.simDistance);
        }
        if (p.vsyncOff) mc.options.enableVsync().set(false);
        if (p.unlimitedFps) mc.options.framerateLimit().set(260);
        mc.options.entityShadows().set(!p.shadowsOff);
        mc.options.biomeBlendRadius().set(p.biomeBlend);
        mc.options.entityDistanceScaling().set(p.entityDistance / 100.0);
        mc.options.save();
    }

    // ---------------------------------------------------------------- CPS
    /** One press of the left / right mouse button (26.3: called by MouseClickMixin). */
    public static void clicked(boolean left) {
        long t = System.currentTimeMillis();
        clicks.addLast(t);
        if (left) clicksL.addLast(t); else clicksR.addLast(t);
    }

    //#if MC < 26.3
    private static long hookedWindow;
    private static org.lwjgl.glfw.GLFWMouseButtonCallbackI prevMouse;
    //#endif

    /**
     * Puts a small listener in front of Minecraft's own mouse button handler: each press is counted right
     * away, then Minecraft gets the click exactly as before. Fast clicking (jitter / butterfly) is counted fully.
     */
    private static void hookClicks(Minecraft mc) {
        //#if MC < 26.3
        long win = de.xletxzx.visuals.V.window(mc);
        if (win == 0 || win == hookedWindow) return;
        hookedWindow = win;
        org.lwjgl.glfw.GLFWMouseButtonCallback old = GLFW.glfwSetMouseButtonCallback(win, null);
        prevMouse = old;
        GLFW.glfwSetMouseButtonCallback(win, (window, button, action, mods) -> {
            if (action == GLFW.GLFW_PRESS && (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)) clicked(button == GLFW.GLFW_MOUSE_BUTTON_LEFT);
            if (prevMouse != null) prevMouse.invoke(window, button, action, mods);
        });
        //#endif
    }

    private static void trimClicks(long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        while (!clicksL.isEmpty() && now - clicksL.peekFirst() > 1000) clicksL.pollFirst();
        while (!clicksR.isEmpty() && now - clicksR.peekFirst() > 1000) clicksR.pollFirst();
    }

    static int cps() { trimClicks(System.currentTimeMillis()); return clicks.size(); }
    static int cpsL() { trimClicks(System.currentTimeMillis()); return clicksL.size(); }
    static int cpsR() { trimClicks(System.currentTimeMillis()); return clicksR.size(); }

    static int ping() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getConnection() == null || mc.player == null) return 0;
            net.minecraft.client.multiplayer.PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return pi == null ? 0 : pi.getLatency();
        } catch (Exception e) { return 0; }
    }
}
