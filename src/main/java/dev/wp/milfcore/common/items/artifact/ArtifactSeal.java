package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.apache.commons.lang3.ArrayUtils;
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

    public byte[] close(String relic) {
        return close(relic.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] close(byte[] content) {
        byte[] nonce = new byte[NONCE_LENGTH];
        RANDOM.nextBytes(nonce);
        try {
            return ArrayUtils.addAll(nonce, cipher(Cipher.ENCRYPT_MODE, nonce).doFinal(content));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @Nullable
    public String open(byte[] sealed) {
        byte[] relic = openBytes(sealed);
        return relic == null ? null : new String(relic, StandardCharsets.UTF_8);
    }

    @Nullable
    public byte[] openBytes(byte[] sealed) {
        try {
            return cipher(Cipher.DECRYPT_MODE, sealed).doFinal(sealed, NONCE_LENGTH, sealed.length - NONCE_LENGTH);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return null;
        }
    }

    private Cipher cipher(int mode, byte[] nonce) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce, 0, NONCE_LENGTH));
        return cipher;
    }
}
