package com.taczvr.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.taczvr.TaczVRConfig;
import com.taczvr.network.MagazineStatePacket;
import com.taczvr.network.Net;
import com.taczvr.network.VrMagazinePacket;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.GunModelConstant;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3f;
import com.taczvr.vr.VrHand;
import com.taczvr.vr.VrPart;
import com.taczvr.vr.VrPose;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manual magazine changes for the local player: A drops the magazine, the off-hand takes a new one from the belt
 * and pushes it into the magazine well, then racks the charging handle if the chamber is empty.
 */
public final class MagazineHandler {
    private static final double INSERT_REACH = 0.07;
    private static final double ROUNDS_REACH = 0.09;
    private static final long DROP_MILLIS = 1500;
    // magazines that rock in: how far (degrees) the bottom has to be tilted forward to hook in, and how far it's rocked
    private static final float HOOK_TILT = 15.0F;
    private static final float HOOK_TILT_MAX = 110.0F;
    private static final float ROCK = 15.0F;
    // ticks a magazine held straight has to touch the well before the hint shows
    private static final int HINT_TICKS = 8;

    private enum Rock { NONE, IN, OUT }
    private static final String[] CHARGING_HANDLE_BONES = {"charging_handle", "bolt_handle", "slide", "bolt"};

    private static boolean magazineOut = false;
    private static boolean holdingMagazine = false;
    private static boolean needsRack = false;
    // loose rounds in the off-hand, and whether the hand has left the gun since the last handful went in
    private static boolean holdingRounds = false;
    private static boolean roundsTouching = false;
    public static int roundsLoaded = 0;
    // an AK magazine hooked in the gun, and the tilt its rocking is measured from
    private static Rock rock = Rock.NONE;
    private static float rockFrom = 0.0F;
    private static int straightTicks = 0;
    @Nullable
    private static String trackedGun = null;
    // what other players were last told, see syncState
    private static boolean sentOut = false;
    private static boolean sentHolding = false;
    private static final List<DroppedMagazine> DROPPED = new ArrayList<>();

    private record DroppedMagazine(Vec3 start, Quaternionf rotation, float scale, long time) {
    }

    private MagazineHandler() {
    }

    /**
     * True if the gun is reloaded by hand: manual mode is on and the gun has a detachable magazine.
     */
    public static boolean appliesTo(ItemStack gun) {
        return TaczVRConfig.CLIENT.manualMagazine.get() && VrMagazinePacket.magazineGunData(gun) != null && hasMagazine(gun)
                && serverHasMod();
    }

    /**
     * Whether the gun's model has a magazine to change. TACZ calls every gun's feed a magazine; revolvers have no such
     * part, and guns loaded round by round (tube shotguns, bolt actions) play a looping reload animation.
     */
    static boolean hasMagazine(ItemStack gun) {
        GunDisplayInstance display = TimelessAPI.getGunDisplay(gun).orElse(null);
        if (display == null || display.getGunModel() == null || magazinePart(display.getGunModel()) == null) {
            return false;
        }
        var stateMachine = display.getAnimationStateMachine();
        return stateMachine == null || stateMachine.getAnimationController() == null
                || !stateMachine.getAnimationController().containPrototype("reload_loop");
    }

    /**
     * No round left, neither in the magazine nor in the chamber.
     */
    static boolean isEmpty(ItemStack gun) {
        return gun.getItem() instanceof AbstractGunItem g && g.getCurrentAmmoCount(gun) <= 0 && !g.hasBulletInBarrel(gun);
    }

    static boolean hasAmmo(LocalPlayer player, ItemStack gun) {
        return player.isCreative() || gun.getItem() instanceof AbstractGunItem gunItem && gunItem.canReload(player, gun);
    }

    private static boolean isFull(ItemStack gun, GunData data) {
        return !(gun.getItem() instanceof AbstractGunItem g)
                || g.getCurrentAmmoCount(gun) >= com.tacz.guns.util.AttachmentDataUtils.getAmmoCountWithAttachment(gun, data);
    }

    /**
     * True if the empty off-hand can take a magazine for this gun from the pocket, even before the old one is out.
     */
    public static boolean canGrabMagazine(LocalPlayer player, ItemStack gun) {
        GunData data = VrMagazinePacket.magazineGunData(gun);
        return data != null && appliesTo(gun) && (magazineOut || !isFull(gun, data)) && player.getOffhandItem().isEmpty()
                && hasAmmo(player, gun);
    }

