package dev.aquavisuals.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aquavisuals.util.AquaIds;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_2960;

public final class TextureCatalog {
   private static final List<TextureCatalog.Category> CATEGORY_ORDER = List.of(
      new TextureCatalog.Category("obsidian", "Обсидиан", "Obsidian", "▣"),
      new TextureCatalog.Category("glowstone", "Светокамень", "Glowstone", "✸"),
      new TextureCatalog.Category("respawn_anchor", "Якорь Возрождения", "Respawn Anchor", "⚓"),
      new TextureCatalog.Category("totem", "Тотем Бессмертия", "Totem of Undying", "✚"),
      new TextureCatalog.Category("end_crystal", "Эндер Кристалл", "End Crystal", "◇"),
      new TextureCatalog.Category("netherite_sword", "Незеритовый Меч", "Netherite Sword", "†"),
      new TextureCatalog.Category("netherite_axe", "Незеритовый Топор", "Netherite Axe", "⚒"),
      new TextureCatalog.Category("netherite_pickaxe", "Незеритовая Кирка", "Netherite Pickaxe", "⛏"),
      new TextureCatalog.Category("mace", "Булава", "Mace", "✹"),
      new TextureCatalog.Category("netherite_spear", "Копьё", "Netherite Spear", "↗"),
      new TextureCatalog.Category("ender_pearl", "Эндер Жемчуг", "Ender Pearl", "◉"),
      new TextureCatalog.Category("shield", "Щит", "Shield", "⬟"),
      new TextureCatalog.Category("hotbar", "Хотбар", "Hotbar", "▬"),
      new TextureCatalog.Category("crosshair", "Прицел", "Crosshair", "✛"),
      new TextureCatalog.Category("fire", "Огонь", "Fire", "▲"),
      new TextureCatalog.Category("gui", "GUI Инвентаря", "Inventory GUI", "▤"),
      new TextureCatalog.Category("sky", "Небо", "Sky", "☄")
   );
   private static final Map<String, List<TextureVariant>> BY_CATEGORY = new LinkedHashMap<>();
   private static final Map<String, TextureVariant> BY_KEY = new LinkedHashMap<>();
   private static boolean loaded;

   private TextureCatalog() {
   }

   public static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            label123: {
               try (InputStream var0 = TextureCatalog.class.getResourceAsStream("/assets/aquavisuals/catalog.json")) {
                  if (var0 != null) {
                     JsonArray var1 = JsonParser.parseReader(new InputStreamReader(var0, StandardCharsets.UTF_8)).getAsJsonArray();
                     Iterator var2 = var1.iterator();

                     while (true) {
                        if (!var2.hasNext()) {
                           break label123;
                        }

                        JsonElement var3 = (JsonElement)var2.next();
                        JsonObject var4 = var3.getAsJsonObject();
                        LinkedHashMap var5 = new LinkedHashMap();
                        JsonObject var6 = var4.getAsJsonObject("overrides");
                        if (var6 != null) {
                           for (Entry var8 : var6.entrySet()) {
                              var5.put((String)var8.getKey(), ((JsonElement)var8.getValue()).getAsString());
                           }
                        }

                        TextureVariant var14 = new TextureVariant(
                           var4.get("id").getAsString(),
                           var4.get("category").getAsString(),
                           var4.has("nameRu") ? var4.get("nameRu").getAsString() : var4.get("id").getAsString(),
                           var4.has("nameEn") ? var4.get("nameEn").getAsString() : var4.get("id").getAsString(),
                           var4.has("badge") ? var4.get("badge").getAsString() : "",
                           var4.has("style") ? var4.get("style").getAsString() : "item",
                           var4.has("preview") ? var4.get("preview").getAsString() : "",
                           var5,
                           var4.has("skyTexture") && !var4.get("skyTexture").isJsonNull() ? var4.get("skyTexture").getAsString() : null,
                           var4.has("main") && !var4.get("main").isJsonNull() ? var4.get("main").getAsString() : null,
                           readSize(var4),
                           readFaces(var4)
                        );
                        BY_CATEGORY.computeIfAbsent(var14.category(), var0x -> new ArrayList<>()).add(var14);
                        BY_KEY.put(var14.category() + "/" + var14.id(), var14);
                     }
                  }
               }

               return;
            }
         } catch (Exception var11) {
            System.err.println("[AquaVisuals] Failed to load texture catalog: " + var11);
         }

         for (TextureCatalog.Category var13 : CATEGORY_ORDER) {
            BY_CATEGORY.putIfAbsent(var13.id(), new ArrayList<>());
         }
      }
   }

   public static List<TextureCatalog.Category> categories() {
      return CATEGORY_ORDER;
   }

   public static List<TextureVariant> variants(String var0) {
      load();
      return BY_CATEGORY.getOrDefault(var0, List.of());
   }

   public static TextureVariant find(String var0, String var1) {
      load();
      return BY_KEY.get(var0 + "/" + var1);
   }

   public static TextureVariant firstOf(String var0) {
      List var1 = variants(var0);
      return var1.isEmpty() ? null : (TextureVariant)var1.get(0);
   }

   public static int totalVariants() {
      load();
      int var0 = 0;

      for (List var2 : BY_CATEGORY.values()) {
         var0 += var2.size();
      }

      return var0;
   }

   private static int[] readSize(JsonObject var0) {
      if (var0.has("mainSize") && !var0.get("mainSize").isJsonNull()) {
         try {
            JsonArray var1 = var0.getAsJsonArray("mainSize");
            return var1.size() < 2 ? null : new int[]{var1.get(0).getAsInt(), var1.get(1).getAsInt()};
         } catch (Exception var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static List<TextureVariant.FaceTexture> readFaces(JsonObject var0) {
      if (var0.has("faces") && var0.get("faces").isJsonArray()) {
         try {
            JsonArray var1 = var0.getAsJsonArray("faces");
            ArrayList var2 = new ArrayList();

            for (JsonElement var4 : var1) {
               JsonObject var5 = var4.getAsJsonObject();
               var2.add(
                  new TextureVariant.FaceTexture(
                     var5.get("p").getAsString(),
                     var5.has("u") ? var5.get("u").getAsFloat() : 0.0F,
                     var5.has("v") ? var5.get("v").getAsFloat() : 0.0F,
                     var5.has("w") ? var5.get("w").getAsFloat() : 16.0F,
                     var5.has("h") ? var5.get("h").getAsFloat() : 16.0F,
                     var5.has("tw") ? var5.get("tw").getAsInt() : 16,
                     var5.has("th") ? var5.get("th").getAsInt() : 16
                  )
               );
            }

            return var2;
         } catch (Exception var6) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static class_2960 previewId(TextureVariant var0) {
      return var0 != null && var0.preview() != null && !var0.preview().isEmpty() ? AquaIds.mod(var0.preview()) : AquaIds.MISSING;
   }

   public static class_2960 skyId(TextureVariant var0) {
      return var0 != null && var0.skyTexture() != null && !var0.skyTexture().isEmpty() ? AquaIds.mod(var0.skyTexture()) : AquaIds.MISSING;
   }

   public static List<TextureVariant> allVariants() {
      load();
      ArrayList var0 = new ArrayList();

      for (TextureCatalog.Category var2 : CATEGORY_ORDER) {
         var0.addAll(variants(var2.id()));
      }

      return Collections.unmodifiableList(var0);
   }

   public record Category(String id, String nameRu, String nameEn, String icon) {
   }
}
