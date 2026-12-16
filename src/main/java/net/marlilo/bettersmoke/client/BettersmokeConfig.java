package net.marlilo.bettersmoke.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(value=EnvType.CLIENT)
public class BettersmokeConfig {
    public static final BettersmokeConfig INSTANCE = new BettersmokeConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("bettersmoke.json");
    public boolean enabled = true;
    public float windStrength = 1.0f;
    public float gustStrength = 1.0f;
    public float rainWindMultiplier = 1.6f;
    public float thunderWindMultiplier = 2.2f;
    public float particleLifetimeMultiplier = 1.0f;
    public float clusterScaleMultiplier = 1.0f;
    public float windDirection = -999.0f;
    public float turbulenceStrength = 1.0f;
    public float riseSpeed = 1.0f;
    public float smokeSpread = 1.0f;
    public float soulCampfireTint = 1.0f;

    public void load() {
        if (Files.exists(CONFIG_PATH, new LinkOption[0])) {
            try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH);){
                BettersmokeConfig loaded = (BettersmokeConfig)GSON.fromJson((Reader)reader, BettersmokeConfig.class);
                if (loaded != null) {
                    this.copyFrom(loaded);
                }
            }
            catch (IOException e) {
                System.err.println("[bettersmoke] Failed to load config: " + e.getMessage());
            }
        }
    }

    public void save() {
        try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH, new OpenOption[0]);){
            GSON.toJson((Object)this, (Appendable)writer);
        }
        catch (IOException e) {
            System.err.println("[bettersmoke] Failed to save config: " + e.getMessage());
        }
    }

    public void resetToDefaults() {
        this.copyFrom(new BettersmokeConfig());
    }

    private void copyFrom(BettersmokeConfig other) {
        this.enabled = other.enabled;
        this.windStrength = other.windStrength;
        this.gustStrength = other.gustStrength;
        this.rainWindMultiplier = other.rainWindMultiplier;
        this.thunderWindMultiplier = other.thunderWindMultiplier;
        this.particleLifetimeMultiplier = other.particleLifetimeMultiplier;
        this.clusterScaleMultiplier = other.clusterScaleMultiplier;
        this.windDirection = other.windDirection;
        this.turbulenceStrength = other.turbulenceStrength;
        this.riseSpeed = other.riseSpeed;
        this.smokeSpread = other.smokeSpread;
        this.soulCampfireTint = other.soulCampfireTint;
    }
}
