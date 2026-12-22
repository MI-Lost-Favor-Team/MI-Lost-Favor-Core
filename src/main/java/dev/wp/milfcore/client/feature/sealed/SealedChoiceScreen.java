package dev.wp.milfcore.client.feature.sealed;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wp.milfcore.networking.payloads.SealedChosenPayload;
import dev.wp.milfcore.registries.MILFDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

import java.util.List;

public final class SealedChoiceScreen extends Screen {
    private static final int APPEAR_TICKS = 8;
    private static final int APPEAR_DELAY = 3;
    private static final int CHOSEN_TICKS = 14;
    private static final int RAYS = 14;
    private static final float ITEM_SCALE = 3F;

    private final List<ItemStack> options;
    private final int color;
    private final float[] hover;
    private int ticks;
    private int chosen = -1;
    private int chosenTicks;

    private SealedChoiceScreen(Component title, int color, List<ItemStack> options) {
        super(title);
        this.options = options;
        this.color = color;
        this.hover = new float[options.size()];
    }

    public static void open(Component title, int color, List<ItemStack> options) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new SealedChoiceScreen(title, color, options));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VAULT_OPEN_SHUTTER, 1F));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        ticks++;
        if (chosen >= 0) {
            if (++chosenTicks >= CHOSEN_TICKS) {
                onClose();
            }
            return;
        }
        LocalPlayer player = minecraft.player;
        if (player == null || !player.getMainHandItem().has(MILFDataComponents.SEALED_CHOICE) && !player.getOffhandItem().has(MILFDataComponents.SEALED_CHOICE)) {
            onClose();
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        float frameTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        int hovered = chosen >= 0 ? -1 : optionAt(mouseX, mouseY);
        for (int i = 0; i < options.size(); i++) {
            hover[i] = Mth.approach(hover[i], i == hovered || i == chosen ? 1F : 0F, 0.2F * minecraft.getTimer().getRealtimeDeltaTicks());
            renderOption(graphics, i, frameTick);
        }
        if (chosen < 0) {
            graphics.drawCenteredString(font, title, width / 2, height / 2 - 72, 0xFFFFFF);
            if (hovered >= 0) {
                graphics.renderTooltip(font, options.get(hovered), mouseX, mouseY);
            }
        }
    }

    private void renderOption(GuiGraphics graphics, int index, float partialTick) {
        float appear = Mth.clamp((ticks + partialTick - index * APPEAR_DELAY) / APPEAR_TICKS, 0F, 1F);
        appear = 1F - Mth.square(1F - appear);
        float leave = chosen < 0 ? 0F : Math.min(1F, (chosenTicks + partialTick) / CHOSEN_TICKS);
        boolean taken = index == chosen;
        float x = Mth.lerp(appear, width / 2F, optionX(index));
        float y = height / 2F - 12F + 2F * Mth.sin((ticks + partialTick) * 0.09F + index * 2F);
        float scale = ITEM_SCALE * appear * (1F + 0.2F * hover[index]);
        if (taken) {
            x = Mth.lerp(leave, x, width / 2F);
            scale *= 1F + 0.4F * Mth.sin(leave * Mth.PI) - Mth.square(Math.max(0F, leave * 2F - 1F)) * 0.9F;
        } else {
            y += 30F * leave * leave;
            scale *= 1F - leave;
        }
        if (scale <= 0.05F) {
            return;
        }

        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();
        poseStack.translate(x, y, 0F);
        if (hover[index] > 0F) {
            renderRays(graphics, hover[index] * (1F - leave), ticks + partialTick);
        }
        poseStack.translate(0F, 0F, 150F - 150F * scale);
        poseStack.scale(scale, scale, scale);
        graphics.renderItem(options.get(index), -8, -8);
        poseStack.popPose();

        if (chosen < 0 && appear >= 1F) {
            int lineY = height / 2 + 26;
            for (FormattedCharSequence line : font.split(label(options.get(index)), spacing() - 10)) {
                graphics.drawCenteredString(font, line, optionX(index), lineY, 0xFFFFFF);
                lineY += font.lineHeight;
            }
        }
    }

    private static Component label(ItemStack option) {
        return option.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet().stream().findFirst()
                .map(entry -> Enchantment.getFullname(entry.getKey(), entry.getIntValue()))
                .orElseGet(option::getHoverName);
    }

    private void renderRays(GuiGraphics graphics, float strength, float time) {
        int center = FastColor.ARGB32.color((int) (strength * 170F), color);
        int edge = FastColor.ARGB32.color(0, color);
        RandomSource random = RandomSource.create(432L);
        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotation(time * 0.01F));
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        for (int i = 0; i < RAYS; i++) {
            float length = Mth.nextFloat(random, 30F, 52F) * (0.6F + 0.4F * strength);
            float halfWidth = length * Mth.nextFloat(random, 0.06F, 0.12F);
            Matrix4f pose = new Matrix4f(poseStack.last().pose()).rotateZ(Mth.TWO_PI * i / RAYS + random.nextFloat() * 0.5F);
            buffer.addVertex(pose, 0F, 0F, 0F).setColor(center);
            buffer.addVertex(pose, length, halfWidth, 0F).setColor(edge);
            buffer.addVertex(pose, length, -halfWidth, 0F).setColor(edge);
            buffer.addVertex(pose, 0F, 0F, 0F).setColor(center);
        }
        poseStack.popPose();
        graphics.flush();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int option = optionAt(mouseX, mouseY);
        if (button != 0 || chosen >= 0 || option < 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        chosen = option;
        PacketDistributor.sendToServer(new SealedChosenPayload(option));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.8F));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_TWINKLE, 1F, 0.6F));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (chosen < 0 && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int optionAt(double mouseX, double mouseY) {
        if (ticks < APPEAR_TICKS + APPEAR_DELAY * options.size() || Math.abs(mouseY - (height / 2F - 12F)) > 32) {
            return -1;
        }
        for (int i = 0; i < options.size(); i++) {
            if (Math.abs(mouseX - optionX(i)) <= 32) {
                return i;
            }
        }
        return -1;
    }

    private int spacing() {
        return Math.min(120, width / options.size());
    }

    private int optionX(int index) {
        return (int) (width / 2F + (index - (options.size() - 1) / 2F) * spacing());
    }
}
