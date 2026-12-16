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

    protected void init() {
        int centreX = this.width / 2;
        int y = 40;
        int sliderW = 200;
        int resetW = 40;
        int gap = 4;
        int h = 20;
        int rowGap = 26;
        int rowX = centreX - (sliderW + gap + resetW) / 2;
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)("Enabled: " + (this.cfg.enabled ? "ON" : "OFF"))), btn -> {
            this.cfg.enabled = !this.cfg.enabled;
            btn.setMessage((Text)Text.literal((String)("Enabled: " + (this.cfg.enabled ? "ON" : "OFF"))));
        }).dimensions(rowX, y, sliderW + gap + resetW, h).build());
        this.addDrawableChild(new WindDirectionSlider(rowX, y += rowGap, sliderW, h, this.cfg.windDirection, v -> {
            this.cfg.windDirection = v.floatValue();
        }));
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)"Reset"), btn -> {
            this.cfg.windDirection = -999.0f;
            this.clearAndInit();
        }).dimensions(rowX + sliderW + gap, y, resetW, h).build());
        y += rowGap;
        y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Particle Lifetime", this.cfg.particleLifetimeMultiplier, 0.5f, 2.0f, 1.0f, v -> {
            this.cfg.particleLifetimeMultiplier = v.floatValue();
        });
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)("Advanced " + (advancedExpanded ? "\u25b2" : "\u25bc"))), btn -> {
            advancedExpanded = !advancedExpanded;
            this.clearAndInit();
        }).dimensions(rowX, y, sliderW + gap + resetW, h).build());
        y += rowGap;
        if (advancedExpanded) {
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Wind Strength", this.cfg.windStrength, 0.0f, 3.0f, 1.0f, v -> {
                this.cfg.windStrength = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Gust Strength", this.cfg.gustStrength, 0.0f, 3.0f, 1.0f, v -> {
                this.cfg.gustStrength = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Turbulence Strength", this.cfg.turbulenceStrength, 0.0f, 3.0f, 1.0f, v -> {
                this.cfg.turbulenceStrength = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Rise Speed", this.cfg.riseSpeed, 0.2f, 3.0f, 1.0f, v -> {
                this.cfg.riseSpeed = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Rain Wind Multiplier", this.cfg.rainWindMultiplier, 1.0f, 4.0f, 1.6f, v -> {
                this.cfg.rainWindMultiplier = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Thunder Wind Multiplier", this.cfg.thunderWindMultiplier, 1.0f, 5.0f, 2.2f, v -> {
                this.cfg.thunderWindMultiplier = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Cluster Scale", this.cfg.clusterScaleMultiplier, 0.5f, 2.0f, 1.0f, v -> {
                this.cfg.clusterScaleMultiplier = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Smoke Spread", this.cfg.smokeSpread, 0.2f, 3.0f, 1.0f, v -> {
                this.cfg.smokeSpread = v.floatValue();
            });
            y = this.addSliderRow(rowX, y, sliderW, resetW, gap, h, "Soul Campfire Tint", this.cfg.soulCampfireTint, 0.0f, 1.0f, 1.0f, v -> {
                this.cfg.soulCampfireTint = v.floatValue();
            });
        }
        int btnW = 96;
        int btnGap = 8;
        int totalW = btnW * 2 + btnGap;
        int leftX = centreX - totalW / 2;
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)"Reset All"), btn -> {
            this.cfg.resetToDefaults();
            this.clearAndInit();
        }).dimensions(leftX, y += 10, btnW, h).build());
        this.addDrawableChild(ButtonWidget.builder((Text)Text.literal((String)"Done"), btn -> this.close()).dimensions(leftX + btnW + btnGap, y, btnW, h).build());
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
