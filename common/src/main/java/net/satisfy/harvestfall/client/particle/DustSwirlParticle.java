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
public class DustSwirlParticle extends TextureSheetParticle {
    private static final float MAX_ALPHA = 0.7F;
    private final double centerX;
    private final double centerZ;
    private final double rise;
    private final float spin;
    private double radius;
    private float angle;

    protected DustSwirlParticle(ClientLevel level, double x, double y, double z, double radius, double rise, double angle, SpriteSet sprites) {
        super(level, x, y, z);
        this.centerX = x;
        this.centerZ = z;
        this.radius = radius;
        this.rise = rise;
        this.angle = (float) angle;
        this.spin = 0.22F + this.random.nextFloat() * 0.12F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = 25 + this.random.nextInt(20);
        this.quadSize = 0.06F + this.random.nextFloat() * 0.1F;
        float shade = 0.8F + this.random.nextFloat() * 0.2F;
        this.rCol = 0.78F * shade;
        this.gCol = 0.62F * shade;
        this.bCol = 0.44F * shade;
        this.alpha = 0.0F;
        this.roll = this.random.nextFloat() * Mth.TWO_PI;
        this.oRoll = this.roll;
        this.setPos(x + Math.cos(this.angle) * radius, y, z + Math.sin(this.angle) * radius);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.angle += this.spin;
        this.radius += 0.012D;
        this.roll += 0.15F;
        this.setPos(this.centerX + Math.cos(this.angle) * this.radius, this.y + this.rise, this.centerZ + Math.sin(this.angle) * this.radius);
        float fadeIn = Math.min(1.0F, this.age / 5.0F);
        float fadeOut = Math.min(1.0F, (this.lifetime - this.age) / 10.0F);
        this.alpha = MAX_ALPHA * Math.min(fadeIn, fadeOut);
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
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double radius, double rise, double angle) {
            return new DustSwirlParticle(level, x, y, z, radius, rise, angle, sprites);
        }
    }
}