    /**
     * True if the empty off-hand can take loose rounds for this gun from the pocket.
     */
    public static boolean canGrabRounds(LocalPlayer player, ItemStack gun) {
        return takesRounds(gun) && player.getOffhandItem().isEmpty() && hasAmmo(player, gun);
    }

    public static boolean isMagazineOut() {
        return magazineOut;
    }

    public static boolean isHoldingMagazine() {
        return holdingMagazine;
    }

    public static boolean needsRack() {
        return needsRack;
    }

    public static boolean isHoldingRounds() {
        return holdingRounds;
    }

    /**
     * True if this gun's magazine rocks in and out like an AK's, going by the words in the config.
     */
    public static boolean tilts(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        return iGun != null && tilts(iGun.getGunId(gun).getPath(), TaczVRConfig.CLIENT.tiltMagazines.get());
    }

    static boolean tilts(String gunId, List<? extends String> words) {
        String[] parts = gunId.split("_");
        for (String word : words) {
            String w = word.trim();
            if (w.isEmpty()) {
                continue;
            }
            if (w.equals(gunId)) {
                return true;
            }
            for (String part : parts) {
                // the word, then a model number and a letter or two: ak, ak47, ak74m, aks74u
                if (part.startsWith(w) && part.substring(w.length()).matches("[0-9]*[a-z]{0,2}")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * True while the off-hand rocks a magazine in or out of the gun.
     */
    public static boolean isRocking() {
        return rock != Rock.NONE;
    }

    /**
     * How far (degrees) the bottom of a magazine in the off-hand is tilted towards the muzzle.
     */
    private static float tilt(GunPoseSolver.Pose pose, VrPart off) {
        Vector3f down = new Quaternionf(off.getRotation()).transform(new Vector3f(0.0F, -1.0F, 0.0F));
        new Quaternionf(pose.rotation).conjugate().transform(down);
        return (float) Math.toDegrees(Math.atan2(-down.z, -down.y));
    }

    /**
     * The off-hand gripped an AK's magazine: it comes out once it's rocked forward.
     */
    public static boolean startRockingOut() {
        GunPoseSolver.Pose pose = VrGunController.lastPose();
        VrPose vrPose = VrGunController.lastVrPose();
        VrPart off = vrPose == null ? null : vrPose.getOffHand();
        if (pose == null || off == null) {
            return false;
        }
        rock = Rock.OUT;
        rockFrom = tilt(pose, off);
        return true;
    }

    public static void stopRocking() {
        rock = Rock.NONE;
    }

    private static void tickRockingOut(LocalPlayer player, VrPart off, GunPoseSolver.Pose pose) {
        Vec3 hand = off.getPos();
        if (pose.magazine == null || pose.magazine.distance(hand.x, hand.y, hand.z) > 0.2 * pose.scale / 0.3) {
            // the hand slipped off, it stays in
            rock = Rock.NONE;
            return;
        }
        float tilt = tilt(pose, off);
        rockFrom = Math.min(rockFrom, tilt);
        if (tilt - rockFrom >= ROCK) {
            eject(player, pose);
        }
    }

    /**
     * An AK's magazine at the well: hooks in while tilted forward, seated once it's rocked back.
     *
     * @return true once it's seated
     */
    private static boolean rockIn(LocalPlayer player, VrPart off, GunPoseSolver.Pose pose, double distance, double reach) {
        float tilt = tilt(pose, off);
        if (rock != Rock.IN) {
            if (distance >= reach) {
                straightTicks = 0;
            } else if (tilt >= HOOK_TILT && tilt <= HOOK_TILT_MAX) {
                rock = Rock.IN;
                rockFrom = tilt;
                straightTicks = 0;
                player.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.5F, 1.9F);
                if (TaczVRConfig.CLIENT.haptics.get()) {
                    VrClient.haptic(VrHand.OFF_HAND, 0.03F, 0.5F);
                }
            } else if (++straightTicks == HINT_TICKS) {
                player.displayClientMessage(Component.translatable("taczvr.magazine.tilt"), true);
            }
            return false;
        }
        if (distance > reach * 2.5) {
            // pulled away again
            rock = Rock.NONE;
            return false;
        }
        rockFrom = Math.max(rockFrom, tilt);
        if (rockFrom - tilt < ROCK) {
            return false;
        }
        rock = Rock.NONE;
        return true;
    }

    /**
     * True if the gun takes loose rounds by hand right now: the option is on, it has no magazine that's changed by hand,
     * holds its own ammo and isn't full.
     */
    public static boolean takesRounds(ItemStack gun) {
        GunData data = VrMagazinePacket.roundsGunData(gun);
        return TaczVRConfig.CLIENT.handRounds.get() && data != null && serverHasMod() && !magazineOut && !appliesTo(gun)
                && !isFull(gun, data);
    }

    public static void grabRounds(LocalPlayer player) {
        holdingRounds = true;
        roundsTouching = false;
        player.playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.5F, 1.6F);
    }

    public static void letGoRounds() {
        holdingRounds = false;
    }

    /**
     * Where loose rounds go in: the magazine if the model has one, otherwise the top of the receiver.
     */
    public static Vector3d loadingPoint(GunPoseSolver.Pose pose) {
        return pose.magazine != null ? pose.magazine : chargingHandle(pose);
    }

    private static void tickRounds(LocalPlayer player, ItemStack gun, VrPose vrPose, GunPoseSolver.Pose pose) {
        VrPart off = vrPose.getOffHand();
        if (off == null) {
            return;
        }
        Vec3 hand = off.getPos();
        double distance = loadingPoint(pose).distance(hand.x, hand.y, hand.z);
        double reach = ROUNDS_REACH * pose.scale / 0.3;
        if (distance > reach * 1.6) {
            roundsTouching = false;
        } else if (distance < reach && !roundsTouching) {
            roundsTouching = true;
            if (!takesRounds(gun)) {
                // full: the rounds go back to the pouch, a faint buzz says so
                holdingRounds = false;
                if (TaczVRConfig.CLIENT.haptics.get()) {
                    VrClient.haptic(VrHand.OFF_HAND, 0.02F, 0.4F);
                }
                return;
            }
            Net.CHANNEL.sendToServer(new VrMagazinePacket(VrMagazinePacket.Action.ROUNDS));
            roundsLoaded++;
            GunData data = VrMagazinePacket.roundsGunData(gun);
            needsRack = data != null && data.getBolt() == Bolt.CLOSED_BOLT && gun.getItem() instanceof AbstractGunItem g
                    && !g.hasBulletInBarrel(gun);
            player.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.6F, 1.9F);
            if (TaczVRConfig.CLIENT.haptics.get()) {
                VrClient.haptic(VrHand.OFF_HAND, 0.04F, 0.8F);
                VrClient.haptic(VrHand.MAIN_HAND, 0.03F, 0.4F);
            }
        }
    }

    /**
     * TACZ's own reload (A button) puts a full magazine in, whatever state the manual reload was in.
     */
    static void cancelManualReload() {
        rock = Rock.NONE;
        magazineOut = false;
        holdingMagazine = false;
        needsRack = false;
    }

    static void reset() {
        rock = Rock.NONE;
        holdingRounds = false;
        magazineOut = false;
        holdingMagazine = false;
        needsRack = false;
        trackedGun = null;
        syncState();
    }

    /**
     * Lets the players around see the magazine come out and the new one in your hand. Sent only on changes.
     */
    static void syncState() {
        if (magazineOut == sentOut && holdingMagazine == sentHolding || !serverHasMod()) {
            return;
        }
        sentOut = magazineOut;
        sentHolding = holdingMagazine;
        Net.CHANNEL.sendToServer(new MagazineStatePacket(magazineOut, holdingMagazine));
    }

    static void forgetSentState() {
        sentOut = false;
        sentHolding = false;
    }

    /**
     * Keeps the state tied to one gun (hotbar slot + gun type, the ammo count keeps changing the item's tags);
     * switching weapons puts the magazine back, like TACZ would.
     */
    static void track(LocalPlayer player, ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        String key = player.getInventory().selected + ":" + (iGun == null ? "" : iGun.getGunId(gun));
        if (!key.equals(trackedGun)) {
            rock = Rock.NONE;
            holdingRounds = false;
            magazineOut = false;
            holdingMagazine = false;
            needsRack = false;
        }
        trackedGun = key;
    }

    /**
     * The off-hand pulled the magazine out of the gun: it drops, the rounds left in it go back to the inventory.
     */
    public static void eject(LocalPlayer player, @Nullable GunPoseSolver.Pose pose) {
        rock = Rock.NONE;
        if (magazineOut) {
            return;
        }
        Net.CHANNEL.sendToServer(new VrMagazinePacket(VrMagazinePacket.Action.EJECT));
        magazineOut = true;
        holdingMagazine = false;
        needsRack = false;
        player.playSound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.5F, 1.8F);
        if (pose != null) {
            Vector3d mag = GunPoseSolver.boneWorld(pose, GunModelConstant.MAG_NORMAL_NODE);
            if (mag != null) {
                DROPPED.add(new DroppedMagazine(new Vec3(mag.x, mag.y, mag.z), new Quaternionf(pose.rotation),
                        pose.scale, System.currentTimeMillis()));
            }
        }
        if (TaczVRConfig.CLIENT.haptics.get()) {
            VrClient.haptic(VrHand.MAIN_HAND, 0.05F, 0.5F);
        }
    }

