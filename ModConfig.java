package dev.anchormacro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anchor_macro.json");
   private static final Path PRESETS = FabricLoader.getInstance().getConfigDir().resolve("enchantedclient").resolve("presets");
   public int anchorSlot = 0;
   public int glowstoneSlot = 1;
   public int totemSlot = 2;
   public int slotDelayTicks = 1;
   public int chargeDelayTicks = 1;
   public int explodeDelayTicks = 1;
   public int crystalsPerSecond = 5;
   public int crystalJitterPercent = 0;
   public boolean crystalShakeEnabled;
   public int crystalShakePercent = 65;
   public boolean fastCrystalEnabled = true;
   public boolean anchorMacroEnabled = true;
   public boolean anchorReturnPreviousSlot;
   public boolean safeAnchorEnabled;
   public int safeAnchorBlockType;
   public int safeAnchorSpeed = 1;
   public int obsidianSlot = 3;
   public int safeGlowstoneSlot = 1;
   public int safeBoomSlot = 2;
   public int safeObsidianSlot = 3;
   public int safeCameraSpeed = 100;
   public int safeCameraSharpness = 2;
   public int safeCameraArc = 100;
   public int safeCameraJitter = 20;
   public int safeCameraReaction = 20;
   public int safeCameraDeadzone = 5;
   public boolean triggerbotEnabled;
   public int triggerbotDelayMs = 120;
   public boolean blockEspEnabled;
   public int blockEspRange = 16;
   public int blockEspTarget = 0;
   public int crystalMode = 0;
   public int guiScalePercent = 100;
   public int guiOpacityPercent = 38;
   public int guiTheme = 0;
   public int guiMotionPercent = 100;
   public int guiBackdropPercent = 6;
   public int runMacroKey = 71;
   public int anchorKey = 295;
   public int safeAnchorKey = 296;
   public int crystalKey = 297;
   public int triggerbotKey = 298;
   public int blockEspKey = 299;
   public int autoTotemKey = 300;
   public boolean autoTotemEnabled;
   public boolean autoTotemLegit;
   public boolean autoTotemHotbarFill;
   public boolean autoTotemHuman;
   public int autoTotemDelay = 2;
   public int autoTotemSlot;
   public int autoTotemHumanPercent = 10;
   public boolean autoTotemCloseAfter = true;
   public boolean doubleAnchorEnabled;
   public int doubleAnchorBlockType;
   public int doubleAnchorSlot;
   public int doubleAnchorKey = -1;
   public int doubleAnchorDelayTicks = 1;
   public final Map<String, Integer> bindModes = new HashMap<>();

   public int bindMode(String id) {
      return Math.max(0, Math.min(2, this.bindModes.getOrDefault(id, 0)));
   }

   public void setBindMode(String id, int mode) {
      this.bindModes.put(id, Math.max(0, Math.min(2, mode)));
   }

   public void load() {
      if (!Files.exists(FILE)) {
         this.save();
      } else {
         try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            this.anchorSlot = clamp(json, "anchorSlot", this.anchorSlot, 0, 8);
            this.glowstoneSlot = clamp(json, "glowstoneSlot", this.glowstoneSlot, 0, 8);
            this.totemSlot = clamp(json, "totemSlot", this.totemSlot, 0, 8);
            this.slotDelayTicks = clamp(json, "slotDelayTicks", this.slotDelayTicks, 0, 20);
            this.chargeDelayTicks = clamp(json, "chargeDelayTicks", this.chargeDelayTicks, 0, 20);
            this.explodeDelayTicks = clamp(json, "explodeDelayTicks", this.explodeDelayTicks, 0, 20);
            this.crystalsPerSecond = clamp(json, "crystalsPerSecond", this.crystalsPerSecond, 1, 20);
            this.crystalJitterPercent = clamp(json, "crystalJitterPercent", this.crystalJitterPercent, 0, 80);
            this.crystalShakeEnabled = json.has("crystalShakeEnabled") && json.get("crystalShakeEnabled").getAsBoolean();
            this.crystalShakePercent = clamp(json, "crystalShakePercent", this.crystalShakePercent, 0, 100);
            this.fastCrystalEnabled = !json.has("fastCrystalEnabled") || json.get("fastCrystalEnabled").getAsBoolean();
            this.anchorMacroEnabled = !json.has("anchorMacroEnabled") || json.get("anchorMacroEnabled").getAsBoolean();
            this.anchorReturnPreviousSlot = json.has("anchorReturnPreviousSlot") && json.get("anchorReturnPreviousSlot").getAsBoolean();
            this.safeAnchorEnabled = json.has("safeAnchorEnabled") && json.get("safeAnchorEnabled").getAsBoolean();
            this.safeAnchorBlockType = clamp(json, "safeAnchorBlockType", this.safeAnchorBlockType, 0, 1);
            this.safeAnchorSpeed = clamp(json, "safeAnchorSpeed", this.safeAnchorSpeed, 1, 30);
            this.obsidianSlot = clamp(json, "obsidianSlot", this.obsidianSlot, 0, 8);
            this.safeGlowstoneSlot = clamp(json, "safeGlowstoneSlot", this.safeGlowstoneSlot, 0, 8);
            this.safeBoomSlot = clamp(json, "safeBoomSlot", this.safeBoomSlot, 0, 8);
            this.safeObsidianSlot = clamp(json, "safeObsidianSlot", this.safeObsidianSlot, 0, 8);
            this.safeCameraSpeed = clamp(json, "safeCameraSpeed", this.safeCameraSpeed, 50, 250);
            this.safeCameraSharpness = clamp(json, "safeCameraSharpness", this.safeCameraSharpness, 1, 6);
            this.safeCameraArc = clamp(json, "safeCameraArc", this.safeCameraArc, 0, 100);
            this.safeCameraJitter = clamp(json, "safeCameraJitter", this.safeCameraJitter, 0, 50);
            this.safeCameraReaction = clamp(json, "safeCameraReaction", this.safeCameraReaction, 0, 100);
            this.safeCameraDeadzone = clamp(json, "safeCameraDeadzone", this.safeCameraDeadzone, 1, 10);
            this.triggerbotEnabled = json.has("triggerbotEnabled") && json.get("triggerbotEnabled").getAsBoolean();
            this.triggerbotDelayMs = clamp(json, "triggerbotDelayMs", this.triggerbotDelayMs, 50, 500);
            this.blockEspEnabled = json.has("blockEspEnabled") && json.get("blockEspEnabled").getAsBoolean();
            this.blockEspRange = clamp(json, "blockEspRange", this.blockEspRange, 6, 32);
            this.blockEspTarget = clamp(json, "blockEspTarget", this.blockEspTarget, 0, 2);
            this.crystalMode = clamp(json, "crystalMode", this.crystalMode, 0, 1);
            this.guiScalePercent = clamp(json, "guiScalePercent", this.guiScalePercent, 80, 110);
            this.guiOpacityPercent = clamp(json, "guiOpacityPercent", this.guiOpacityPercent, 20, 60);
            this.guiTheme = clamp(json, "guiTheme", this.guiTheme, 0, 1);
            this.guiMotionPercent = clamp(json, "guiMotionPercent", this.guiMotionPercent, 0, 150);
            this.guiBackdropPercent = clamp(json, "guiBackdropPercent", this.guiBackdropPercent, 0, 30);
            this.runMacroKey = clamp(json, "runMacroKey", this.runMacroKey, -1, 512);
            this.anchorKey = clamp(json, "anchorKey", this.anchorKey, -1, 512);
            this.safeAnchorKey = clamp(json, "safeAnchorKey", this.safeAnchorKey, -1, 512);
            this.crystalKey = clamp(json, "crystalKey", this.crystalKey, -1, 512);
            this.triggerbotKey = clamp(json, "triggerbotKey", this.triggerbotKey, -1, 512);
            this.blockEspKey = clamp(json, "blockEspKey", this.blockEspKey, -1, 512);
            this.autoTotemKey = clamp(json, "autoTotemKey", this.autoTotemKey, -1, 512);
            this.autoTotemEnabled = json.has("autoTotemEnabled") && json.get("autoTotemEnabled").getAsBoolean();
            this.autoTotemLegit = json.has("autoTotemLegit") && json.get("autoTotemLegit").getAsBoolean();
            this.autoTotemHotbarFill = json.has("autoTotemHotbarFill") && json.get("autoTotemHotbarFill").getAsBoolean();
            this.autoTotemHuman = json.has("autoTotemHuman") && json.get("autoTotemHuman").getAsBoolean();
            this.autoTotemDelay = clamp(json, "autoTotemDelay", this.autoTotemDelay, 0, 20);
            this.autoTotemSlot = clamp(json, "autoTotemSlot", this.autoTotemSlot, 0, 8);
            this.autoTotemHumanPercent = clamp(json, "autoTotemHumanPercent", this.autoTotemHumanPercent, 0, 30);
            this.autoTotemCloseAfter = !json.has("autoTotemCloseAfter") || json.get("autoTotemCloseAfter").getAsBoolean();
            this.doubleAnchorEnabled = json.has("doubleAnchorEnabled") && json.get("doubleAnchorEnabled").getAsBoolean();
            this.doubleAnchorBlockType = clamp(json, "doubleAnchorBlockType", this.doubleAnchorBlockType, 0, 1);
            this.doubleAnchorSlot = clamp(json, "doubleAnchorSlot", this.doubleAnchorSlot, 0, 8);
            this.doubleAnchorKey = clamp(json, "doubleAnchorKey", this.doubleAnchorKey, -1, 512);
            this.doubleAnchorDelayTicks = clamp(json, "doubleAnchorDelayTicks", this.doubleAnchorDelayTicks, 0, 20);
            this.bindModes.clear();
            JsonObject savedBindings = json.has("bindings") && json.get("bindings").isJsonObject() ? json.getAsJsonObject("bindings") : json;
            if (savedBindings != json) {
               this.runMacroKey = clamp(savedBindings, "run", this.runMacroKey, -1, 512);
               this.anchorKey = clamp(savedBindings, "anchor", this.anchorKey, -1, 512);
               this.safeAnchorKey = clamp(savedBindings, "safe", this.safeAnchorKey, -1, 512);
               this.crystalKey = clamp(savedBindings, "crystal", this.crystalKey, -1, 512);
               this.triggerbotKey = clamp(savedBindings, "triggerbot", this.triggerbotKey, -1, 512);
               this.blockEspKey = clamp(savedBindings, "esp", this.blockEspKey, -1, 512);
               this.autoTotemKey = clamp(savedBindings, "totem", this.autoTotemKey, -1, 512);
               this.doubleAnchorKey = clamp(savedBindings, "double", this.doubleAnchorKey, -1, 512);
            }

            JsonObject savedModes = savedBindings.has("modes") && savedBindings.get("modes").isJsonObject()
               ? savedBindings.getAsJsonObject("modes")
               : (json.has("bindModes") && json.get("bindModes").isJsonObject() ? json.getAsJsonObject("bindModes") : new JsonObject());

            for (Entry<String, JsonElement> entry : savedModes.entrySet()) {
               this.bindModes.put(entry.getKey(), Math.max(0, Math.min(2, entry.getValue().getAsInt())));
            }
         } catch (Exception var6) {
            System.err.println("[Anchor Macro] Could not read config; using defaults: " + var6.getMessage());
         }
      }
   }

   public void save() {
      JsonObject json = new JsonObject();
      json.addProperty("anchorSlot", this.anchorSlot);
      json.addProperty("glowstoneSlot", this.glowstoneSlot);
      json.addProperty("totemSlot", this.totemSlot);
      json.addProperty("slotDelayTicks", this.slotDelayTicks);
      json.addProperty("chargeDelayTicks", this.chargeDelayTicks);
      json.addProperty("explodeDelayTicks", this.explodeDelayTicks);
      json.addProperty("crystalsPerSecond", this.crystalsPerSecond);
      json.addProperty("crystalJitterPercent", this.crystalJitterPercent);
      json.addProperty("crystalShakeEnabled", this.crystalShakeEnabled);
      json.addProperty("crystalShakePercent", this.crystalShakePercent);
      json.addProperty("fastCrystalEnabled", this.fastCrystalEnabled);
      json.addProperty("anchorMacroEnabled", this.anchorMacroEnabled);
      json.addProperty("anchorReturnPreviousSlot", this.anchorReturnPreviousSlot);
      json.addProperty("safeAnchorEnabled", this.safeAnchorEnabled);
      json.addProperty("safeAnchorBlockType", this.safeAnchorBlockType);
      json.addProperty("safeAnchorSpeed", this.safeAnchorSpeed);
      json.addProperty("obsidianSlot", this.obsidianSlot);
      json.addProperty("safeGlowstoneSlot", this.safeGlowstoneSlot);
      json.addProperty("safeBoomSlot", this.safeBoomSlot);
      json.addProperty("safeObsidianSlot", this.safeObsidianSlot);
      json.addProperty("safeCameraSpeed", this.safeCameraSpeed);
      json.addProperty("safeCameraSharpness", this.safeCameraSharpness);
      json.addProperty("safeCameraArc", this.safeCameraArc);
      json.addProperty("safeCameraJitter", this.safeCameraJitter);
      json.addProperty("safeCameraReaction", this.safeCameraReaction);
      json.addProperty("safeCameraDeadzone", this.safeCameraDeadzone);
      json.addProperty("triggerbotEnabled", this.triggerbotEnabled);
      json.addProperty("triggerbotDelayMs", this.triggerbotDelayMs);
      json.addProperty("blockEspEnabled", this.blockEspEnabled);
      json.addProperty("blockEspRange", this.blockEspRange);
      json.addProperty("blockEspTarget", this.blockEspTarget);
      json.addProperty("crystalMode", this.crystalMode);
      json.addProperty("guiScalePercent", this.guiScalePercent);
      json.addProperty("guiOpacityPercent", this.guiOpacityPercent);
      json.addProperty("guiTheme", this.guiTheme);
      json.addProperty("guiMotionPercent", this.guiMotionPercent);
      json.addProperty("guiBackdropPercent", this.guiBackdropPercent);
      json.addProperty("runMacroKey", this.runMacroKey);
      json.addProperty("anchorKey", this.anchorKey);
      json.addProperty("safeAnchorKey", this.safeAnchorKey);
      json.addProperty("crystalKey", this.crystalKey);
      json.addProperty("triggerbotKey", this.triggerbotKey);
      json.addProperty("blockEspKey", this.blockEspKey);
      json.addProperty("autoTotemKey", this.autoTotemKey);
      json.addProperty("autoTotemEnabled", this.autoTotemEnabled);
      json.addProperty("autoTotemLegit", this.autoTotemLegit);
      json.addProperty("autoTotemHotbarFill", this.autoTotemHotbarFill);
      json.addProperty("autoTotemHuman", this.autoTotemHuman);
      json.addProperty("autoTotemDelay", this.autoTotemDelay);
      json.addProperty("autoTotemSlot", this.autoTotemSlot);
      json.addProperty("autoTotemHumanPercent", this.autoTotemHumanPercent);
      json.addProperty("autoTotemCloseAfter", this.autoTotemCloseAfter);
      json.addProperty("doubleAnchorEnabled", this.doubleAnchorEnabled);
      json.addProperty("doubleAnchorBlockType", this.doubleAnchorBlockType);
      json.addProperty("doubleAnchorSlot", this.doubleAnchorSlot);
      json.addProperty("doubleAnchorKey", this.doubleAnchorKey);
      json.addProperty("doubleAnchorDelayTicks", this.doubleAnchorDelayTicks);
      JsonObject modes = new JsonObject();
      this.bindModes.forEach(modes::addProperty);
      json.add("bindModes", modes);
      JsonObject bindings = new JsonObject();
      bindings.addProperty("run", this.runMacroKey);
      bindings.addProperty("anchor", this.anchorKey);
      bindings.addProperty("safe", this.safeAnchorKey);
      bindings.addProperty("crystal", this.crystalKey);
      bindings.addProperty("triggerbot", this.triggerbotKey);
      bindings.addProperty("esp", this.blockEspKey);
      bindings.addProperty("totem", this.autoTotemKey);
      bindings.addProperty("double", this.doubleAnchorKey);
      bindings.add("modes", modes.deepCopy());
      json.add("bindings", bindings);

      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(json));
      } catch (IOException var5) {
         System.err.println("[Anchor Macro] Could not save config: " + var5.getMessage());
      }
   }

   public List<String> presets() {
      try {
         Files.createDirectories(PRESETS);

         List var2;
         try (Stream<Path> files = Files.list(PRESETS)) {
            var2 = files.filter(p -> p.toString().endsWith(".json"))
               .map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
               .sorted(String.CASE_INSENSITIVE_ORDER)
               .toList();
         }

         return var2;
      } catch (IOException var6) {
         return List.of();
      }
   }

   public boolean savePreset(String name) {
      String safe = name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
      if (!safe.isEmpty() && safe.length() <= 32) {
         try {
            Files.createDirectories(PRESETS);
            this.save();
            Files.copy(FILE, PRESETS.resolve(safe + ".json"), StandardCopyOption.REPLACE_EXISTING);
            return true;
         } catch (IOException var4) {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean loadPreset(String name) {
      try {
         Path preset = PRESETS.resolve(name + ".json").normalize();
         if (preset.getParent().equals(PRESETS.normalize()) && Files.isRegularFile(preset)) {
            Files.copy(preset, FILE, StandardCopyOption.REPLACE_EXISTING);
            this.load();
            return true;
         } else {
            return false;
         }
      } catch (IOException var3) {
         return false;
      }
   }

   public boolean deletePreset(String name) {
      try {
         Path preset = PRESETS.resolve(name + ".json").normalize();
         return preset.getParent().equals(PRESETS.normalize()) && Files.deleteIfExists(preset);
      } catch (IOException var3) {
         return false;
      }
   }

   private static int clamp(JsonObject json, String key, int fallback, int min, int max) {
      return json.has(key) ? Math.max(min, Math.min(max, json.get(key).getAsInt())) : fallback;
   }
}
