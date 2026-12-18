package dev.aquavisuals.pack;

import dev.aquavisuals.catalog.TextureCatalog;
import dev.aquavisuals.catalog.TextureVariant;
import dev.aquavisuals.config.AquaConfig;
import dev.aquavisuals.util.AquaIds;
import dev.aquavisuals.visual.VisualTweaks;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3264;
import net.minecraft.class_7699;

public final class AquaPackManager {
   public static final String PACK_ID = "0_aquavisuals";
   public static final String PACK_TITLE = "AquaVisuals (internal)";
   private static final Set<String> ITEM_CATEGORIES = Set.of(
      "totem", "end_crystal", "netherite_sword", "netherite_axe", "netherite_pickaxe", "mace", "netherite_spear", "ender_pearl", "shield"
   );
   private static final Set<String> BLOCK_CATEGORIES = Set.of("obsidian", "glowstone", "respawn_anchor", "fire");
   private static final Set<String> HUD_CATEGORIES = Set.of("hotbar", "crosshair");
   private static final Set<String> ANIMATED_TEXTURES = Set.of(
      "textures/block/fire_0.png",
      "textures/block/fire_1.png",
      "textures/block/respawn_anchor_top.png",
      "textures/block/respawn_anchor_top_off.png",
      "textures/block/soul_fire_0.png",
      "textures/block/soul_fire_1.png"
   );
   private static final byte[] VANILLA_ANIM_MCMETA = "{\"animation\":{}}".getBytes(StandardCharsets.UTF_8);
   private static AquaPackResources resources;
   private static boolean initialized;
   private static boolean packActive;
   private static long dirtySinceMs = 0L;
   private static boolean applying;
   private static String lastApplyNote = "ещё не применялось";
   private static int lastApplyFiles;
   private static long lastApplyMs = -1L;

   private AquaPackManager() {
   }

   public static synchronized void ensureInitialized() {
      if (!initialized) {
         initialized = true;

         try {
            TextureCatalog.load();
            AquaConfig var0 = AquaConfig.get();

            for (TextureCatalog.Category var2 : TextureCatalog.categories()) {
               if (var0.selection(var2.id()) == null) {
                  TextureVariant var3 = TextureCatalog.firstOf(var2.id());
                  if (var3 != null) {
                     var0.select(var2.id(), var3.id());
                  }
               }
            }

            resources = new AquaPackResources(AquaPackResources.createLocation("0_aquavisuals", "AquaVisuals (internal)"));
            resources.setFiles(buildFiles());
         } catch (Throwable var4) {
            resources = null;
            System.err.println("[AquaVisuals] Initialisation failed, textures stay vanilla: " + var4);
         }
      }
   }

   public static void register() {
      ensureInitialized();
   }

   public static synchronized AquaPackResources virtualPack() {
      ensureInitialized();
      return resources;
   }

   public static void onPackInjected() {
      packActive = true;
   }

   public static boolean isPackActive() {
      return packActive;
   }

   public static void markDirty() {
      dirtySinceMs = System.currentTimeMillis();
   }

   public static List<String> describe(String var0) {
      ArrayList var1 = new ArrayList();
      AquaConfig var2 = AquaConfig.get();
      String var3 = var2.selection(var0);
      if (var3 != null && !var2.isVanilla(var0)) {
         TextureVariant var4 = TextureCatalog.find(var0, var3);
         if (var4 == null) {
            var1.add(var0 + ": набор не найден в каталоге (" + var3 + ")");
            return var1;
         } else {
            var1.add(var0 + ": " + var4.nameRu() + " -> " + var4.overrides().size() + " файлов");

            for (Entry var6 : var4.overrides().entrySet()) {
               byte[] var7 = readModResource((String)var6.getValue());
               String var8 = var7 == null ? "НЕТ ФАЙЛА" : var7.length + " байт";
               var1.add("  " + (String)var6.getKey() + " <- " + var8);
            }

            return var1;
         }
      } else {
         var1.add(var0 + ": ваниль (ничего не подменяется)");
         return var1;
      }
   }

   public static int virtualFileCount() {
      ensureInitialized();
      return resources == null ? -1 : resources.fileCount();
   }

   public static boolean isDirty() {
      return dirtySinceMs != 0L;
   }

   public static void tick() {
   }

   public static String lastApplyNote() {
      return lastApplyNote;
   }

   public static int lastApplyFiles() {
      return lastApplyFiles;
   }

   public static long lastApplyMs() {
      return lastApplyMs;
   }

