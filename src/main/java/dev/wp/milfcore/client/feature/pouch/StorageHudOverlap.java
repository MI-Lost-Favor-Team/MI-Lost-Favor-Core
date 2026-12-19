package dev.wp.milfcore.client.feature.pouch;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.natte.bankstorage.client.BankStorageClient;
import net.natte.bankstorage.client.rendering.BuildModePreviewRenderer;
import net.natte.tankstorage.client.TankStorageClient;
import net.natte.tankstorage.client.rendering.HudRenderer;
import net.neoforged.fml.ModList;

public final class StorageHudOverlap {

    private static final boolean BANK_STORAGE = ModList.get().isLoaded("bankstorage");
    private static final boolean TANK_STORAGE = ModList.get().isLoaded("tankstorage");

    private StorageHudOverlap() {
    }

    public static boolean coversRightOfHotbar(Player player) {
        return BANK_STORAGE && Bank.covers(player)
                || TANK_STORAGE && Tank.covers(player);
    }

    private static boolean onRight(Player player, InteractionHand hand) {
        if (hand == null) {
            return false;
        }
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm()
                : player.getMainArm().getOpposite();
        return arm == HumanoidArm.RIGHT;
    }

    private static final class Bank {
        static boolean covers(Player player) {
            BuildModePreviewRenderer renderer = BankStorageClient.buildModePreviewRenderer;
            return renderer.hasBank()
                    && renderer.getStorage() != null
                    && onRight(player, renderer.renderingFromHand);
        }
    }

    private static final class Tank {
        static boolean covers(Player player) {
            HudRenderer renderer = TankStorageClient.tankHudRenderer;
            return renderer.isRendering() && onRight(player, renderer.renderingFromHand);
        }
    }
}
