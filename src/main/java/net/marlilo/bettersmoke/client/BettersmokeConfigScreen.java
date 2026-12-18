package net.marlilo.bettersmoke.client;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.marlilo.bettersmoke.client.BettersmokeConfig;
import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;

@Environment(value=EnvType.CLIENT)
public class BettersmokeConfigScreen
extends Screen {
    private final Screen parent;
    private final BettersmokeConfig cfg = BettersmokeConfig.INSTANCE;
    private static final float DEF_WIND_STRENGTH = 1.0f;
    private static final float DEF_GUST_STRENGTH = 1.0f;
    private static final float DEF_RAIN_WIND_MULTIPLIER = 1.6f;
    private static final float DEF_THUNDER_WIND_MULTIPLIER = 2.2f;
    private static final float DEF_PARTICLE_LIFETIME = 1.0f;
    private static final float DEF_CLUSTER_SCALE = 1.0f;
    private static final float DEF_WIND_DIRECTION = -999.0f;
    private static final float DEF_TURBULENCE_STRENGTH = 1.0f;
    private static final float DEF_RISE_SPEED = 1.0f;
    private static final float DEF_SMOKE_SPREAD = 1.0f;
    private static final float DEF_SOUL_CAMPFIRE_TINT = 1.0f;
    private static boolean advancedExpanded = false;

    public BettersmokeConfigScreen(Screen parent) {
        super((Text)Text.literal((String)"Better Smoke Settings"));
        this.parent = parent;
    }

    private int page;

    @Override
    protected void init() {
        int x=(width-244)/2, y=34;
        if (page==0) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Enabled: " + (cfg.enabled?"ON":"OFF")), b -> {
                cfg.enabled=!cfg.enabled; b.setMessage(Text.literal("Enabled: " + (cfg.enabled?"ON":"OFF")));
            }).dimensions(x,y,244,20).build());
            y+=25;
            addDrawableChild(new WindDirectionSlider(x,y,200,20,cfg.windDirection,v -> cfg.windDirection=v));
            addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {cfg.windDirection=-999;clearAndInit();}).dimensions(x+204,y,40,20).build());
            y=addSliderRow(x,y+25,200,40,4,20,"Particle Lifetime",cfg.particleLifetimeMultiplier,.5f,2,1,v -> cfg.particleLifetimeMultiplier=v);
        } else if (page==1) {
            y=addSliderRow(x,y,200,40,4,20,"Wind Strength",cfg.windStrength,0,3,1,v -> cfg.windStrength=v);
            y=addSliderRow(x,y,200,40,4,20,"Gust Strength",cfg.gustStrength,0,3,1,v -> cfg.gustStrength=v);
            y=addSliderRow(x,y,200,40,4,20,"Turbulence",cfg.turbulenceStrength,0,3,1,v -> cfg.turbulenceStrength=v);
            y=addSliderRow(x,y,200,40,4,20,"Rain Multiplier",cfg.rainWindMultiplier,1,4,1.6f,v -> cfg.rainWindMultiplier=v);
            addSliderRow(x,y,200,40,4,20,"Thunder Multiplier",cfg.thunderWindMultiplier,1,5,2.2f,v -> cfg.thunderWindMultiplier=v);
        } else {
            y=addSliderRow(x,y,200,40,4,20,"Rise Speed",cfg.riseSpeed,.2f,3,1,v -> cfg.riseSpeed=v);
            y=addSliderRow(x,y,200,40,4,20,"Cluster Scale",cfg.clusterScaleMultiplier,.5f,2,1,v -> cfg.clusterScaleMultiplier=v);
            y=addSliderRow(x,y,200,40,4,20,"Smoke Spread",cfg.smokeSpread,.2f,3,1,v -> cfg.smokeSpread=v);
            addSliderRow(x,y,200,40,4,20,"Soul Campfire Tint",cfg.soulCampfireTint,0,1,1,v -> cfg.soulCampfireTint=v);
        }
        int nav=Math.max(170,Math.min(192,height-48));
        addDrawableChild(ButtonWidget.builder(Text.literal("Previous"), b -> {page=(page+2)%3;clearAndInit();}).dimensions(x,nav,120,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Next"), b -> {page=(page+1)%3;clearAndInit();}).dimensions(x+124,nav,120,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset All"), b -> {cfg.resetToDefaults();clearAndInit();}).dimensions(x,nav+24,120,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(x+124,nav+24,120,20).build());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        String section=switch(page) {case 1 -> "Wind and weather"; case 2 -> "Plume details"; default -> "General";};
        context.drawCenteredTextWithShadow(textRenderer,Text.literal("Ember Drift / " + section),width/2,13,0xffe4b6);
        if (cfg.isReadOnly()) context.drawCenteredTextWithShadow(textRenderer,Text.literal("Config read-only: changes are session only"),width/2,Math.min(height-10,218),0xffaa55);
        super.render(context,mouseX,mouseY,delta);
    }

    private int addSliderRow(int x, int y, int sliderW, int resetW, int gap, int h, String label, float current, float min, float max, float defaultVal, Consumer<Float> setter) {
        this.addDrawableChild(new ConfigSlider(x, y, sliderW, h, label, current, min, max, setter));
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)"Reset"), btn -> {
            setter.accept(Float.valueOf(defaultVal));
            this.clearAndInit();
        }).dimensions(x + sliderW + gap, y, resetW, h).build());
        return y + 26;
    }

    public void close() {
        this.cfg.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static class WindDirectionSlider
    extends SliderWidget {
        private static final int STEPS = 361;
        private final Consumer<Float> setter;

        WindDirectionSlider(int x, int y, int w, int h, float currentDegrees, Consumer<Float> setter) {
            super(x, y, w, h, (Text)Text.empty(), WindDirectionSlider.toSliderValue(currentDegrees));
            this.setter = setter;
            this.updateMessage();
        }

        private static double toSliderValue(float degrees) {
            if (degrees == -999.0f) {
                return 0.0;
            }
            int step = Math.round(degrees) + 181;
            step = Math.max(1, Math.min(361, step));
            return (double)step / 361.0;
        }

        private float toDegrees() {
            int step = (int)Math.round(this.value * 361.0);
            if (step <= 0) {
                return -999.0f;
            }
            return step - 181;
        }

        private static String yawToCompass(float yaw) {
            float y = (yaw % 360.0f + 360.0f) % 360.0f;
            if (y < 22.5f) {
                return "S";
            }
            if (y < 67.5f) {
                return "SW";
            }
            if (y < 112.5f) {
                return "W";
            }
            if (y < 157.5f) {
                return "NW";
            }
            if (y < 202.5f) {
                return "N";
            }
            if (y < 247.5f) {
                return "NE";
            }
            if (y < 292.5f) {
                return "E";
            }
            if (y < 337.5f) {
                return "SE";
            }
            return "S";
        }

        protected void updateMessage() {
            float deg = this.toDegrees();
            if (deg == -999.0f) {
                this.setMessage((Text)Text.literal((String)"Wind Direction: Dynamic"));
            } else {
                this.setMessage((Text)Text.literal((String)("Wind Direction: " + (int)deg + "\u00b0 (" + WindDirectionSlider.yawToCompass(deg) + ")")));
            }
        }

        protected void applyValue() {
            this.setter.accept(Float.valueOf(this.toDegrees()));
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static class ConfigSlider
    extends SliderWidget {
        private final String label;
        private final float min;
        private final float max;
        private final Consumer<Float> setter;

        ConfigSlider(int x, int y, int w, int h, String label, float current, float min, float max, Consumer<Float> setter) {
            super(x, y, w, h, (Text)Text.literal((String)(label + ": " + String.format("%.2f", Float.valueOf(current)))), (double)((current - min) / (max - min)));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
        }

        private float mapped() {
            return this.min + (float)this.value * (this.max - this.min);
        }

        protected void updateMessage() {
            this.setMessage((Text)Text.literal((String)(this.label + ": " + String.format("%.2f", Float.valueOf(this.mapped())))));
        }

        protected void applyValue() {
            this.setter.accept(Float.valueOf(this.mapped()));
        }
    }
}
