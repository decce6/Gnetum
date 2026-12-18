package me.decce.gnetum;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import me.decce.gnetum.util.AnyBooleanValue;
import me.decce.gnetum.util.TriStateBoolean;
import me.decce.gnetum.util.TwoStateBoolean;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;

public class GnetumConfig {
    private static final Path PATH;

	static {
		var directory = Paths.get("config");
		if (!Files.exists(directory)) {
			try {
				Files.createDirectory(directory);
			} catch (IOException ignored) {}
		}
		PATH = directory.resolve("gnetum.json");
	}

    private static final Gson COST_GSON = new GsonBuilder().setExclusionStrategies(new ExclusionStrategy() {
        @Override
        public boolean shouldSkipField(FieldAttributes f) {
            return f.getName().equals("showHudFps") || f.getName().equals("screenMaxFps");
        }

        @Override
        public boolean shouldSkipClass(Class<?> clazz) {
            return false;
        }
    }).create();
    private static String lastCostSettings;

    public TwoStateBoolean enabled = new TwoStateBoolean(AnyBooleanValue.ON);
    public TriStateBoolean autoDisable = new TriStateBoolean(AnyBooleanValue.AUTO, false);
    public TwoStateBoolean showHudFps = new TwoStateBoolean(AnyBooleanValue.ON);
    public TwoStateBoolean downscale = new TwoStateBoolean(AnyBooleanValue.OFF);
    public TwoStateBoolean fastFboBlit = new TwoStateBoolean(AnyBooleanValue.ON);
    private int numberOfPasses = 3;
    private int maxFps = 60;
    public int screenMaxFps = 20;

    public LinkedHashMap<String, CachedElement> map = new LinkedHashMap<>();


    public boolean isEnabled() {
        return enabled.get() && !AutoDisable.suppressed();
    }

    private static GnetumConfig createDefault() {
        return new GnetumConfig();
    }

    private static GnetumConfig load() {
        try {
            if (!Files.exists(PATH)) return createDefault();
            String json = Files.readString(PATH);
            Gson gson = new Gson();
            GnetumConfig config = gson.fromJson(json, GnetumConfig.class);
            if (config == null) return createDefault();
            // Recreate runtime state for elements loaded by Gson.
            config.map.replaceAll((name, element) -> new CachedElement(name, element.enabled));
            config.validate();
            return config;
        } catch (IOException e) {
            Gnetum.LOGGER.error("Failed to read configuration!", e);
        } catch (JsonSyntaxException e) {
            Gnetum.LOGGER.error("Failed to parse JSON!", e);
        }
        return createDefault();
    }

    public void validate() {
        this.numberOfPasses = clamp(this.numberOfPasses, 2, 10);
        this.maxFps = clamp(this.maxFps, 1, Constants.UNLIMITED_FPS);
        this.screenMaxFps = clamp(this.screenMaxFps, 1, Constants.SCREEN_UNLIMITED_FPS);
    }

    private static int clamp(int value, int min, int max) { // min & max: inclusive
        return Math.max(Math.min(value, max), min);
    }

    public static void reload() {
        Gnetum.config = load();
    }

    public static void reset() {
        Gnetum.config = createDefault();
        Gnetum.config.save();
    }

    public void save() {
        this.validate();
        String costSettings = COST_GSON.toJson(this);
        if (!costSettings.equals(lastCostSettings)) {
            lastCostSettings = costSettings;
            AutoDisable.reset();
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(this);
        try {
            Files.writeString(PATH, json, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            Gnetum.LOGGER.error("Failed to save config file!", e);
        }
        /*if (PerformanceAnalyzer.latestAnalysisResult != null) {
            PerformanceAnalyzer.latestAnalysisResult.markOutdated();
        }*/
    }

    public int getMaxFps() {
        if (maxFps <= screenMaxFps) return maxFps;
        if (screenMaxFps == Constants.SCREEN_UNLIMITED_FPS) return maxFps;
        return VersionCompatUtil.isInScreen() ? screenMaxFps : maxFps;
    }

    public int getRawMaxFps() {
        return maxFps;
    }

    public void setMaxFps(int maxFps) {
        this.maxFps = maxFps;
    }

    public int getNumberOfPasses() {
        return numberOfPasses;
    }

    public void setNumberOfPasses(int numberOfPasses) {
        if (this.numberOfPasses != numberOfPasses) {
            this.numberOfPasses = numberOfPasses;
            Gnetum.pass = 0;
            Gnetum.framebuffers().markForCatchUp();
        }
    }
}
