package dev.wp.milfcore.common.items.sealed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.ArtifactSeal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.List;

public record SealedChoice(String kind, String contents, boolean paid) {
    public static final int OPTION_COUNT = 3;

    public static final Codec<SealedChoice> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("kind").forGetter(SealedChoice::kind),
            Codec.STRING.fieldOf("contents").forGetter(SealedChoice::contents),
            Codec.BOOL.optionalFieldOf("paid", false).forGetter(SealedChoice::paid)
    ).apply(instance, SealedChoice::new));

    private static final Codec<List<ItemStack>> OPTIONS_CODEC = ItemStack.CODEC.listOf();

    public static SealedChoice close(MinecraftServer server, String kind, List<ItemStack> options) {
        CompoundTag tag = new CompoundTag();
        tag.put("options", OPTIONS_CODEC.encodeStart(ops(server), options).getOrThrow());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            NbtIo.write(tag, new DataOutputStream(bytes));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new SealedChoice(kind, Base64.getEncoder().encodeToString(ArtifactSeal.get(server).close(bytes.toByteArray())), false);
    }

    public List<ItemStack> open(MinecraftServer server) {
        try {
            byte[] bytes = ArtifactSeal.get(server).openBytes(Base64.getDecoder().decode(contents));
            if (bytes == null) {
                return List.of();
            }
            CompoundTag tag = NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes)));
            return OPTIONS_CODEC.parse(ops(server), tag.get("options")).getOrThrow();
        } catch (Exception e) {
            MILostFavorCore.LOGGER.warn("Failed to read sealed contents", e);
            return List.of();
        }
    }

    public SealedChoice withPaid() {
        return new SealedChoice(kind, contents, true);
    }

    private static RegistryOps<Tag> ops(MinecraftServer server) {
        return server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
    }
}
