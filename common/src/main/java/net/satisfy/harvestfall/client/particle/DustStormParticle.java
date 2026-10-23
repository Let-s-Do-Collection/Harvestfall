package net.satisfy.harvestfall.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class DustStormParticle extends TextureSheetParticle {
    private static final float MAX_ALPHA = 0.55F;

    protected DustStormParticle(ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet sprites) {
        super(level, x, y, z, velocityX, velocityY, velocityZ);
        this.xd = velocityX;
        this.yd = velocityY;
        this.zd = velocityZ;
        this.gravity = 0.0F;
        this.friction = 0.99F;
        this.hasPhysics = true;
        this.lifetime = 40 + this.random.nextInt(40);
        this.quadSize = 0.12F + this.random.nextFloat() * 0.18F;
        float shade = 0.85F + this.random.nextFloat() * 0.15F;
        this.rCol = 0.76F * shade;
        this.gCol = 0.6F * shade;
        this.bCol = 0.42F * shade;
        this.alpha = 0.0F;
        this.roll = this.random.nextFloat() * Mth.TWO_PI;
        this.oRoll = this.roll;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        super.tick();
        this.roll += 0.05F;
        this.yd += Mth.sin(this.age * 0.25F) * 0.003D;
        float fadeIn = Math.min(1.0F, this.age / 8.0F);
        float fadeOut = Math.min(1.0F, (this.lifetime - this.age) / 12.0F);
        this.alpha = MAX_ALPHA * Math.min(fadeIn, fadeOut);
        if (this.onGround || Math.abs(this.xd) + Math.abs(this.zd) < 0.02D) {
            this.remove();
        }
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
            return new DustStormParticle(level, x, y, z, velocityX, velocityY, velocityZ, sprites);
        }
    }
}
