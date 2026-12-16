package net.marlilo.bettersmoke.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(value=EnvType.CLIENT)
@Mixin(value={Particle.class})
public interface AbstractParticleAccessor {
    @Accessor(value="velocityX")
    public double bettersmoke$getVelocityX();

    @Accessor(value="velocityX")
    public void bettersmoke$setVelocityX(double var1);

    @Accessor(value="velocityY")
    public double bettersmoke$getVelocityY();

    @Accessor(value="velocityY")
    public void bettersmoke$setVelocityY(double var1);

    @Accessor(value="velocityZ")
    public double bettersmoke$getVelocityZ();

    @Accessor(value="velocityZ")
    public void bettersmoke$setVelocityZ(double var1);

    @Accessor(value="age")
    public int bettersmoke$getAge();

    @Accessor(value="age")
    public void bettersmoke$setAge(int var1);

    @Accessor(value="maxAge")
    public int bettersmoke$getMaxAge();

    @Accessor(value="maxAge")
    public void bettersmoke$setMaxAge(int var1);

    @Invoker(value="markDead")
    public void bettersmoke$markDead();

    @Accessor(value="x")
    public double bettersmoke$getX();

    @Accessor(value="x")
    public void bettersmoke$setX(double var1);

    @Accessor(value="y")
    public double bettersmoke$getY();

    @Accessor(value="z")
    public double bettersmoke$getZ();

    @Accessor(value="z")
    public void bettersmoke$setZ(double var1);

    @Accessor(value="red")
    public float bettersmoke$getRed();

    @Accessor(value="red")
    public void bettersmoke$setRed(float var1);

    @Accessor(value="green")
    public float bettersmoke$getGreen();

    @Accessor(value="green")
    public void bettersmoke$setGreen(float var1);

    @Accessor(value="blue")
    public float bettersmoke$getBlue();

    @Accessor(value="blue")
    public void bettersmoke$setBlue(float var1);

    @Accessor(value="alpha")
    public float bettersmoke$getAlpha();

    @Accessor(value="alpha")
    public void bettersmoke$setAlpha(float var1);
}
