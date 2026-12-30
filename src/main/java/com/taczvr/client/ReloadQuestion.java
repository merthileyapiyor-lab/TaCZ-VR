package com.taczvr.client;

import com.taczvr.TaczVRConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.taczvr.compat.Buttons;
import com.taczvr.compat.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Asked once, the first time the game starts in VR: reload guns by hand or automatically? /taczvr reload asks again.
 */
public final class ReloadQuestion extends Screen {
    private static boolean askAgain = false;
    /**
     * Development self-test only: it would open in the middle of the other tests.
     */
    static boolean testAllowed = !Boolean.getBoolean("taczvr.selftest");

    @Nullable
    private final Screen parent;

    ReloadQuestion(@Nullable Screen parent) {
        super(Component.translatable("taczvr.reload.title"));
        this.parent = parent;
    }

    static void askAgain() {
        askAgain = true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.getOverlay() != null || !TaczVRConfig.CLIENT_SPEC.isLoaded()) {
            return;
        }
        // from the title screen, or in the world if VR was switched on later
        boolean free = mc.screen instanceof TitleScreen || mc.screen == null && mc.player != null;
        boolean first = testAllowed && !TaczVRConfig.CLIENT.reloadAsked.get() && TaczVRConfig.CLIENT.enabled.get() && VrClient.isVRActive();
        if (free && (askAgain || first)) {
            askAgain = false;
            mc.setScreen(new ReloadQuestion(mc.screen));
        }
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 110;
        int y = this.height / 2 - 34;
        this.addRenderableWidget(Buttons.builder(Component.translatable("taczvr.reload.hand"), button -> this.choose(true))
                .bounds(x, y, 220, 20).build());
        this.addRenderableWidget(Buttons.builder(Component.translatable("taczvr.reload.auto"), button -> this.choose(false))
                .bounds(x, y + 46, 220, 20).build());
    }

    /**
     * @param byHand magazines and rounds from the pocket, otherwise the gun reloads by itself when it's empty
     */
    void choose(boolean byHand) {
        TaczVRConfig.Client cfg = TaczVRConfig.CLIENT;
        cfg.manualMagazine.set(byHand);
        cfg.handRounds.set(byHand);
        cfg.autoReload.set(!byHand);
        cfg.reloadAsked.set(true);
        TaczVRConfig.CLIENT_SPEC.save();
        MagazineHandler.reset();
        this.onClose();
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        GuiGraphics graphics = new GuiGraphics(poseStack);
        this.renderBackground(poseStack);
        int y = this.height / 2 - 34;
        graphics.drawCenteredString(this.font, this.title, this.width / 2, y - 24, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.translatable("taczvr.reload.hand.about"), this.width / 2, y + 25, 0xA0A0A0);
        graphics.drawCenteredString(this.font, Component.translatable("taczvr.reload.auto.about"), this.width / 2, y + 71, 0xA0A0A0);
        graphics.drawCenteredString(this.font, Component.translatable("taczvr.reload.later"), this.width / 2, y + 96, 0x707070);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        // it would only come back
        return TaczVRConfig.CLIENT.reloadAsked.get();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
