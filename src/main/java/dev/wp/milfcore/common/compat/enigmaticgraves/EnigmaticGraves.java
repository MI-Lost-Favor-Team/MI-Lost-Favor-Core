package dev.wp.milfcore.common.compat.enigmaticgraves;

import auviotre.enigmatic.legacy.contents.item.rings.CursedRing;
import auviotre.enigmatic.legacy.handlers.SoulArchive;
import auviotre.enigmatic.legacy.registries.EnigmaticEnchantments;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import auviotre.enigmatic.legacy.registries.EnigmaticTags;
import com.b1n_ry.yigd.events.ServerEventHandler;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.DropRulesEvent;

public final class EnigmaticGraves {
    private static boolean dispatching;

    private EnigmaticGraves() {
    }

    public static boolean isDispatching() {
        return dispatching;
    }

    public static void afterConfirmedDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        applyStones(player, event.getSource());
        dispatching = true;
        try {
            new ServerEventHandler().onLivingDeath(event);
        } finally {
            dispatching = false;
        }
    }

    public static boolean keptOnDeath(LivingEntity entity, ItemStack stack) {
        if (stack.is(EnigmaticItems.CURSED_RING) || stack.is(EnigmaticItems.REDEMPTION_RING) || stack.is(EnigmaticTags.Items.AMULETS)) {
            return true;
        }
        Holder<Enchantment> binding = entity.registryAccess().holderOrThrow(EnigmaticEnchantments.ETERNAL_BINDING_CURSE);
        return EnchantmentHelper.getTagEnchantmentLevel(binding, stack) > 0;
    }

    public static boolean escapesToRespawn(Player player) {
        return CursedRing.POSSESSIONS.containsEntry(player, EnigmaticItems.ESCAPE_SCROLL);
    }

    public static SoulArchive.DimensionalPosition respawnPosition(ServerPlayer player) {
        return SoulArchive.getRespawnPos(player);
    }

    public static Vec3 graveOrigin(SoulArchive.DimensionalPosition respawn) {
        return new Vec3(respawn.getPosX(), respawn.getPosY() - 1.0, respawn.getPosZ());
    }


    private static void applyStones(ServerPlayer player, DamageSource source) {
        Multimap<Player, ItemLike> possessions = CursedRing.POSSESSIONS;
        boolean blessed = possessions.containsEntry(player, EnigmaticItems.BLESS_STONE);
        boolean cursed = possessions.containsEntry(player, EnigmaticItems.CURSED_STONE);
        if (!blessed && !cursed) {
            return;
        }
        CuriosApi.getCuriosInventory(player).ifPresent(handler ->
                NeoForge.EVENT_BUS.post(new DropRulesEvent(player, handler, source, 0, false)));
        removeAll(possessions, player, EnigmaticItems.BLESS_STONE);
        removeAll(possessions, player, EnigmaticItems.CURSED_STONE);
    }

    private static void removeAll(Multimap<Player, ItemLike> possessions, Player player, ItemLike item) {
        while (possessions.remove(player, item)) {
        }
    }
}
