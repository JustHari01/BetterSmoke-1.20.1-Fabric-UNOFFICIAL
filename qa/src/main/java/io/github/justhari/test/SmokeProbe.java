package io.github.justhari.test;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.SharedConstants;
import net.minecraft.Bootstrap;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SmokeProbe implements PreLaunchEntrypoint {
    public void onPreLaunch() {
        try {
            SharedConstants.createGameVersion();
            Bootstrap.initialize();
            Class<?> cfgClass = Class.forName("net.marlilo.bettersmoke.client.BettersmokeConfig");
            Object cfg = cfgClass.getField("INSTANCE").get(null);
            Path file=FabricLoader.getInstance().getConfigDir().resolve("bettersmoke.json");
            Files.createDirectories(file.getParent());
            Files.writeString(file,"{}");
            cfgClass.getMethod("load").invoke(cfg);
            cfgClass.getField("windStrength").setFloat(cfg, 2.0f);
            cfgClass.getField("windDirection").setFloat(cfg, 90.0f);
            cfgClass.getMethod("save").invoke(cfg);
            cfgClass.getMethod("resetToDefaults").invoke(cfg);
            cfgClass.getMethod("load").invoke(cfg);
            if (cfgClass.getField("windStrength").getFloat(cfg) != 2.0f
                    || cfgClass.getField("windDirection").getFloat(cfg) != 90.0f)
                throw new AssertionError("Config round trip failed");
            String external="{\"windStrength\":1,\"unknown\":true}";
            Files.writeString(file,external);
            cfgClass.getMethod("load").invoke(cfg);
            if (!(boolean)cfgClass.getMethod("isReadOnly").invoke(cfg)) throw new AssertionError("Unknown setting accepted");
            cfgClass.getMethod("save").invoke(cfg);
            if (!Files.readString(file).equals(external)) throw new AssertionError("Unknown config overwritten");
            Files.writeString(file,"{\"windStrength\":99,\"windDirection\":-999}");
            cfgClass.getMethod("load").invoke(cfg);
            if (cfgClass.getField("windStrength").getFloat(cfg)!=3f) throw new AssertionError("Bounds failed");
            Files.writeString(file,external);
            cfgClass.getMethod("save").invoke(cfg);
            if (!Files.readString(file).equals(external)) throw new AssertionError("External change overwritten");
            Class.forName("net.minecraft.client.particle.CampfireSmokeParticle", false, getClass().getClassLoader());
            Class.forName("net.minecraft.block.entity.CampfireBlockEntity", false, getClass().getClassLoader());
            System.out.println("BETTERSMOKE_PROBE_PASS");
            System.exit(0);
        } catch (Throwable e) {
            e.printStackTrace(); System.exit(2);
        }
    }
}
