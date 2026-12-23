package dev.wp.milfcore.common.feature.veil;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID)
public final class CrimsonVeil {

    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, MILostFavorCore.locate("crimson_veil"));
    public static final TagKey<Item> EXITS = ItemTags.create(MILostFavorCore.locate("crimson_veil_exits"));

    private static final String ELIXIR_DRUNK = "crimson_veil_potion_drinked";
    private static final String RETURN_POINT = "crimson_veil_return_pos";
    private static final int SLEEP_TICKS = 90;

    private CrimsonVeil() {
    }

    public static void onElixirDrunk(ServerPlayer player) {
        player.getPersistentData().putBoolean(ELIXIR_DRUNK, true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.isSleeping()
                && player.getSleepTimer() >= SLEEP_TICKS
                && player.getPersistentData().getBoolean(ELIXIR_DRUNK)
                && player.level().dimension() != DIMENSION) {
            enter(player);
        }
    }

    @SubscribeEvent
    public static void onItemUsed(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getItem().is(EXITS)
                && player.level().dimension() == DIMENSION
                && player.getPersistentData().contains(RETURN_POINT)) {
            leave(player);
        }
    }

    private static void enter(ServerPlayer player) {
        ServerLevel veil = player.server.getLevel(DIMENSION);
        if (veil == null) {
            return;
        }
        player.stopSleepInBed(true, true);
        BlockPos origin = player.blockPosition();
        CompoundTag returnPoint = new CompoundTag();
        returnPoint.putDouble("x", origin.getX() + 0.5);
        returnPoint.putDouble("y", origin.getY());
        returnPoint.putDouble("z", origin.getZ() + 0.5);
        returnPoint.putString("dimension", player.level().dimension().location().toString());

        veil.getChunk(origin);
        BlockPos surface = veil.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, origin);
        if (!teleport(player, veil, surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5)) {
            return;
        }
        player.getPersistentData().put(RETURN_POINT, returnPoint);
        player.getPersistentData().remove(ELIXIR_DRUNK);
        blind(player, 200);
        player.playNotifySound(SoundEvents.BREEZE_IDLE_GROUND, SoundSource.AMBIENT, 1F, 0.5F);
    }

    private static void leave(ServerPlayer player) {
        CompoundTag returnPoint = player.getPersistentData().getCompound(RETURN_POINT);
        ResourceLocation dimension = ResourceLocation.parse(returnPoint.getString("dimension"));
        ServerLevel level = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        if (level != null && teleport(player, level, returnPoint.getDouble("x"), returnPoint.getDouble("y"), returnPoint.getDouble("z"))) {
            player.getPersistentData().remove(RETURN_POINT);
            blind(player, 400);
        }
    }

    private static boolean teleport(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        player.teleportTo(level, x, y, z, player.getYRot(), player.getXRot());
        return player.level() == level;
    }

    private static void blind(ServerPlayer player, int ticks) {
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, ticks));
    }
}