    /**
     * True if this gun is only reloaded by hand right now, so the reload button must not do it. A gun in each hand leaves
     * no hand free for that.
     */
    public static boolean byHandOnly(LocalPlayer player, ItemStack gun) {
        return TaczVRConfig.CLIENT.manualMagazine.get() && IGun.getIGunOrNull(player.getOffhandItem()) == null
                && (appliesTo(gun) || TaczVRConfig.CLIENT.handRounds.get() && serverHasMod() && VrMagazinePacket.roundsGunData(gun) != null);
    }

    /**
     * The magazine release (the reload button): the magazine drops out. A new one already in the other hand stays there.
     */
    static void release(LocalPlayer player, ItemStack gun, @Nullable GunPoseSolver.Pose pose) {
        if (magazineOut || !appliesTo(gun)) {
            return;
        }
        boolean holding = holdingMagazine;
        eject(player, pose);
        holdingMagazine = holding;
    }

    /**
     * Off-hand grabbed a magazine from the belt.
     */
    public static void grab(LocalPlayer player) {
        holdingMagazine = true;
        player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.6F, 1.2F);
    }

    public static void letGo() {
        rock = Rock.NONE;
        holdingMagazine = false;
    }

    /**
     * Pushes the held magazine in once it reaches the magazine well.
     */
    static void tick(LocalPlayer player, ItemStack gun, VrPose vrPose, GunPoseSolver.Pose pose) {
        track(player, gun);
        if (holdingRounds) {
            tickRounds(player, gun, vrPose, pose);
        }
        VrPart off = vrPose.getOffHand();
        if (rock == Rock.OUT && off != null) {
            tickRockingOut(player, off, pose);
        }
        if (!holdingMagazine) {
            return;
        }
        Vector3d well = GunPoseSolver.boneWorld(pose, GunModelConstant.MAG_NORMAL_NODE);
        if (off == null || well == null) {
            return;
        }
        Vec3 hand = off.getPos();
        double distance = well.distance(hand.x, hand.y, hand.z);
        double reach = INSERT_REACH * pose.scale / 0.3;
        if (!magazineOut) {
            // the old one has to come out first
            straightTicks = distance < reach ? straightTicks + 1 : 0;
            if (straightTicks == HINT_TICKS) {
                player.displayClientMessage(Component.translatable("taczvr.magazine.old"), true);
            }
            return;
        }
        if (tilts(gun) ? rockIn(player, off, pose, distance, reach) : distance < reach) {
            Net.CHANNEL.sendToServer(new VrMagazinePacket(VrMagazinePacket.Action.INSERT));
            magazineOut = false;
            holdingMagazine = false;
            GunData data = VrMagazinePacket.magazineGunData(gun);
            needsRack = data != null && data.getBolt() == Bolt.CLOSED_BOLT && gun.getItem() instanceof AbstractGunItem g
                    && !g.hasBulletInBarrel(gun);
            player.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 1.3F);
            if (TaczVRConfig.CLIENT.haptics.get()) {
                VrClient.haptic(VrHand.OFF_HAND, 0.06F, 0.8F);
                VrClient.haptic(VrHand.MAIN_HAND, 0.04F, 0.5F);
            }
        }
    }

    /**
     * Charging handle / slide was pulled back and let go.
     */
    public static void rack(LocalPlayer player) {
        Net.CHANNEL.sendToServer(new VrMagazinePacket(VrMagazinePacket.Action.CHAMBER));
        needsRack = false;
        player.playSound(SoundEvents.CROSSBOW_LOADING_END.value(), 0.7F, 1.6F);
        if (TaczVRConfig.CLIENT.haptics.get()) {
            VrClient.haptic(VrHand.OFF_HAND, 0.05F, 1.0F);
            VrClient.haptic(VrHand.MAIN_HAND, 0.05F, 0.7F);
        }
    }

    /**
     * Where the off-hand grabs the charging handle or slide.
     */
    public static Vector3d chargingHandle(GunPoseSolver.Pose pose) {
        for (String bone : CHARGING_HANDLE_BONES) {
            Vector3d at = GunPoseSolver.boneWorld(pose, bone);
            if (at != null && at.distance(pose.grip) < 0.4 * pose.scale / 0.3 && GunPoseSolver.isOnGun(pose, at, 0.1)) {
                return at;
            }
        }
        // top of the receiver just above the grip
        return pose.toWorld(new Vector3f(0.0F, 0.2F, -0.05F).add(gripLocal(pose)));
    }

    private static Vector3f gripLocal(GunPoseSolver.Pose pose) {
        Vector3f toGrip = new Vector3f((float) (pose.grip.x - pose.origin.x), (float) (pose.grip.y - pose.origin.y),
                (float) (pose.grip.z - pose.origin.z));
        return new Quaternionf(pose.rotation).conjugate().transform(toGrip).div(pose.scale);
    }

    /**
     * The belt: anywhere around the waist, below the chest and close to the body.
     */
    public static boolean isAtBelt(VrPose vrPose, Vec3 hand, float worldScale) {
        VrPart head = vrPose.getHead();
        if (head == null) {
            return false;
        }
        Vec3 h = head.getPos();
        double below = h.y - hand.y;
        double horizontal = Math.hypot(h.x - hand.x, h.z - hand.z);
        return below > 0.4 * worldScale && below < 1.1 * worldScale && horizontal < 0.45 * worldScale;
    }

    /**
     * The pocket: on the hip on the side of the hand that doesn't hold the gun, so it follows left- or right-handed play.
     */
    static Vec3 pocket(VrPose vrPose, float worldScale) {
        VrPart head = vrPose.getHead();
        if (head == null) {
            return null;
        }
        Vector3f right = headRight(head);
        double side = vrPose.isLeftHanded() ? 0.2 : -0.2;
        // forward is right turned by 90 degrees
        return head.getPos().add((right.x * side + right.z * 0.1) * worldScale, -0.68 * worldScale,
                (right.z * side - right.x * 0.1) * worldScale);
    }

    /**
     * Level, and steady while looking down at the belt, unlike the direction you look in.
     */
    private static Vector3f headRight(VrPart head) {
        Vector3f right = new Quaternionf(head.getRotation()).transform(new Vector3f(1.0F, 0.0F, 0.0F));
        right.y = 0.0F;
        return right.lengthSquared() < 1.0E-4F ? new Vector3f(1.0F, 0.0F, 0.0F) : right.normalize();
    }

    // --- rendering ---

    /**
     * What waits in the pocket for the gun in hand: its magazine, or its ammo if it's loaded round by round. Only while
     * the gun needs it and the inventory has it.
     */
    static void drawPocket(Minecraft mc, LocalPlayer player, ItemStack gun, GunPoseSolver.Pose pose, VrPose vrPose,
                           PoseStack poseStack, Vec3 cam) {
        if (!TaczVRConfig.CLIENT.showPocket.get() || holdingMagazine || holdingRounds || isRocking()) {
            return;
        }
        boolean magazine = canGrabMagazine(player, gun);
        if (!magazine && !canGrabRounds(player, gun)) {
            return;
        }
        Vec3 at = pocket(vrPose, VrClient.localWorldScale());
        if (at == null) {
            return;
        }
        Vector3f right = headRight(vrPose.getHead());
        Quaternionf rotation = new Quaternionf().rotationY((float) Math.atan2(-right.z, right.x));
        if (magazine) {
            drawMagazine(mc, pose, poseStack, cam, at, rotation, pose.scale);
        } else {
            drawRounds(mc, gun, poseStack, cam, at, rotation);
        }
        pocketsDrawn++;
    }

    // for the self-test
    static int pocketsDrawn = 0;

    /**
     * The gun's ammo item in the off-hand, while loose rounds are held.
     */
    static void drawRounds(Minecraft mc, ItemStack gun, PoseStack poseStack, Vec3 cam, Vec3 at, Quaternionfc rotation) {
        GunData data = VrMagazinePacket.roundsGunData(gun);
        if (data == null || mc.level == null) {
            return;
        }
        ItemStack ammo = com.tacz.guns.api.item.builder.AmmoItemBuilder.create().setId(data.getAmmoId()).build();
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.x, at.y, at.z));
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        poseStack.pushPose();
        poseStack.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        poseStack.mulPose(new Quaternionf(rotation));
        poseStack.scale(0.35F, 0.35F, 0.35F);
        mc.getItemRenderer().renderStatic(ammo, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, poseStack, buffers,
                mc.level, 0);
        buffers.endBatch();
        poseStack.popPose();
    }

    @Nullable
    static BedrockPart magazinePart(BedrockGunModel model) {
        List<BedrockPart> path = GunPoseSolver.bonePath(model, GunModelConstant.MAG_NORMAL_NODE);
        return path == null || path.isEmpty() ? null : path.get(path.size() - 1);
    }

    /**
     * Draws the gun's magazine on its own, its pivot at {@code at}, turned like {@code rotation}.
     */
    static void drawMagazine(Minecraft mc, GunPoseSolver.Pose pose, PoseStack poseStack, Vec3 cam,
                             Vec3 at, Quaternionfc rotation, float scale) {
        BedrockGunModel model = pose.model;
        List<BedrockPart> path = GunPoseSolver.bonePath(model, GunModelConstant.MAG_NORMAL_NODE);
        if (path == null || path.isEmpty()) {
            return;
        }
        BedrockPart magazine = path.get(path.size() - 1);
        boolean wasVisible = magazine.visible;
        magazine.visible = true;
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.x, at.y, at.z));
        // position of the magazine pivot in the aim frame, so it can be moved to the hand
        Vector3f magLocal = GunPoseSolver.boneInAimFrame(pose, path);
        poseStack.pushPose();
        poseStack.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        poseStack.mulPose(new Quaternionf(rotation));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-magLocal.x, -magLocal.y, -magLocal.z);
        GunPoseSolver.applyAimFrameChain(poseStack, pose.viewPath);
        for (int i = 0; i < path.size() - 1; i++) {
            path.get(i).translateAndRotateAndScale(poseStack);
        }
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.entityCutout(pose.display.getModelTexture());
        VertexConsumer consumer = buffers.getBuffer(type);
        magazine.render(poseStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, consumer, light, OverlayTexture.NO_OVERLAY);
        buffers.endBatch(type);
        poseStack.popPose();
        magazine.visible = wasVisible;
    }

    /**
     * The magazine while it's rocked in or out: in the gun, tilted as far as the hand still has to go.
     */
    static void drawRocking(Minecraft mc, GunPoseSolver.Pose pose, PoseStack poseStack, Vec3 cam, VrPart off) {
        Vector3d well = GunPoseSolver.boneWorld(pose, GunModelConstant.MAG_NORMAL_NODE);
        if (well == null) {
            return;
        }
        float turned = tilt(pose, off) - rockFrom;
        float angle = Math.max(0.0F, Math.min(ROCK, rock == Rock.IN ? turned + ROCK : turned));
        drawMagazine(mc, pose, poseStack, cam, new Vec3(well.x, well.y, well.z),
                new Quaternionf(pose.rotation).rotateX((float) Math.toRadians(angle)), pose.scale);
    }

    /**
     * Magazines that were just dropped, falling to the floor.
     */
    static void drawDropped(Minecraft mc, GunPoseSolver.Pose pose, PoseStack poseStack, Vec3 cam) {
        long now = System.currentTimeMillis();
        Iterator<DroppedMagazine> it = DROPPED.iterator();
        while (it.hasNext()) {
            DroppedMagazine drop = it.next();
            long age = now - drop.time;
            if (age > DROP_MILLIS) {
                it.remove();
                continue;
            }
            double t = age / 1000.0;
            Vec3 at = drop.start.add(0.0, -4.9 * t * t, 0.0);
            drawMagazine(mc, pose, poseStack, cam, at, drop.rotation, drop.scale);
        }
    }

    private static boolean serverHasMod() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && Net.CHANNEL.isRemotePresent(connection.getConnection());
    }
}
