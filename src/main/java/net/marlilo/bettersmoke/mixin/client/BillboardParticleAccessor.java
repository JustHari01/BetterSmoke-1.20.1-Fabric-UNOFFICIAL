package net.marlilo.bettersmoke.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.BillboardParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(value=EnvType.CLIENT)
@Mixin(value={BillboardParticle.class})
public interface BillboardParticleAccessor {
    @Accessor(value="scale")
    public float bettersmoke$getScale();

    @Accessor(value="scale")
    public void bettersmoke$setScale(float var1);
}
