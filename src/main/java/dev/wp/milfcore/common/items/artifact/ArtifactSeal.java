package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

public final class ArtifactSeal extends SavedData {
    private static final String NAME = MILostFavorCore.MOD_ID + "_artifact_seal";
    private static final int NONCE_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final byte[] key;

    private ArtifactSeal(byte[] key) {
        this.key = key;
    }

    public static ArtifactSeal get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ArtifactSeal::create, ArtifactSeal::load), NAME);
    }

    private static ArtifactSeal create() {
        byte[] key = new byte[16];
        RANDOM.nextBytes(key);
        ArtifactSeal seal = new ArtifactSeal(key);
        seal.setDirty();
        return seal;
    }

    private static ArtifactSeal load(CompoundTag tag, HolderLookup.Provider registries) {
        return new ArtifactSeal(tag.getByteArray("key"));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putByteArray("key", key);
        return tag;
    }

    @Nullable
    public String open(byte[] sealed) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, sealed, 0, NONCE_LENGTH));
            return new String(cipher.doFinal(sealed, NONCE_LENGTH, sealed.length - NONCE_LENGTH), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return null;
        }
    }
}
