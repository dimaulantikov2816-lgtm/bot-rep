package dev.aquavisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class AquaConfig {
   public static final String DEATH_FX_BEAM = "beam";
   public static final String DEATH_FX_ANGEL = "angel";
   public static final String DEATH_FX_EXPLOSION = "explosion";
   public static final String DEATH_FX_HOLOGRAM = "hologram";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static AquaConfig instance;
   public Map<String, String> selections = new LinkedHashMap<>();
   public Map<String, String> applied = new LinkedHashMap<>();
   public Map<String, Boolean> appliedVanilla = new LinkedHashMap<>();
   public String deathFx = "beam";
   public int deathFxColor = 2285823;
   public float deathFxIntensity = 1.0F;
   public float deathFxSpeed = 1.0F;
   public float deathFxScale = 1.0F;
   public float deathFxHeight = 1.0F;
   public float scrollSpeed = 0.45F;
   public Set<String> vanillaCategories = new LinkedHashSet<>();
   public boolean deathFxEnabled = true;
   public boolean customSkyEnabled = true;
   public float skyBrightness = 1.0F;
   public boolean hologramEnabled = true;
   public boolean applyToGui = true;
   public boolean applyToHud = true;
   public boolean applyToItems = true;
   public boolean applyToBlocks = true;
   public float crystalSpin = 1.0F;
   public int crystalCoreColor = -1;
   public int fireColor = -1;
   public boolean customCrosshairEnabled = false;
   public String crosshairGrid = "";
   public float totemPopScale = 1.0F;
   public float totemOffhandScale = 1.0F;
   public float mainHandScale = 1.0F;
   public float offHandScale = 1.0F;
   public float mainHandX = 0.0F;
   public float mainHandY = 0.0F;
   public float mainHandZ = 0.0F;
   public float offHandX = 0.0F;
   public float offHandY = 0.0F;
   public float offHandZ = 0.0F;
   public boolean hitboxEnabled = false;
   public int hitboxColor = 16777215;
   public boolean hideLookVector = true;
   public float fireScreenX = 0.0F;
   public float fireScreenY = 0.0F;
   public int outlineColor = -1;
   public float outlineWidth = 1.0F;
   public float menuOpacity = 0.46F;
   public int hatId = 0;
   public int hatColor = 16700714;
   public int capeColor = -1;
   public int capeStyle = 0;
   public int auraId = 0;
   public int auraColor = 8378623;

   public static AquaConfig get() {
      if (instance == null) {
         instance = load();
      }

      return instance;
   }

   private static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("aquavisuals.json");
   }

   public static AquaConfig load() {
      Path var0 = configPath();
      if (Files.exists(var0)) {
         try {
            AquaConfig var3;
            try (BufferedReader var1 = Files.newBufferedReader(var0, StandardCharsets.UTF_8)) {
               AquaConfig var2 = (AquaConfig)GSON.fromJson(var1, AquaConfig.class);
               if (var2 == null) {
                  return new AquaConfig();
               }

               var2.repair();
               var3 = var2;
            }

            return var3;
         } catch (Exception var6) {
         }
      }

      return new AquaConfig();
   }

   private void repair() {
      if (this.selections == null) {
         this.selections = new LinkedHashMap<>();
      }

      if (this.applied == null) {
         this.applied = new LinkedHashMap<>();
      }

      if (this.appliedVanilla == null) {
         this.appliedVanilla = new LinkedHashMap<>();
      }

      if (this.vanillaCategories == null) {
         this.vanillaCategories = new LinkedHashSet<>();
      }

      if (this.deathFxSpeed <= 0.0F) {
         this.deathFxSpeed = 1.0F;
      }

      if (this.deathFxScale <= 0.0F) {
         this.deathFxScale = 1.0F;
      }

      if (this.deathFxHeight <= 0.0F) {
         this.deathFxHeight = 1.0F;
      }

      if (this.scrollSpeed <= 0.0F) {
         this.scrollSpeed = 0.45F;
      }

      if (this.deathFxIntensity <= 0.0F) {
         this.deathFxIntensity = 1.0F;
      }

      if (this.skyBrightness <= 0.0F) {
         this.skyBrightness = 1.0F;
      }

      if (this.deathFx == null || this.deathFx.isEmpty()) {
         this.deathFx = "beam";
      }

      if (this.crystalSpin < 0.0F) {
         this.crystalSpin = 0.0F;
      }

      if (this.crystalSpin > 40.0F) {
         this.crystalSpin = 40.0F;
      }

      if (this.crosshairGrid == null) {
         this.crosshairGrid = "";
      }
   }

   public void save() {
      Path var1 = configPath();

      try {
         Files.createDirectories(var1.getParent());

         try (BufferedWriter var2 = Files.newBufferedWriter(var1, StandardCharsets.UTF_8)) {
            GSON.toJson(this, var2);
         }
      } catch (IOException var7) {
         System.err.println("[AquaVisuals] Could not save config: " + var7);
      }
   }

   public String selection(String var1) {
      return this.selections.get(var1);
   }

   public void select(String var1, String var2) {
      this.selections.put(var1, var2);
   }

   public boolean isVanilla(String var1) {
      return this.vanillaCategories.contains(var1);
   }

   public void setVanilla(String var1, boolean var2) {
      if (var2) {
         this.vanillaCategories.add(var1);
      } else {
         this.vanillaCategories.remove(var1);
      }
   }

   public boolean hasVanilla() {
      return !this.vanillaCategories.isEmpty();
   }

   public boolean isPending(String var1) {
      boolean var2 = this.isVanilla(var1);
      boolean var3 = Boolean.TRUE.equals(this.appliedVanilla.get(var1));
      if (var2) {
         return !var3;
      } else {
         String var4 = this.selections.get(var1);
         return var4 == null ? false : !var4.equals(this.applied.get(var1));
      }
   }

   public boolean hasPending() {
      for (String var2 : this.selections.keySet()) {
         if (this.isPending(var2)) {
            return true;
         }
      }

      return false;
   }

   public void markApplied() {
      this.applied.clear();
      this.applied.putAll(this.selections);
      this.appliedVanilla.clear();

      for (String var2 : this.vanillaCategories) {
         this.appliedVanilla.put(var2, Boolean.TRUE);
      }
   }
}
