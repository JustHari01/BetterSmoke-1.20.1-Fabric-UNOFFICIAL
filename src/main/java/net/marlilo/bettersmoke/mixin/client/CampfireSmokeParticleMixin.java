package net.marlilo.bettersmoke.mixin.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.marlilo.bettersmoke.client.BettersmokeConfig;
import net.marlilo.bettersmoke.client.WindManager;
import net.marlilo.bettersmoke.mixin.client.AbstractParticleAccessor;
import net.marlilo.bettersmoke.mixin.client.BillboardParticleAccessor;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.HayBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.CampfireBlock;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={CampfireSmokeParticle.class})
public abstract class CampfireSmokeParticleMixin {
    @Unique
    private int bettersmoke$adjacentCount = -1;
    @Unique
    private float bettersmoke$initScale;
    @Unique
    private float bettersmoke$initAlpha;
    @Unique
    private float bettersmoke$initRed;
    @Unique
    private boolean bettersmoke$hasHaybale;
    @Unique
    private float bettersmoke$seedX;
    @Unique
    private float bettersmoke$seedZ;
    @Unique
    private float bettersmoke$seedPhase;
    @Unique
    private boolean bettersmoke$isBeehive;
    @Unique
    private boolean bettersmoke$isSoulCampfire;

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void bettersmoke$onInit(CallbackInfo ci) {
        if (!BettersmokeConfig.INSTANCE.enabled) {
            return;
        }
        AbstractParticleAccessor self = (AbstractParticleAccessor)((Object)this);
        BillboardParticleAccessor sqp = (BillboardParticleAccessor)((Object)this);
        this.bettersmoke$initAlpha = self.bettersmoke$getAlpha();
        this.bettersmoke$initScale = sqp.bettersmoke$getScale();
        this.bettersmoke$initRed = self.bettersmoke$getRed();
        int maxAge = self.bettersmoke$getMaxAge();
        double px = self.bettersmoke$getX();
        double py = self.bettersmoke$getY();
        double pz = self.bettersmoke$getZ();
        ClientWorld world = MinecraftClient.getInstance().world;
        boolean isBeehiveSmoke = false;
        if (world != null) {
            block0: for (int dy = 0; dy <= 4; ++dy) {
                int baseY = (int)Math.floor(py) - dy;
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        BlockPos check = new BlockPos((int)Math.floor(px) + dx, baseY, (int)Math.floor(pz) + dz);
                        BlockState st = world.getBlockState(check);
                        if (!(st.getBlock() instanceof CampfireBlock) || !st.contains((Property)Properties.LIT) || !((Boolean)st.get((Property)Properties.LIT)).booleanValue()) continue;
                        if (CampfireSmokeParticleMixin.hasBeehiveAbove((World)world, check) || !world.isSkyVisible(check.up())) {
                            isBeehiveSmoke = true;
                            break block0;
                        }
                        this.bettersmoke$isSoulCampfire = st.isOf(Blocks.SOUL_CAMPFIRE);
                        break block0;
                    }
                }
            }
        }
        if (!isBeehiveSmoke && (maxAge >= 200 || this.bettersmoke$isSoulCampfire)) {
            self.bettersmoke$setAlpha(0.0f);
            sqp.bettersmoke$setScale(0.0f);
        }
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void bettersmoke$onTickHead(CallbackInfo ci) {
        if (!BettersmokeConfig.INSTANCE.enabled || this.bettersmoke$isBeehive) {
            return;
        }
        AbstractParticleAccessor self = (AbstractParticleAccessor)((Object)this);
        if (this.bettersmoke$adjacentCount == -1) {
            int maxAgeFinal;
            Random rng = new Random();
            this.bettersmoke$seedX = rng.nextFloat() * ((float)Math.PI * 2);
            this.bettersmoke$seedZ = rng.nextFloat() * ((float)Math.PI * 2);
            this.bettersmoke$seedPhase = rng.nextFloat() * ((float)Math.PI * 2);
            double px = self.bettersmoke$getX();
            double py = self.bettersmoke$getY();
            double pz = self.bettersmoke$getZ();
            ClientWorld world = MinecraftClient.getInstance().world;
            int count = 0;
            boolean haybale = false;
            if (world != null) {
                BlockPos campfirePos = null;
                block0: for (int dy = 0; dy <= 4; ++dy) {
                    int baseY = (int)Math.floor(py) - dy;
                    for (int dx = -1; dx <= 1; ++dx) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            BlockPos check = new BlockPos((int)Math.floor(px) + dx, baseY, (int)Math.floor(pz) + dz);
                            BlockState st = world.getBlockState(check);
                            if (!(st.getBlock() instanceof CampfireBlock) || !st.contains((Property)Properties.LIT) || !((Boolean)st.get((Property)Properties.LIT)).booleanValue()) continue;
                            campfirePos = check;
                            break block0;
                        }
                    }
                }
                if (campfirePos != null && (CampfireSmokeParticleMixin.hasBeehiveAbove((World)world, campfirePos) || !world.isSkyVisible(campfirePos.up()))) {
                    this.bettersmoke$isBeehive = true;
                    this.bettersmoke$adjacentCount = 0;
                    return;
                }
                if (campfirePos != null) {
                    int maxAge;
                    this.bettersmoke$isSoulCampfire = world.getBlockState(campfirePos).isOf(Blocks.SOUL_CAMPFIRE);
                    ArrayList<BlockPos> cluster = new ArrayList<BlockPos>();
                    HashSet<BlockPos> visitedBFS = new HashSet<BlockPos>();
                    ArrayDeque<BlockPos> bfsQueue = new ArrayDeque<BlockPos>();
                    bfsQueue.add(campfirePos);
                    visitedBFS.add(campfirePos);
                    while (!bfsQueue.isEmpty() && cluster.size() < 64) {
                        BlockPos cur = (BlockPos)bfsQueue.poll();
                        cluster.add(cur);
                        if (world.getBlockState(cur.down()).getBlock() instanceof HayBlock) {
                            haybale = true;
                        }
                        for (Direction dir : Direction.Type.HORIZONTAL) {
                            BlockState st;
                            BlockPos nb = cur.offset(dir);
                            if (visitedBFS.contains(nb) || !((st = world.getBlockState(nb)).getBlock() instanceof CampfireBlock) || !st.contains((Property)Properties.LIT) || !((Boolean)st.get((Property)Properties.LIT)).booleanValue() || CampfireSmokeParticleMixin.hasBeehiveAbove((World)world, nb) || !world.isSkyVisible(nb.up())) continue;
                            visitedBFS.add(nb);
                            bfsQueue.add(nb);
                        }
                    }
                    count = cluster.size() - 1;
                    if (count > 0 && (maxAge = self.bettersmoke$getMaxAge()) >= 200) {
                        float mult = haybale ? 1.8f : 1.3f;
                        self.bettersmoke$setMaxAge((int)((float)maxAge * (mult *= BettersmokeConfig.INSTANCE.particleLifetimeMultiplier)));
                    }
                }
            }
            if ((maxAgeFinal = self.bettersmoke$getMaxAge()) < 200) {
                count = 0;
            }
            this.bettersmoke$adjacentCount = count;
            this.bettersmoke$hasHaybale = haybale;
            if (count > 0) {
                float yVar = this.bettersmoke$seedPhase / ((float)Math.PI * 2);
                self.bettersmoke$setVelocityY(self.bettersmoke$getVelocityY() + (double)(-0.015f + yVar * 0.03f));
            }
        }
        int age = self.bettersmoke$getAge();
        int maxAge = self.bettersmoke$getMaxAge();
        float ageFactor = (float)age / (float)Math.max(maxAge, 1);
        if (this.bettersmoke$adjacentCount > 0) {
            double windScale = this.bettersmoke$hasHaybale ? 1.6 : 1.0;
            double windInfluence = 0.0012 * (0.1 + (double)ageFactor * 2.0) * windScale;
            self.bettersmoke$setVelocityX(self.bettersmoke$getVelocityX() + WindManager.getWindX() * windInfluence);
            self.bettersmoke$setVelocityZ(self.bettersmoke$getVelocityZ() + WindManager.getWindZ() * windInfluence);
            if (ageFactor > 0.05f) {
                float turbRamp = (ageFactor - 0.05f) / 0.95f;
                float turbStrength = (float)(0.0015 * (double)Math.min(1.0f, turbRamp * 2.0f));
                float t = ageFactor * 18.0f;
                double turbX = Math.sin(t + this.bettersmoke$seedX) * (double)turbStrength + Math.sin(t * 1.7f + this.bettersmoke$seedPhase) * (double)turbStrength * 0.5;
                double turbZ = Math.cos(t + this.bettersmoke$seedZ) * (double)turbStrength + Math.cos(t * 2.1f + this.bettersmoke$seedPhase * 1.3f) * (double)turbStrength * 0.5;
                self.bettersmoke$setVelocityX(self.bettersmoke$getVelocityX() + turbX);
                self.bettersmoke$setVelocityZ(self.bettersmoke$getVelocityZ() + turbZ);
            }
            double gustInfluence = windScale * 0.001 * (0.3 + (double)ageFactor);
            self.bettersmoke$setVelocityX(self.bettersmoke$getVelocityX() + WindManager.getGustX() * gustInfluence);
            self.bettersmoke$setVelocityZ(self.bettersmoke$getVelocityZ() + WindManager.getGustZ() * gustInfluence);
        } else {
            double px = self.bettersmoke$getX();
            double py = self.bettersmoke$getY();
            double pz = self.bettersmoke$getZ();
            float turbPhaseX = (float)(px * 127.3 + py * 311.7);
            float turbPhaseZ = (float)(pz * 191.1 + py * 59.3 + px * 17.7);
            float turbPhaseY = (float)(pz * 89.7 + px * 233.1);
            float turbMult = BettersmokeConfig.INSTANCE.turbulenceStrength;
            float turbRamp = Math.max(0.0f, ageFactor - 0.2f) / 0.8f;
            float turbStrength = turbRamp * turbRamp * 0.005f * turbMult;
            float turbT = ageFactor * 20.0f;
            double turbX = Math.sin(turbT + turbPhaseX) * (double)turbStrength + Math.sin(turbT * 2.3f + turbPhaseX * 1.5f) * (double)turbStrength * 0.4;
            double turbZ = Math.cos(turbT + turbPhaseZ) * (double)turbStrength + Math.cos(turbT * 2.7f + turbPhaseZ * 1.7f) * (double)turbStrength * 0.4;
            float turbRampY = Math.max(0.0f, ageFactor - 0.1f) / 0.9f;
            float turbStrengthY = turbRampY * 0.011f * turbMult;
            double turbY = Math.sin(turbT * 1.0f + turbPhaseY) * (double)turbStrengthY * 0.42 + Math.sin(turbT * 2.8f + turbPhaseY * 1.3f) * (double)turbStrengthY * 0.38 + Math.sin(turbT * 7.1f + turbPhaseY * 0.6f) * (double)turbStrengthY * 0.14 + Math.sin(turbT * 14.3f + turbPhaseY * 0.9f) * (double)turbStrengthY * 0.06;
            double windInfluence = 0.001 * (0.3 + (double)ageFactor * 1.5);
            double gustInfluence = 8.0E-4 * (0.2 + (double)ageFactor);
            double gustMag = Math.abs(WindManager.getGustX()) + Math.abs(WindManager.getGustZ());
            self.bettersmoke$setVelocityX(self.bettersmoke$getVelocityX() + WindManager.getWindX() * windInfluence + WindManager.getGustX() * gustInfluence + turbX);
            self.bettersmoke$setVelocityZ(self.bettersmoke$getVelocityZ() + WindManager.getWindZ() * windInfluence + WindManager.getGustZ() * gustInfluence + turbZ);
            self.bettersmoke$setVelocityY(self.bettersmoke$getVelocityY() + turbY - gustMag * 3.0E-4 * (0.2 + (double)ageFactor));
        }
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void bettersmoke$onTickTail(CallbackInfo ci) {
        if (!BettersmokeConfig.INSTANCE.enabled || this.bettersmoke$isBeehive) {
            return;
        }
        AbstractParticleAccessor self = (AbstractParticleAccessor)((Object)this);
        BillboardParticleAccessor sqp = (BillboardParticleAccessor)((Object)this);
        int age = self.bettersmoke$getAge();
        int maxAge = self.bettersmoke$getMaxAge();
        float ageFactor = (float)age / (float)Math.max(maxAge, 1);
        if (this.bettersmoke$adjacentCount > 0) {
            float alphaFade;
            float scaleCfg = BettersmokeConfig.INSTANCE.clusterScaleMultiplier;
            float endMult = Math.min(this.bettersmoke$hasHaybale ? 9.0f + (float)this.bettersmoke$adjacentCount * 0.5f : 7.0f + (float)this.bettersmoke$adjacentCount * 0.5f, this.bettersmoke$hasHaybale ? 14.0f : 11.0f) * scaleCfg;
            float tSize = this.bettersmoke$seedX / ((float)Math.PI * 2);
            float sizeVar = 0.6f + (float)Math.sqrt(tSize) * 0.8f;
            float minScale = this.bettersmoke$initScale;
            float maxScale = this.bettersmoke$initScale * (this.bettersmoke$hasHaybale ? 12.0f : 8.0f);
            float endScale = Math.min(this.bettersmoke$initScale * endMult * sizeVar, maxScale);
            float scaleFactor = ageFactor * (float)Math.sqrt(ageFactor);
            float rawScale = minScale + (endScale - minScale) * scaleFactor;
            sqp.bettersmoke$setScale(Math.max(minScale, Math.min(maxScale, rawScale)));
            if (ageFactor < 0.6f) {
                alphaFade = 1.0f;
            } else {
                float t = (ageFactor - 0.6f) / 0.4f;
                alphaFade = 1.0f - t * t;
            }
            self.bettersmoke$setAlpha(this.bettersmoke$initAlpha * Math.max(0.0f, alphaFade));
            if (this.bettersmoke$isSoulCampfire) {
                float tint = BettersmokeConfig.INSTANCE.soulCampfireTint;
                float ageLerp = Math.min(1.0f, ageFactor / 0.4f);
                float darkBase = this.bettersmoke$initRed * 0.45f;
                float tintedRG = darkBase + (this.bettersmoke$initRed * 0.7f - darkBase) * ageLerp;
                float tintedB = darkBase + (this.bettersmoke$initRed * 0.9f - darkBase) * ageLerp;
                self.bettersmoke$setRed(this.bettersmoke$initRed + (tintedRG - this.bettersmoke$initRed) * tint);
                self.bettersmoke$setGreen(this.bettersmoke$initRed + (tintedRG - this.bettersmoke$initRed) * tint);
                self.bettersmoke$setBlue(this.bettersmoke$initRed + (tintedB - this.bettersmoke$initRed) * tint);
            } else {
                float targetC = Math.min(this.bettersmoke$initRed * 1.1f, 1.0f);
                float c = this.bettersmoke$initRed * 0.65f + (targetC - this.bettersmoke$initRed * 0.65f) * Math.min(1.0f, ageFactor / 0.3f);
                self.bettersmoke$setRed(c);
                self.bettersmoke$setGreen(c);
                self.bettersmoke$setBlue(c);
            }
        } else {
            float holdUntil = 0.65f;
            float alphaFade = ageFactor < holdUntil ? 1.0f : 1.0f - (ageFactor - holdUntil) / (1.0f - holdUntil);
            self.bettersmoke$setAlpha(this.bettersmoke$initAlpha * Math.max(0.0f, alphaFade));
            float endScale = this.bettersmoke$initScale * (this.bettersmoke$hasHaybale ? 4.0f : 2.0f);
            sqp.bettersmoke$setScale(this.bettersmoke$initScale + (endScale - this.bettersmoke$initScale) * ageFactor);
            if (this.bettersmoke$isSoulCampfire) {
                float tint = BettersmokeConfig.INSTANCE.soulCampfireTint;
                float ageLerp = Math.min(1.0f, ageFactor / 0.4f);
                float darkBase = this.bettersmoke$initRed * 0.45f;
                float tintedRG = darkBase + (this.bettersmoke$initRed * 0.7f - darkBase) * ageLerp;
                float tintedB = darkBase + (this.bettersmoke$initRed * 0.9f - darkBase) * ageLerp;
                self.bettersmoke$setRed(this.bettersmoke$initRed + (tintedRG - this.bettersmoke$initRed) * tint);
                self.bettersmoke$setGreen(this.bettersmoke$initRed + (tintedRG - this.bettersmoke$initRed) * tint);
                self.bettersmoke$setBlue(this.bettersmoke$initRed + (tintedB - this.bettersmoke$initRed) * tint);
            }
        }
    }

    @Unique
    private static boolean hasBeehiveAbove(World world, BlockPos pos) {
        for (int dy = 1; dy <= 5; ++dy) {
            BlockState above = world.getBlockState(pos.up(dy));
            if (!above.isOf(Blocks.BEEHIVE) && !above.isOf(Blocks.BEE_NEST)) continue;
            return true;
        }
        return false;
    }
}
