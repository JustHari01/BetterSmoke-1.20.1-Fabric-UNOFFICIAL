package net.marlilo.bettersmoke.mixin.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.marlilo.bettersmoke.client.BettersmokeConfig;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Property;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={CampfireBlockEntity.class})
public class CampfireBlockEntityMixin {
    @Inject(method={"clientTick"}, at={@At(value="HEAD")}, cancellable=true)
    private static void bettersmoke$replaceSmoke(World world, BlockPos pos, BlockState state, CampfireBlockEntity blockEntity, CallbackInfo ci) {
        if (!BettersmokeConfig.INSTANCE.enabled) {
            return;
        }
        if (!world.isClient()) {
            return;
        }
        if (!((Boolean)state.get((Property)CampfireBlock.LIT)).booleanValue()) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.particleManager == null) {
            return;
        }
        if (CampfireBlockEntityMixin.hasBeehiveAbove(world, pos) || !world.isSkyVisible(pos.up())) {
            return;
        }
        boolean haybale = world.getBlockState(pos.down()).isOf(Blocks.HAY_BLOCK);
        ci.cancel();
        Random random = world.getRandom();
        ArrayList<BlockPos> cluster = new ArrayList<BlockPos>();
        HashSet<BlockPos> visited = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        BlockPos start = pos.toImmutable();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty() && cluster.size() < 64) {
            BlockPos cur = (BlockPos)queue.poll();
            cluster.add(cur);
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos nb = cur.offset(dir).toImmutable();
                if (visited.contains(nb) || !CampfireBlockEntityMixin.isLitCampfire(world, nb) || CampfireBlockEntityMixin.hasBeehiveAbove(world, nb) || !world.isSkyVisible(nb.up())) continue;
                visited.add(nb);
                queue.add(nb);
            }
        }
        if (cluster.size() == 1) {
            BettersmokeConfig cfg = BettersmokeConfig.INSTANCE;
            double velY = (haybale ? 0.1 : 0.07) * (double)cfg.riseSpeed;
            double spread = 0.6 * (double)cfg.smokeSpread;
            DefaultParticleType smokeType = haybale ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
            int attempts = haybale ? 5 : 3;
            for (int i = 0; i < attempts; ++i) {
                if (random.nextInt(10) != 0) continue;
                double x = (double)pos.getX() + 0.5 + (random.nextDouble() - 0.5) * spread;
                double y = (double)pos.getY() + 0.8 + random.nextDouble() * 0.2;
                double z = (double)pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * spread;
                double vx = (random.nextDouble() - 0.5) * 0.012;
                double vz = (random.nextDouble() - 0.5) * 0.012;
                mc.particleManager.addParticle((ParticleEffect)smokeType, x, y, z, vx, velY, vz);
            }
        } else {
            BlockPos leader = cluster.stream().min(Comparator.comparingInt((BlockPos bp) -> bp.getX()).thenComparingInt(bp -> bp.getZ())).orElse(start);
            if (!start.equals((Object)leader)) {
                return;
            }
            int clusterSize = cluster.size();
            double centroidX = 0.0;
            double centroidZ = 0.0;
            boolean clusterHaybale = false;
            for (BlockPos cp : cluster) {
                centroidX += (double)cp.getX() + 0.5;
                centroidZ += (double)cp.getZ() + 0.5;
                if (!world.getBlockState(cp.down()).isOf(Blocks.HAY_BLOCK)) continue;
                clusterHaybale = true;
            }
            centroidX /= (double)clusterSize;
            centroidZ /= (double)clusterSize;
            double spread = Math.min(clusterHaybale ? 0.6 + (double)(clusterSize - 1) * 0.35 : 0.5 + (double)(clusterSize - 1) * 0.3, 4.0);
            double clusterVelY = clusterHaybale ? 0.12 : 0.08;
            int attempts = Math.min(clusterHaybale ? 12 * clusterSize : 8 * clusterSize, 80);
            for (int i = 0; i < attempts; ++i) {
                if (random.nextInt(10) != 0) continue;
                double x = centroidX + (random.nextDouble() - 0.5) * spread;
                double y = (double)start.getY() + 0.8 + random.nextDouble() * 0.1;
                double z = centroidZ + (random.nextDouble() - 0.5) * spread;
                double vx = (random.nextDouble() - 0.5) * 0.02;
                double vz = (random.nextDouble() - 0.5) * 0.02;
                mc.particleManager.addParticle((ParticleEffect)ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, vx, clusterVelY, vz);
            }
        }
    }

    private static boolean isLitCampfire(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        return s.getBlock() instanceof CampfireBlock && (Boolean)s.get((Property)CampfireBlock.LIT) != false;
    }

    private static boolean hasBeehiveAbove(World world, BlockPos pos) {
        for (int dy = 1; dy <= 5; ++dy) {
            BlockState above = world.getBlockState(pos.up(dy));
            if (!above.isOf(Blocks.BEEHIVE) && !above.isOf(Blocks.BEE_NEST)) continue;
            return true;
        }
        return false;
    }
}
