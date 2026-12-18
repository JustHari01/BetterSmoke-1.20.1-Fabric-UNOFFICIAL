package net.marlilo.bettersmoke.client;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.*;
import java.util.Set;

public class BettersmokeConfig {
    public static final BettersmokeConfig INSTANCE = new BettersmokeConfig();
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bettersmoke.json");
    private static final Set<String> NUMBERS = Set.of("windStrength", "gustStrength", "rainWindMultiplier", "thunderWindMultiplier", "particleLifetimeMultiplier", "clusterScaleMultiplier", "windDirection", "turbulenceStrength", "riseSpeed", "smokeSpread", "soulCampfireTint");
    public boolean enabled = true;
    public float windStrength=1, gustStrength=1, rainWindMultiplier=1.6f, thunderWindMultiplier=2.2f;
    public float particleLifetimeMultiplier=1, clusterScaleMultiplier=1, windDirection=-999;
    public float turbulenceStrength=1, riseSpeed=1, smokeSpread=1, soulCampfireTint=1;
    private transient boolean readOnly;
    private transient String loadedText;

    public boolean isReadOnly() { return readOnly; }
    public void load() {
        try {
            if (Files.notExists(FILE)) { loadedText=null; readOnly=false; return; }
            String text=Files.readString(FILE);
            JsonObject values=new JsonObject();
            try (JsonReader reader=new JsonReader(new StringReader(text))) {
                reader.setLenient(false); reader.beginObject();
                while (reader.hasNext()) {
                    String key=reader.nextName();
                    if (values.has(key)) throw new JsonParseException("Duplicate setting");
                    if (key.equals("enabled") && reader.peek()==JsonToken.BOOLEAN) values.addProperty(key,reader.nextBoolean());
                    else if (NUMBERS.contains(key) && reader.peek()==JsonToken.NUMBER) values.addProperty(key,reader.nextDouble());
                    else throw new JsonParseException("Unknown setting or type");
                }
                reader.endObject();
                if (reader.peek()!=JsonToken.END_DOCUMENT) throw new JsonParseException("Trailing data");
            }
            copyFrom(JSON.fromJson(values,BettersmokeConfig.class));
            loadedText=text; readOnly=false;
        } catch (IOException | RuntimeException e) {
            readOnly=true;
            System.err.println("[bettersmoke] Unsupported or unreadable config. Changes will last only for this session.");
        }
    }
    public void save() {
        if (readOnly) return;
        Path temp=null;
        try {
            String current=Files.notExists(FILE)?null:Files.readString(FILE);
            if (!java.util.Objects.equals(current,loadedText)) {
                readOnly=true;
                System.err.println("[bettersmoke] Config changed externally. The on-disk file was not replaced.");
                return;
            }
            Files.createDirectories(FILE.getParent());
            String text=JSON.toJson(this);
            temp=Files.createTempFile(FILE.getParent(),"bettersmoke-",".tmp");
            Files.writeString(temp,text);
            try { Files.move(temp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING); }
            loadedText=text;
        } catch (IOException | RuntimeException e) {
            System.err.println("[bettersmoke] Failed to save config: " + e.getMessage());
        } finally {
            if (temp!=null) try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }
    public void resetToDefaults() { copyFrom(new BettersmokeConfig()); }
    private static float bound(float x,float min,float max,float fallback) {
        return Float.isFinite(x)?Math.max(min,Math.min(max,x)):fallback;
    }
    private void copyFrom(BettersmokeConfig c) {
        enabled=c.enabled; windStrength=bound(c.windStrength,0,3,1); gustStrength=bound(c.gustStrength,0,3,1);
        rainWindMultiplier=bound(c.rainWindMultiplier,1,4,1.6f); thunderWindMultiplier=bound(c.thunderWindMultiplier,1,5,2.2f);
        particleLifetimeMultiplier=bound(c.particleLifetimeMultiplier,.5f,2,1); clusterScaleMultiplier=bound(c.clusterScaleMultiplier,.5f,2,1);
        windDirection=c.windDirection==-999?-999:bound(c.windDirection,-180,180,-999);
        turbulenceStrength=bound(c.turbulenceStrength,0,3,1); riseSpeed=bound(c.riseSpeed,.2f,3,1);
        smokeSpread=bound(c.smokeSpread,.2f,3,1); soulCampfireTint=bound(c.soulCampfireTint,0,1,1);
    }
}
