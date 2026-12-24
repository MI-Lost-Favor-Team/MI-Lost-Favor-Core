package dev.wp.milfcore.client.feature.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

final class HandParticles {
    private static final ResourceLocation[] ARTIFACT = {MILostFavorCore.locate("textures/item/unknown_artifact.png")};
    private static final ResourceLocation[] GLITTER = particleTextures("glitter");
    private static final ResourceLocation[] SMOKE = particleTextures("generic");
    private static final int WHITE = 0xFFFFFF;

    private static final RandomSource RANDOM = RandomSource.create();
    private static final List<HandParticle> PARTICLES = new ArrayList<>();

    private HandParticles() {
    }

    static void clear() {
        PARTICLES.clear();
    }

    static void tick() {
        PARTICLES.removeIf(HandParticle::tick);
    }

    static void render(PoseStack poseStack, MultiBufferSource buffers, float partialTick) {
        poseStack.pushPose();
        poseStack.scale(0.8F, 0.8F, 0.8F);
        PARTICLES.forEach(particle -> particle.render(poseStack.last().pose(), buffers, partialTick));
        poseStack.popPose();
    }

    static void itemCrumbs(ItemStack stack, Vector3f center) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack).getParticleIcon();
        ResourceLocation[] atlas = {sprite.atlasLocation()};
        for (int i = 0; i < 7; i++) {
            Vector3f direction = randomDirection();
            HandParticle crumb = add(shellEdge(center, direction), direction.mul(0.012F).add(0F, 0.012F, 0F), 10 + RANDOM.nextInt(6), 0.011F, WHITE, atlas);
            crumb.gravity = 0.004F;
            float u = RANDOM.nextInt(4) / 4F;
            float v = RANDOM.nextInt(4) / 4F;
            crumb.setUv(sprite.getU(u), sprite.getV(v), sprite.getU(u + 0.25F), sprite.getV(v + 0.25F));
        }
    }

    static void sparks(Vector3f center, int color, int count, float speed) {
        for (int i = 0; i < count; i++) {
            Vector3f direction = randomDirection();
            HandParticle spark = add(shellEdge(center, direction), direction.mul(speed * (0.4F + RANDOM.nextFloat())), 12 + RANDOM.nextInt(16), 0.03F, i % 3 == 0 ? WHITE : color, GLITTER);
            spark.gravity = 0.002F;
            spark.friction = 0.93F;
        }
    }

    static void ring(Vector3f center, int color, int lifetime) {
        for (int i = 0; i < 16; i++) {
            float angle = Mth.TWO_PI * i / 16F;
            Vector3f offset = new Vector3f(Mth.cos(angle), Mth.sin(angle), 0F).mul(0.42F);
            add(new Vector3f(center).add(offset), offset.div(-lifetime), lifetime, 0.024F, color, GLITTER);
        }
    }

    static void smoke(Vector3f center) {
        for (int i = 0; i < 9; i++) {
            Vector3f direction = randomDirection();
            HandParticle smoke = add(new Vector3f(direction).mul(0.11F).add(center), direction.mul(0.02F), 10 + RANDOM.nextInt(8), 0.05F, 0x8C8C8C, SMOKE);
            smoke.friction = 0.9F;
        }
    }

    static void shards(Vector3f center) {
        float size = ArtifactHandRenderer.ARTIFACT_SIZE / 4F;
        for (int i = 0; i < 5; i++) {
            int column = RANDOM.nextInt(4);
            int row = RANDOM.nextInt(4);
            if (RANDOM.nextBoolean()) column = RANDOM.nextBoolean() ? 0 : 3;
            else row = RANDOM.nextBoolean() ? 0 : 3;

            Vector3f offset = new Vector3f(column - 1.5F, 1.5F - row, 0F).mul(size);
            Vector3f velocity = new Vector3f(offset).mul(0.28F).add(0F, 0.028F, 0F);
            HandParticle shard = add(offset.add(center), velocity, 20 + RANDOM.nextInt(8), size / 2F, WHITE, ARTIFACT);
            shard.setUv(column / 4F, row / 4F, (column + 1) / 4F, (row + 1) / 4F);
            shard.gravity = 0.005F;
            shard.friction = 0.98F;
            shard.spin = Mth.nextFloat(RANDOM, -0.3F, 0.3F);
        }
    }

    private static HandParticle add(Vector3f position, Vector3f velocity, int lifetime, float size, int color, ResourceLocation[] textures) {
        HandParticle particle = new HandParticle(position, velocity, lifetime, size, color, textures);
        PARTICLES.add(particle);
        return particle;
    }

    private static Vector3f shellEdge(Vector3f center, Vector3f direction) {
        return new Vector3f(direction).mul(ArtifactHandRenderer.ARTIFACT_SIZE * Mth.nextFloat(RANDOM, 0.3F, 0.6F)).add(center);
    }

    private static Vector3f randomDirection() {
        float angle = RANDOM.nextFloat() * Mth.TWO_PI;
        return new Vector3f(Mth.cos(angle), Mth.sin(angle), 0F);
    }

    private static ResourceLocation[] particleTextures(String name) {
        ResourceLocation[] textures = new ResourceLocation[8];
        for (int i = 0; i < 8; i++) textures[i] = ResourceLocation.withDefaultNamespace("textures/particle/" + name + "_" + (7 - i) + ".png");
        return textures;
    }

    private static final class HandParticle {
        private final Vector3f position;
        private final Vector3f lastPosition;
        private final Vector3f velocity;
        private final int lifetime;
        private final float size;
        private final int color;
        private final ResourceLocation[] textures;
        private float u0 = 0F;
        private float v0 = 0F;
        private float u1 = 1F;
        private float v1 = 1F;
        private float gravity = 0F;
        private float friction = 1F;
        private float spin = 0F;
        private int age;

        private HandParticle(Vector3f position, Vector3f velocity, int lifetime, float size, int color, ResourceLocation[] textures) {
            this.position = position;
            this.lastPosition = new Vector3f(position);
            this.velocity = velocity;
            this.lifetime = lifetime;
            this.size = size;
            this.color = FastColor.ARGB32.opaque(color);
            this.textures = textures;
        }

        private void setUv(float u0, float v0, float u1, float v1) {
            this.u0 = u0;
            this.v0 = v0;
            this.u1 = u1;
            this.v1 = v1;
        }

        private boolean tick() {
            lastPosition.set(position);
            position.add(velocity);
            velocity.mul(friction).sub(0F, gravity, 0F);
            return ++age >= lifetime;
        }

        private void render(Matrix4f pose, MultiBufferSource buffers, float partialTick) {
            VertexConsumer buffer = buffers.getBuffer(RenderType.text(textures[age * textures.length / lifetime]));
            Matrix4f transform = new Matrix4f(pose)
                    .translate(new Vector3f(lastPosition).lerp(position, partialTick))
                    .rotateZ((age + partialTick) * spin);
            buffer.addVertex(transform, -size, size, 0F).setColor(color).setUv(u0, v0).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(transform, -size, -size, 0F).setColor(color).setUv(u0, v1).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(transform, size, -size, 0F).setColor(color).setUv(u1, v1).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(transform, size, size, 0F).setColor(color).setUv(u1, v0).setLight(LightTexture.FULL_BRIGHT);
        }
    }
}