   public static void applyNow() {
      ensureInitialized();
      if (resources == null) {
         lastApplyNote = "виртуальный пак не создан (см. лог)";
      } else if (applying) {
         lastApplyNote = "уже применяется";
      } else {
         applying = true;
         long var0 = System.currentTimeMillis();

         try {
            Map var2 = buildFiles();
            resources.setFiles(var2);
            dirtySinceMs = 0L;
            class_310.method_1551().method_1521();
            AquaConfig.get().markApplied();
            AquaConfig.get().save();
            lastApplyFiles = var2.size();
            lastApplyMs = System.currentTimeMillis() - var0;
            lastApplyNote = "применено: " + lastApplyFiles + " файлов за " + lastApplyMs + " мс";
            System.out.println("[AquaVisuals] " + lastApplyNote);
         } catch (Throwable var6) {
            lastApplyMs = System.currentTimeMillis() - var0;
            lastApplyNote = "ошибка: " + var6;
            System.err.println("[AquaVisuals] Resource reload failed: " + var6);
            var6.printStackTrace();
         } finally {
            applying = false;
         }
      }
   }

   private static Map<class_2960, byte[]> buildFiles() {
      LinkedHashMap var0 = new LinkedHashMap();
      AquaConfig var1 = AquaConfig.get();

      for (Entry var3 : var1.selections.entrySet()) {
         String var4 = (String)var3.getKey();
         if (isCategoryEnabled(var1, var4) && !var1.isVanilla(var4)) {
            TextureVariant var5 = TextureCatalog.find(var4, (String)var3.getValue());
            if (var5 != null) {
               for (Entry var7 : var5.overrides().entrySet()) {
                  byte[] var8 = readModResource((String)var7.getValue());
                  if (var8 != null) {
                     class_2960 var9 = AquaIds.of("minecraft", (String)var7.getKey());
                     if (var9 != null) {
                        var0.put(var9, var8);
                     }
                  }
               }
            }
         }
      }

      applyVisualTweaks(var0, var1);

      for (String var11 : ANIMATED_TEXTURES) {
         class_2960 var12 = AquaIds.of("minecraft", var11);
         if (var12 != null && var0.containsKey(var12)) {
            byte[] var13 = (byte[])var0.get(var12);
            class_2960 var14 = AquaIds.of("minecraft", var11 + ".mcmeta");
            if (var13 != null && var14 != null && isAnimatedPng(var13) && !var0.containsKey(var14)) {
               var0.put(var14, VANILLA_ANIM_MCMETA);
            }
         }
      }

      return var0;
   }

   private static boolean isAnimatedPng(byte[] var0) {
      if (var0.length < 24) {
         return false;
      } else if ((var0[0] & 255) == 137 && var0[1] == 80 && var0[2] == 78 && var0[3] == 71) {
         int var1 = (var0[16] & 255) << 24 | (var0[17] & 255) << 16 | (var0[18] & 255) << 8 | var0[19] & 255;
         int var2 = (var0[20] & 255) << 24 | (var0[21] & 255) << 16 | (var0[22] & 255) << 8 | var0[23] & 255;
         return var2 > var1;
      } else {
         return false;
      }
   }

   private static void applyVisualTweaks(Map var0, AquaConfig var1) {
      try {
         if (var1.customCrosshairEnabled) {
            byte[] var2 = VisualTweaks.crosshairPng(var1.crosshairGrid);
            class_2960 var3 = AquaIds.of("minecraft", "textures/gui/sprites/hud/crosshair.png");
            if (var2 != null && var3 != null) {
               var0.put(var3, var2);
            }
         }

         if (var1.fireColor >= 0) {
            String[] var11 = new String[]{
               "textures/block/fire_0.png", "textures/block/fire_1.png", "textures/block/soul_fire_0.png", "textures/block/soul_fire_1.png"
            };

            for (String var6 : var11) {
               class_2960 var7 = AquaIds.of("minecraft", var6);
               if (var7 != null) {
                  byte[] var8 = (byte[])var0.get(var7);
                  if (var8 == null) {
                     var8 = VisualTweaks.readCurrent(var6);
                  }

                  byte[] var9 = VisualTweaks.tintAll(var8, var1.fireColor);
                  if (var9 != null) {
                     var0.put(var7, var9);
                  }
               }
            }
         }
      } catch (Throwable var10) {
         System.err.println("[AquaVisuals] Visual tweaks skipped: " + var10);
      }
   }

   private static boolean isCategoryEnabled(AquaConfig var0, String var1) {
      if (ITEM_CATEGORIES.contains(var1)) {
         return var0.applyToItems;
      } else if (BLOCK_CATEGORIES.contains(var1)) {
         return var0.applyToBlocks;
      } else if (HUD_CATEGORIES.contains(var1)) {
         return var0.applyToHud;
      } else {
         return "gui".equals(var1) ? var0.applyToGui : true;
      }
   }

   private static byte[] readModResource(String var0) {
      String var1 = "/assets/aquavisuals/" + var0;

      try {
         byte[] var2;
         try (InputStream var3 = AquaPackManager.class.getResourceAsStream(var1)) {
            if (var3 == null) {
               return null;
            }

            var2 = var3.readAllBytes();
         }

         return var2;
      } catch (IOException var8) {
         return null;
      }
   }

   public static int packedFileCount() {
      return resources == null ? 0 : resources.size();
   }

   public static class_3264 packType() {
      return class_3264.field_14188;
   }

   public static class_7699 featureFlags() {
      return class_7699.method_45397();
   }
}
