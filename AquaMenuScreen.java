package dev.aquavisuals.gui;

import dev.aquavisuals.catalog.TextureCatalog;
import dev.aquavisuals.catalog.TextureVariant;
import dev.aquavisuals.config.AquaConfig;
import dev.aquavisuals.effect.DeathFxManager;
import dev.aquavisuals.gui.ui.Glyphs;
import dev.aquavisuals.gui.ui.Ui;
import dev.aquavisuals.pack.AquaPackManager;
import dev.aquavisuals.render.CrystalTint;
import dev.aquavisuals.util.Diagnostics;
import dev.aquavisuals.visual.VisualTweaks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11909;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_437;
import net.minecraft.class_746;

public class AquaMenuScreen extends class_437 {
   private static final String[] NAV = new String[]{
      "Текстуры", "Кристалл", "Прицел", "Огонь", "Убийство", "Тотем", "Руки", "Хитбокс", "Обводка", "Мир", "Статус"
   };
   private static final String[] NAV_ICON = new String[]{
      "textures", "crystal", "crosshair", "fire", "kill", "totem", "hands", "hitbox", "outline", "world", "status"
   };
   private static final String[] NAV_HINT = new String[]{
      "наборы текстур, превью и применение",
      "скорость вращения и цвет ядра",
      "своя сетка 16×16",
      "цвет огня и его место на экране",
      "эффект при убийстве",
      "размер тотема в руке и при сбитии",
      "размер и положение рук",
      "цвет ванильных хитбоксов (F3+B)",
      "цвет и толщина обводки блока",
      "небо и области применения текстур",
      "какие хуки реально загрузились"
   };
   private static final String[] FX_TYPES = new String[]{"beam", "angel", "explosion", "hologram"};
   private static final String[] FX_LABELS = new String[]{"Луч", "Ангел", "Взрыв", "Голограмма"};
   private static final int ROW_H = 24;
   private static final int ROW_GAP = 6;
   private static final int CELL_W = 74;
   private static final int CELL_H = 88;
   private final class_437 parent;
   private final List<AquaMenuScreen.Item> items = new ArrayList<>();
   private final List<AquaMenuScreen.Label> labels = new ArrayList<>();
   private final List<Runnable> refreshers = new ArrayList<>();
   private final List<class_339> footer = new ArrayList<>();
   private final int[] sectionH = new int[NAV.length];
   private final TexturePreview texturePreview = new TexturePreview();
   private int nav;
   private int pad;
   private int headerH;
   private int footerH;
   private int railX;
   private int railY;
   private int railW;
   private int railItemH;
   private int railGap = 4;
   private int contentX;
   private int contentY;
   private int contentW;
   private int contentH;
   private int rowX;
   private int rowW;
   private int previewX;
   private int previewY;
   private int previewW;
   private int previewH;
   private boolean hasPreview;
   private float scroll;
   private float scrollMax;
   private long lastSaveAt;
   private boolean savePending;
   private long openedAt = System.currentTimeMillis();
   private static double renderMs;
   private static boolean renderWarned;
   private String category = "obsidian";
   private float gridScroll;
   private float gridMax;
   private TextureVariant hovered;
   private boolean draggingPreview;
   private boolean crystalSectionBuilt;
   private int buildSection;
   private int cy;
   private int chipsTop;
   private int gridTop;
   private static final int CHIP_H = 20;
   private final List<int[]> presetSwatches = new ArrayList<>();
   private int statusTop;
   private int statusCostY;
   private static Map<String, Boolean> statusCache;
   private static String cachedVersion;

   public AquaMenuScreen(class_437 var1) {
      super(class_2561.method_43470("AquaVisuals"));
      this.parent = var1;
   }

   protected void method_25426() {
      this.openedAt = System.currentTimeMillis();
      TextureCatalog.load();
      statusCache = null;
      this.layout();
      this.build();
      CrystalPreviewRenderer.reloadTexture();
   }

   public boolean method_25421() {
      return true;
   }

   public void method_25419() {
      try {
         if (this.savePending) {
            this.flushSave();
         }

         AquaConfig.get().save();
      } catch (Throwable var2) {
      }

      class_310.method_1551().method_1507(this.parent);
   }

   private void layout() {
      this.pad = this.field_22789 < 700 ? 8 : 12;
      this.headerH = 42;
      this.footerH = 32;
      boolean var1 = this.field_22789 >= 780;
      this.hasPreview = var1;
      this.railW = this.field_22789 < 620 ? 54 : (this.field_22789 < 900 ? 66 : 78);
      this.previewW = var1 ? Math.max(200, Math.min(300, this.field_22789 / 4)) : 0;
      this.railX = this.pad;
      this.railY = this.headerH + 8;
      this.contentX = this.railX + this.railW + 10;
      this.contentY = this.railY;
      this.contentH = this.field_22790 - this.footerH - 8 - this.contentY;
      int var2 = this.field_22789 - this.pad;
      this.previewX = var2 - this.previewW;
      this.previewY = this.railY;
      this.previewH = this.contentH;
      this.contentW = (var1 ? this.previewX - 10 : var2) - this.contentX;
      this.rowX = this.contentX + 14;
      this.rowW = this.contentW - 28 - 6;
      int var3 = NAV.length;
      int var4 = this.contentH;
      this.railItemH = Math.max(24, Math.min(52, (var4 - (var3 - 1) * this.railGap) / var3));
   }

   private int viewBottom() {
      return this.contentY + this.contentH - 6;
   }

   private int viewTop() {
      return this.contentY + 34;
   }

   private int viewHeight() {
      return Math.max(0, this.viewBottom() - this.viewTop());
   }

   private void build() {
      this.method_37067();
      this.items.clear();
      this.labels.clear();
      this.refreshers.clear();
      this.presetSwatches.clear();
      this.scroll = 0.0F;
      AquaConfig var1 = AquaConfig.get();

      for (int var2 = 0; var2 < NAV.length; var2++) {
         this.buildSection = var2;
         this.cy = 0;
         switch (var2) {
            case 0:
               this.texturesSection();
               break;
            case 1:
               this.crystalSection(var1);
               break;
            case 2:
               this.crosshairSection(var1);
               break;
            case 3:
               this.fireSection(var1);
               break;
            case 4:
               this.killSection(var1);
               break;
            case 5:
               this.totemSection(var1);
               break;
            case 6:
               this.handsSection(var1);
               break;
            case 7:
               this.hitboxSection(var1);
               break;
            case 8:
               this.outlineSection(var1);
               break;
            case 9:
               this.worldSection(var1);
               break;
            default:
               this.statusSection();
         }

         this.sectionH[var2] = this.cy;
      }

      int var4 = this.field_22790 - this.footerH + 4;
      int var3 = Math.min(118, Math.max(74, this.field_22789 / 9));
      this.footer.clear();
      this.footer.add((class_339)this.method_25429(new Ui.Button(this.field_22789 - this.pad - var3, var4, var3, 22, "Готово", true, this::method_25419)));
      this.footer.add((class_339)this.method_25429(new Ui.Button(this.field_22789 - this.pad - var3 * 2 - 6, var4, var3, 22, "Применить", false, () -> {
         AquaConfig.get().save();
         AquaPackManager.applyNow();
         CrystalTint.invalidate();
         CrystalPreviewRenderer.reloadTexture();
         TextureCatalog.load();
         this.refreshAll();
      })));
      this.footer.add((class_339)this.method_25429(new Ui.Button(this.field_22789 - this.pad - var3 * 3 - 12, var4, var3, 22, "Вернуть", false, () -> {
         AquaConfig var1x = AquaConfig.get();
         var1x.selections.clear();
         var1x.selections.putAll(var1x.applied);
         var1x.vanillaCategories.clear();

         for (Entry var3x : var1x.appliedVanilla.entrySet()) {
            if (Boolean.TRUE.equals(var3x.getValue())) {
               var1x.vanillaCategories.add((String)var3x.getKey());
            }
         }

         var1x.save();
         AquaPackManager.markDirty();
         this.build();
      })));
      this.applySectionState();
   }

   private void applySectionState() {
      int var1 = this.sectionH[Math.max(0, Math.min(NAV.length - 1, this.nav))];
      this.scrollMax = Math.max(0.0F, (float)(var1 - this.viewHeight()));
      this.scroll = Math.max(0.0F, Math.min(this.scroll, this.scrollMax));

      for (AquaMenuScreen.Item var3 : this.items) {
         boolean var4 = var3.section == this.nav;
         var3.widget.field_22764 = var4;
         var3.widget.field_22763 = var4;
         if (var4) {
            var3.widget.method_46419(this.viewTop() + var3.baseY - Math.round(this.scroll));
         }
      }

      for (Runnable var7 : this.refreshers) {
         try {
            var7.run();
         } catch (Throwable var5) {
         }
      }
   }

   private void requestSave() {
      this.savePending = true;
      long var1 = System.currentTimeMillis();
      if (var1 - this.lastSaveAt > 400L) {
         this.flushSave();
      }
   }

   private void flushSave() {
      this.savePending = false;
      this.lastSaveAt = System.currentTimeMillis();

      try {
         AquaConfig.get().save();
      } catch (Throwable var2) {
      }
   }

   private void refreshAll() {
      for (Runnable var2 : this.refreshers) {
         try {
            var2.run();
         } catch (Throwable var4) {
         }
      }
   }

   private <T extends class_339> T reg(T var1, int var2) {
      this.items.add(new AquaMenuScreen.Item(var1, this.buildSection, var2));
      this.method_25429(var1);
      return (T)var1;
   }

   private void head(String var1) {
      this.labels.add(new AquaMenuScreen.Label(var1, this.buildSection, this.cy, -10260086));
      this.cy += 18;
   }

   private void note(String var1) {
      this.labels.add(new AquaMenuScreen.Label("· " + var1, this.buildSection, this.cy, -6641733));
      this.cy += 15;
   }

   private void gap(int var1) {
      this.cy += var1;
   }

   private void sliderW(String var1, double var2, double var4, double var6, String var8, DoubleConsumer var9, int var10, int var11) {
      this.reg(new Ui.Slider(var11, this.viewTop() + this.cy, var10, 24, var1, var2, var4, var6, var1x -> String.format(var8, var1x), var2x -> {
         var9.accept(var2x);
         this.requestSave();
      }), this.cy);
      this.cy += 30;
   }

   private void slider(String var1, double var2, double var4, double var6, String var8, DoubleConsumer var9) {
      this.sliderW(var1, var2, var4, var6, var8, var9, this.rowW, this.rowX);
   }

   private void slider2(
      String var1,
      double var2,
      double var4,
      double var6,
      String var8,
      DoubleConsumer var9,
      String var10,
      double var11,
      double var13,
      double var15,
      String var17,
      DoubleConsumer var18
   ) {
      int var19 = (this.rowW - 6) / 2;
      this.reg(new Ui.Slider(this.rowX, this.viewTop() + this.cy, var19, 24, var1, var2, var4, var6, var1x -> String.format(var8, var1x), var2x -> {
         var9.accept(var2x);
         this.requestSave();
      }), this.cy);
      this.reg(
         new Ui.Slider(this.rowX + var19 + 6, this.viewTop() + this.cy, var19, 24, var10, var11, var13, var15, var1x -> String.format(var17, var1x), var2x -> {
            var18.accept(var2x);
            this.requestSave();
         }), this.cy
      );
      this.cy += 30;
   }

   private void toggle(String var1, BooleanSupplier var2, Consumer<Boolean> var3) {
      this.reg(new Ui.Switch(this.rowX, this.viewTop() + this.cy, this.rowW, 24, var1, var2, var2x -> {
         var3.accept(var2x);
         this.requestSave();
         this.refreshAll();
      }), this.cy);
      this.cy += 30;
   }

   private void color(String var1, IntSupplier var2, IntConsumer var3, String var4) {
      this.reg(
         new Ui.ColorChip(
            this.rowX,
            this.viewTop() + this.cy,
            this.rowW,
            24,
            var1,
            var2,
            () -> class_310.method_1551().method_1507(new ColorPickerScreen(this, var4, var2.getAsInt(), var2xx -> {
               var3.accept(var2xx);
               AquaConfig.get().save();
               this.refreshAll();
            }))
         ),
         this.cy
      );
      this.cy += 30;
   }

   private void segmented(String[] var1, IntSupplier var2, IntConsumer var3) {
      int var4 = var1.length;
      byte var5 = 5;
      int var6 = (this.rowW - (var4 - 1) * var5) / var4;
      ArrayList var7 = new ArrayList();

      for (int var8 = 0; var8 < var4; var8++) {
         int var9 = var8;
         Ui.Button var10 = new Ui.Button(this.rowX + var8 * (var6 + var5), this.viewTop() + this.cy, var6, 24, var1[var8], var2.getAsInt() == var8, () -> {
            var3.accept(var9);

            for (int var4x = 0; var4x < var7.size(); var4x++) {
               ((Ui.Button)var7.get(var4x)).setAccent(var4x == var9);
            }

            AquaConfig.get().save();
            this.refreshAll();
         });
         var7.add(var10);
         this.reg(var10, this.cy);
      }

      this.refreshers.add(() -> {
         int var2x = var2.getAsInt();

         for (int var3x = 0; var3x < var7.size(); var3x++) {
            ((Ui.Button)var7.get(var3x)).setAccent(var3x == var2x);
         }
      });
      this.cy += 30;
   }

   private void action(String var1, Runnable var2, boolean var3) {
      this.reg(new Ui.Button(this.rowX, this.viewTop() + this.cy, this.rowW, 24, var1, var3, var2), this.cy);
      this.cy += 30;
   }

   private void action2(String var1, Runnable var2, String var3, Runnable var4) {
      int var5 = (this.rowW - 6) / 2;
      this.reg(new Ui.Button(this.rowX, this.viewTop() + this.cy, var5, 24, var1, false, var2), this.cy);
      this.reg(new Ui.Button(this.rowX + var5 + 6, this.viewTop() + this.cy, var5, 24, var3, false, var4), this.cy);
      this.cy += 30;
   }

   private void texturesSection() {
      this.head("КАТЕГОРИЯ");
      int var1 = this.viewTop() + this.cy;
      int var2 = this.drawChipRowsHeight();
      this.chipsTop = var1;
      this.cy += var2 + 6;
      this.head("ВАРИАНТ");
      this.gridTop = this.viewTop() + this.cy;
      int var3 = (this.variantCount() + this.columns() - 1) / this.columns();
      this.cy += var3 * 94 + 4;
      this.note("Колесо мыши — прокрутка. Клик по варианту выбирает его, «Применить» ставит пак.");
      this.gap(4);
   }

   private int variantCount() {
      try {
         return TextureCatalog.variants(this.category).size() + 1;
      } catch (Throwable var2) {
         return 1;
      }
   }

   private int columns() {
      return Math.max(1, this.rowW / 80);
   }

   private List<int[]> chipLayout() {
      ArrayList var1 = new ArrayList();
      List var2 = TextureCatalog.categories();
      int var3 = 0;
      int var4 = this.chipsTop;

      for (int var5 = 0; var5 < var2.size(); var5++) {
         int var6 = 26 + Ui.textWidth(((TextureCatalog.Category)var2.get(var5)).nameRu()) + 10;
         if (var3 > 0 && var3 + var6 > this.rowW) {
            var3 = 0;
            var4 += 25;
         }

         var1.add(new int[]{this.rowX + var3, var4, var6});
         var3 += var6 + 5;
      }

      return var1;
   }

   private int drawChipRowsHeight() {
      List var1 = this.chipLayout();
      if (var1.isEmpty()) {
         return 20;
      } else {
         int var2 = ((int[])var1.get(var1.size() - 1))[1];
         return var2 - this.chipsTop + 20;
      }
   }

   private void crystalSection(AquaConfig var1) {
      this.head("ВРАЩЕНИЕ");
      this.slider("Скорость", var1.crystalSpin * 100.0, 0.0, 4000.0, "%.0f%%", var1x -> var1.crystalSpin = (float)(var1x / 100.0));
      this.action2("Вернуть 100%", () -> {
         var1.crystalSpin = 1.0F;
         this.refreshAll();
      }, "Заморозить (0%)", () -> {
         var1.crystalSpin = 0.0F;
         this.refreshAll();
      });
      this.note("0% — кристалл полностью стоит, 100% — ванильная скорость.");
      this.gap(4);
      this.head("ЦВЕТ ЯДРА");
      this.toggle("Свой цвет ядра", () -> var1.crystalCoreColor >= 0, var1x -> {
         var1.crystalCoreColor = var1x ? (var1.crystalCoreColor >= 0 ? var1.crystalCoreColor : 16733695) : -1;
         CrystalTint.invalidate();
      });
      this.color("Цвет ядра", () -> var1.crystalCoreColor < 0 ? 16733695 : var1.crystalCoreColor, var1x -> {
         var1.crystalCoreColor = var1x;
         CrystalTint.invalidate();
      }, "Цвет ядра");
      this.note("Применяется сразу, ресурспак не нужен.");
   }

   private void crosshairSection(AquaConfig var1) {
      this.head("ПРИЦЕЛ");
      this.action("Открыть редактор прицела", () -> {
         AquaConfig.get().save();
         class_310.method_1551().method_1507(new CrosshairEditorScreen(this));
      }, true);
      this.toggle("Мой прицел включён", () -> var1.customCrosshairEnabled, var1x -> var1.customCrosshairEnabled = var1x);
      this.action("Очистить и вернуть ванильный", () -> {
         var1.crosshairGrid = VisualTweaks.blankGrid();
         var1.customCrosshairEnabled = false;
         AquaPackManager.markDirty();
         this.build();
      }, false);
      this.note("Сетка 16×16, редактор открывается отдельным экраном.");
   }

   private void fireSection(AquaConfig var1) {
      this.head("ЦВЕТ ОГНЯ");
      this.toggle("Свой цвет огня", () -> var1.fireColor >= 0, var1x -> {
         var1.fireColor = var1x ? (var1.fireColor >= 0 ? var1.fireColor : 16754688) : -1;
         AquaPackManager.markDirty();
      });
      this.color("Цвет огня", () -> var1.fireColor < 0 ? 16754688 : var1.fireColor, var1x -> {
         var1.fireColor = var1x;
         AquaPackManager.markDirty();
      }, "Цвет огня");
      this.note("Это текстура: применяется по кнопке «Применить».");
      this.gap(4);
      this.head("ОГОНЬ НА ЭКРАНЕ (когда горишь)");
      this.slider2(
         "Смещение X",
         var1.fireScreenX,
         -2.0,
         2.0,
         "%+.2f",
         var1x -> var1.fireScreenX = (float)var1x,
         "Смещение Y",
         var1.fireScreenY,
         -2.0,
         2.0,
         "%+.2f",
         var1x -> var1.fireScreenY = (float)var1x
      );
      this.action("Сбросить положение", () -> {
         var1.fireScreenX = 0.0F;
         var1.fireScreenY = 0.0F;
         this.refreshAll();
      }, false);
   }

   private void killSection(AquaConfig var1) {
      this.head("ТИП ЭФФЕКТА");
      this.segmented(FX_LABELS, () -> indexOf(FX_TYPES, var1.deathFx), var1x -> var1.deathFx = FX_TYPES[var1x]);
      this.toggle("Эффект включён", () -> var1.deathFxEnabled, var1x -> var1.deathFxEnabled = var1x);
      this.toggle("Голограмма с ником", () -> var1.hologramEnabled, var1x -> var1.hologramEnabled = var1x);
      this.head("ЦВЕТ");
      this.color("Цвет эффекта", () -> var1.deathFxColor, var1x -> var1.deathFxColor = var1x, "Цвет эффекта");
      this.head("ПАРАМЕТРЫ");
      this.slider2(
         "Интенсивность",
         var1.deathFxIntensity,
         0.2,
         2.0,
         "%.2f",
         var1x -> var1.deathFxIntensity = (float)var1x,
         "Скорость",
         var1.deathFxSpeed,
         0.2,
         3.0,
         "%.2f",
         var1x -> var1.deathFxSpeed = (float)var1x
      );
      this.slider2(
         "Размер",
         var1.deathFxScale,
         0.5,
         2.0,
         "%.2f",
         var1x -> var1.deathFxScale = (float)var1x,
         "Высота",
         var1.deathFxHeight,
         0.2,
         3.0,
         "%.2f",
         var1x -> var1.deathFxHeight = (float)var1x
      );
      this.action("Проверить эффект (закроет меню)", this::testEffect, true);
   }

   private void totemSection(AquaConfig var1) {
      this.head("РАЗМЕР ТОТЕМА");
      this.slider("Тотем при сбитии", var1.totemPopScale, 0.3, 3.0, "%.2fx", var1x -> var1.totemPopScale = (float)var1x);
      this.slider("Тотем во 2-й руке", var1.totemOffhandScale, 0.3, 2.0, "%.2fx", var1x -> var1.totemOffhandScale = (float)var1x);
      this.action2("Вернуть 1.00x", () -> {
         var1.totemPopScale = 1.0F;
         var1.totemOffhandScale = 1.0F;
         this.refreshAll();
      }, "Максимум", () -> {
         var1.totemPopScale = 3.0F;
         var1.totemOffhandScale = 2.0F;
         this.refreshAll();
      });
      this.head("КАК ПРОВЕРИТЬ");
      this.note("Возьми тотем во вторую руку — размер меняется сразу.");
      this.note("Сбитие: дай себя ударить с тотемом в любой руке.");
      this.note("Если не меняется — секция «Статус», там видно, встал ли хук.");
   }

   private void handsSection(AquaConfig var1) {
      this.head("РАЗМЕР");
      this.slider2(
         "Правая рука",
         var1.mainHandScale,
         0.4,
         2.0,
         "%.2fx",
         var1x -> var1.mainHandScale = (float)var1x,
         "Левая рука",
         var1.offHandScale,
         0.4,
         2.0,
         "%.2fx",
         var1x -> var1.offHandScale = (float)var1x
      );
      this.head("ПОЛОЖЕНИЕ — ПРАВАЯ");
      this.slider2(
         "X",
         var1.mainHandX,
         -1.0,
         1.0,
         "%+.2f",
         var1x -> var1.mainHandX = (float)var1x,
         "Y",
         var1.mainHandY,
         -1.0,
         1.0,
         "%+.2f",
         var1x -> var1.mainHandY = (float)var1x
      );
      this.slider("Z", var1.mainHandZ, -1.0, 1.0, "%+.2f", var1x -> var1.mainHandZ = (float)var1x);
      this.head("ПОЛОЖЕНИЕ — ЛЕВАЯ");
      this.slider2(
         "X",
         var1.offHandX,
         -1.0,
         1.0,
         "%+.2f",
         var1x -> var1.offHandX = (float)var1x,
         "Y",
         var1.offHandY,
         -1.0,
         1.0,
         "%+.2f",
         var1x -> var1.offHandY = (float)var1x
      );
      this.slider("Z", var1.offHandZ, -1.0, 1.0, "%+.2f", var1x -> var1.offHandZ = (float)var1x);
      this.action("Сбросить руки", () -> {
         var1.mainHandScale = 1.0F;
         var1.offHandScale = 1.0F;
         var1.mainHandX = var1.mainHandY = var1.mainHandZ = 0.0F;
         var1.offHandX = var1.offHandY = var1.offHandZ = 0.0F;
         this.refreshAll();
      }, false);
   }

   private void hitboxSection(AquaConfig var1) {
      this.head("ХИТБОКСЫ");
      this.note("Красятся ванильные боксы, включаются в игре через F3 + B.");
      this.head("ЦВЕТ");
      this.color("Цвет хитбокса", () -> var1.hitboxColor, var1x -> var1.hitboxColor = var1x, "Цвет хитбокса");
      this.gap(2);
      this.head("БЫСТРЫЕ ЦВЕТА");
      this.colorPresets(var1x -> var1.hitboxColor = var1x);
   }

   private void outlineSection(AquaConfig var1) {
      this.head("ОБВОДКА БЛОКА");
      this.toggle(
         "Своя обводка", () -> var1.outlineColor >= 0, var1x -> var1.outlineColor = var1x ? (var1.outlineColor >= 0 ? var1.outlineColor : 5017087) : -1
      );
      this.color("Цвет обводки", () -> var1.outlineColor < 0 ? 5017087 : var1.outlineColor, var1x -> var1.outlineColor = var1x, "Цвет обводки");
      this.slider("Толщина", var1.outlineWidth, 0.5, 8.0, "%.1f", var1x -> var1.outlineWidth = (float)var1x);
      this.head("БЫСТРЫЕ ЦВЕТА");
      this.colorPresets(var2 -> {
         var1.outlineColor = var2;
         this.refreshAll();
      });
   }

   private void colorPresets(IntConsumer var1) {
      int var2 = Ui.PRESETS.length;
      byte var3 = 6;
      int var4 = Math.min(26, (this.rowW - (var2 - 1) * var3) / var2);

      for (int var5 = 0; var5 < var2; var5++) {
         int var6 = Ui.PRESETS[var5] & 16777215;
         Ui.Button var7 = new Ui.Button(this.rowX + var5 * (var4 + var3), this.viewTop() + this.cy, var4, 22, "", false, () -> {
            var1.accept(var6);
            AquaConfig.get().save();
            this.refreshAll();
         });
         this.reg(var7, this.cy);
         this.presetSwatches.add(new int[]{var5, this.cy, var6});
      }

      this.cy += 28;
   }

   private void worldSection(AquaConfig var1) {
      this.head("МЕНЮ");
      this.slider("Прозрачность меню", var1.menuOpacity * 100.0, 25.0, 95.0, "%.0f%%", var1x -> var1.menuOpacity = (float)(var1x / 100.0));
      this.note("Меньше — сильнее видно мир за меню.");
      this.gap(4);
      this.head("ЧТО ПРИМЕНЯТЬ ИЗ ТЕКСТУР");
      this.toggle("Предметы", () -> var1.applyToItems, var1x -> var1.applyToItems = var1x);
      this.toggle("Блоки", () -> var1.applyToBlocks, var1x -> var1.applyToBlocks = var1x);
      this.toggle("HUD", () -> var1.applyToHud, var1x -> var1.applyToHud = var1x);
      this.toggle("GUI", () -> var1.applyToGui, var1x -> var1.applyToGui = var1x);
      this.gap(4);
      this.head("НЕБО");
      this.toggle("Своё небо", () -> var1.customSkyEnabled, var1x -> var1.customSkyEnabled = var1x);
      this.slider("Яркость неба", var1.skyBrightness, 0.2, 2.0, "%.2f", var1x -> var1.skyBrightness = (float)var1x);
      this.slider("Скорость прокрутки", var1.scrollSpeed, 0.2, 2.0, "%.2f", var1x -> var1.scrollSpeed = (float)var1x);
   }

   private void statusSection() {
      this.head("СОСТОЯНИЕ ХУКОВ");
      this.statusTop = this.viewTop() + this.cy;
      int var1 = hooks().size();
      this.cy += var1 * 18 + 6;
      this.statusCostY = this.statusTop + hooks().size() * 18 - Math.round(this.scroll);
      this.note("OK — хук стоит в игре, MISSING — не встал (напиши мне этот список).");
      this.note("Файл с тем же списком: config/aquavisuals-hooks.txt");
      this.gap(4);
      this.head("СБРОС");
      this.action("Вернуть все визуалы к ванильным", () -> {
         AquaConfig var1x = AquaConfig.get();
         var1x.totemPopScale = 1.0F;
         var1x.totemOffhandScale = 1.0F;
         var1x.mainHandScale = 1.0F;
         var1x.offHandScale = 1.0F;
         var1x.mainHandX = var1x.mainHandY = var1x.mainHandZ = 0.0F;
         var1x.offHandX = var1x.offHandY = var1x.offHandZ = 0.0F;
         var1x.crystalSpin = 1.0F;
         var1x.crystalCoreColor = -1;
         var1x.fireColor = -1;
         var1x.fireScreenX = 0.0F;
         var1x.fireScreenY = 0.0F;
         var1x.outlineColor = -1;
         var1x.outlineWidth = 1.0F;
         CrystalTint.invalidate();
         var1x.save();
         AquaPackManager.markDirty();
         this.build();
      }, false);
   }

   private int glass(int var1, float var2) {
      float var3 = 0.46F;

      try {
         var3 = AquaConfig.get().menuOpacity;
      } catch (Throwable var5) {
      }

      int var4 = Math.max(25, Math.min(255, Math.round(255.0F * var3 * var2)));
      return var4 << 24 | var1 & 16777215;
   }

   static Map<String, Boolean> hooks() {
      if (statusCache == null) {
         statusCache = Diagnostics.status();
      }

      return statusCache;
   }

   private void testEffect() {
      try {
         class_746 var1 = class_310.method_1551().field_1724;
         if (var1 == null) {
            return;
         }

         class_243 var2 = var1.method_73189().method_1031(0.0, var1.method_17682() * 0.5, 0.0);
         class_243 var3 = var1.method_5720();
         AquaConfig var4 = AquaConfig.get();
         DeathFxManager.spawn(
            var2.field_1352 + var3.field_1352 * 3.0,
            var2.field_1351 + var3.field_1351 * 3.0,
            var2.field_1350 + var3.field_1350 * 3.0,
            var4.deathFx,
            var4.deathFxColor,
            var4.deathFxIntensity,
            var4.hologramEnabled,
            var1.method_5477().getString()
         );
         var4.save();
         class_310.method_1551().method_1507(null);
      } catch (Throwable var5) {
      }
   }

   private static int indexOf(String[] var0, String var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2].equals(var1)) {
            return var2;
         }
      }

      return 0;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      float var5 = Math.min(1.0F, (float)(System.currentTimeMillis() - this.openedAt) / 220.0F);
      Ui.vGradient(var1, 0, 0, this.field_22789, this.field_22790, -1978985952, -1677392116);
      Ui.glow(var1, this.field_22789 * 0.5F - 260.0F, -60.0F, 520.0F, 120.0F, 60.0F, Ui.alpha(-11760129, 0.16F * var5), 3);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      try {
         this.renderSafe(var1, var2, var3, var4);
      } catch (Throwable var6) {
         System.err.println("[AquaVisuals] Menu render error: " + var6);
      }
   }

   private void renderSafe(class_332 var1, int var2, int var3, float var4) {
      long var5 = System.nanoTime();

      try {
         this.renderFrame(var1, var2, var3, var4);
      } finally {
         double var10 = (System.nanoTime() - var5) / 1000000.0;
         renderMs = renderMs <= 0.0 ? var10 : renderMs * 0.9 + var10 * 0.1;
         if (var10 > 14.0 && !renderWarned) {
            renderWarned = true;
            System.out.println("[AquaVisuals] menu frame cost " + String.format("%.1f", var10) + " ms (section " + NAV[this.nav] + ")");
         }
      }
   }

   private void renderFrame(class_332 var1, int var2, int var3, float var4) {
      if (this.savePending && System.currentTimeMillis() - this.lastSaveAt > 400L) {
         this.flushSave();
      }

      this.renderHeader(var1);
      this.renderRail(var1, var2, var3);
      this.renderContent(var1, var2, var3, var4);
      if (this.hasPreview) {
         this.renderPreviewPane(var1, var2, var3, var4);
      }

      this.renderChipLabels(var1);
      this.renderFooter(var1, var2, var3, var4);
   }

   private void renderHeader(class_332 var1) {
      var1.method_25294(0, 0, this.field_22789, this.headerH, this.glass(659223, 1.05F));
      Ui.hLine(var1, 0.0F, this.headerH, this.field_22789, -14602945);
      Ui.panel(var1, this.pad, 8.0F, 26.0F, 26.0F, 8.0F, -13934680, -14992018, Ui.alpha(-11760129, 0.8F));
      Ui.round(var1, this.pad + 1.0F, 9.0F, 24.0F, 8.0F, 6.0F, 587202559);
      this.drawIcon(var1, "crystal", this.pad + 3, 11, 20, true);
      Ui.text(var1, "AQUAVISUALS", this.pad + 34.0F, 9.0F, -1445638);
      Ui.text(var1, "PvP visuals", this.pad + 34.0F, 21.0F, -10260086);
      Map var2 = hooks();
      int var3 = 0;

      for (boolean var5 : var2.values()) {
         if (var5) {
            var3++;
         }
      }

      String var8 = "хуки " + var3 + "/" + var2.size();
      int var9 = var3 == var2.size() ? -13315175 : -495247;
      int var6 = Ui.textWidth(var8) + 16;
      int var7 = this.field_22789 - this.pad - var6 - (this.field_22789 > 560 ? 130 : 0);
      Ui.panel(var1, var7, 12.0F, var6, 16.0F, 8.0F, Ui.alpha(var9, 0.12F), Ui.alpha(var9, 0.08F), Ui.alpha(var9, 0.45F));
      Ui.circle(var1, var7 + 8.0F, 20.0F, 2.6F, var9);
      Ui.text(var1, var8, var7 + 13.0F, 16.0F, var9);
   }

   private void renderRail(class_332 var1, int var2, int var3) {
      int var4 = this.railX;
      int var5 = this.railY;
      int var6 = this.railW;
      int var7 = NAV.length * (this.railItemH + this.railGap) - this.railGap;
      Ui.panel(var1, var4, var5, var6, var7, 12.0F, -301066718, -301330149, -14602945);
      boolean var8 = this.railW >= 74;

      for (int var9 = 0; var9 < NAV.length; var9++) {
         int var10 = var5 + var9 * (this.railItemH + this.railGap);
         boolean var11 = var9 == this.nav;
         boolean var12 = var2 >= var4 && var2 < var4 + var6 && var3 >= var10 && var3 < var10 + this.railItemH;
         if (var11) {
            Ui.round(var1, var4 + 2.0F, var10 + 2.0F, var6 - 4.0F, this.railItemH - 4.0F, 9.0F, -15061944);
            Ui.round(var1, var4 + 2.0F, var10 + 6.0F, 2.5F, this.railItemH - 12.0F, 2.0F, -11760129);
         } else if (var12) {
            Ui.round(var1, var4 + 2.0F, var10 + 2.0F, var6 - 4.0F, this.railItemH - 4.0F, 9.0F, 1713385545);
         }

         int var13 = var8 ? 24 : 26;
         int var14 = var4 + (var6 - var13) / 2;
         int var15 = var8 ? var10 + 5 : var10 + (this.railItemH - var13) / 2;
         this.drawIcon(var1, NAV_ICON[var9], var14, var15, var13, var11 || var12);
         if (var8) {
            String var16 = NAV[var9];
            var16 = Ui.ellipsize(var16, var6 - 6);
            Ui.textCenter(var1, var16, var4 + var6 / 2.0F, var10 + this.railItemH - 12.0F, var11 ? -1445638 : -10260086);
         }
      }
   }

   private void renderContent(class_332 var1, int var2, int var3, float var4) {
      Ui.panel(
         var1,
         this.contentX,
         this.contentY,
         this.contentW,
         this.contentH,
         12.0F,
         this.glass(791325, 0.78F),
         this.glass(527894, 0.72F),
         this.glass(3096665, 0.5F)
      );
      Ui.text(var1, NAV[this.nav], this.contentX + 14.0F, this.contentY + 8.0F, -1445638);
      Ui.text(var1, NAV_HINT[this.nav], this.contentX + 14.0F + Ui.textWidth(NAV[this.nav]) + 10.0F, this.contentY + 9.0F, -10260086);
      Ui.hLine(var1, this.contentX + 10, this.contentY + 26, this.contentW - 20, 858734681);
      if (this.nav == 0) {
         this.renderTextures(var1, var2, var3);
      } else {
         if (this.nav == NAV.length - 1) {
            this.renderStatus(var1);
         }

         var1.method_44379(this.contentX + 1, this.contentY + 28, this.contentX + this.contentW - 1, this.viewBottom() + 2);

         for (AquaMenuScreen.Label var6 : this.labels) {
            if (var6.section == this.nav) {
               int var7 = this.viewTop() + var6.baseY - Math.round(this.scroll);
               if (var7 >= this.viewTop() - 16 && var7 <= this.viewBottom()) {
                  Ui.text(var1, var6.text, this.rowX, var7 + 1.0F, var6.color);
               }
            }
         }

         for (AquaMenuScreen.Item var10 : this.items) {
            if (var10.section == this.nav) {
               class_339 var11 = var10.widget;
               int var8 = var11.method_46427();
               if (var8 + var11.method_25364() >= this.viewTop() && var8 <= this.viewBottom()) {
                  var11.method_25394(var1, var2, var3, var4);
               }
            }
         }

         var1.method_44380();
         this.renderScrollbar(var1);
      }
   }

   private static String modVersion() {
      if (cachedVersion == null) {
         String var0 = "dev";

         try {
            var0 = FabricLoader.getInstance().getModContainer("aquavisuals").map(var0x -> var0x.getMetadata().getVersion().getFriendlyString()).orElse("dev");
         } catch (Throwable var2) {
         }

         cachedVersion = var0;
      }

      return cachedVersion;
   }

   private void renderFooter(class_332 var1, int var2, int var3, float var4) {
      int var5 = this.field_22790 - this.footerH;
      var1.method_25294(0, var5, this.field_22789, this.field_22790, this.glass(527637, 1.05F));
      Ui.hLine(var1, 0.0F, var5, this.field_22789, -14602945);
      AquaConfig var6 = AquaConfig.get();
      String var7 = var6.hasPending() ? "есть неприменённые изменения" : "пак актуален";
      int var8 = var6.hasPending() ? -15253 : -10260086;
      Ui.circle(var1, this.pad + 5.0F, var5 + 16.0F, 3.0F, var8);
      Ui.text(var1, var7, this.pad + 12.0F, var5 + 12.0F, var8);
      Ui.textRight(var1, "aquavisuals " + modVersion(), this.field_22789 - this.pad, var5 + 12.0F, -10260086);

      for (class_339 var10 : this.footer) {
         var10.method_25394(var1, var2, var3, var4);
      }
   }

   private void renderChipLabels(class_332 var1) {
      if (this.nav == 7 || this.nav == 8) {
         for (int[] var3 : this.presetSwatches) {
            int var4 = this.viewTop() + var3[1] + 11 - Math.round(this.scroll);
            if (var4 >= this.viewTop() - 20 && var4 <= this.viewBottom()) {
               int var5 = Math.min(26, (this.rowW - (Ui.PRESETS.length - 1) * 6) / Ui.PRESETS.length);
               int var6 = this.rowX + var3[0] * (var5 + 6);
               Ui.round(var1, var6 + 3.0F, var4 - 8.0F, var5 - 6.0F, 16.0F, 5.0F, 0xFF000000 | var3[2]);
               Ui.outline(var1, var6 + 3.0F, var4 - 8.0F, var5 - 6.0F, 16.0F, 5.0F, 1442840575);
            }
         }
      }
   }

   private void renderScrollbar(class_332 var1) {
      if (!(this.scrollMax <= 0.5F)) {
         int var2 = this.contentX + this.contentW - 6;
         int var3 = this.viewTop();
         int var4 = this.viewHeight();
         float var5 = Math.max(0.12F, var4 / (var4 + this.scrollMax));
         int var6 = Math.max(18, Math.round(var4 * var5));
         int var7 = var3 + Math.round((var4 - var6) * (this.scroll / this.scrollMax));
         Ui.round(var1, var2, var3, 3.0F, var4, 1.5F, 872415231);
         Ui.round(var1, var2, var7, 3.0F, var6, 1.5F, Ui.alpha(-11760129, 0.8F));
      }
   }

   private void renderTextures(class_332 var1, int var2, int var3) {
      this.hovered = null;
      var1.method_44379(this.contentX + 1, this.contentY + 28, this.contentX + this.contentW - 1, this.viewBottom() + 2);
      List var4 = TextureCatalog.categories();
      List var5 = this.chipLayout();

      for (int var6 = 0; var6 < var4.size() && var6 < var5.size(); var6++) {
         TextureCatalog.Category var7 = (TextureCatalog.Category)var4.get(var6);
         int[] var8 = (int[])var5.get(var6);
         int var9 = var8[0];
         int var10 = var8[1];
         int var11 = var8[2];
         boolean var12 = var7.id().equals(this.category);
         boolean var13 = var2 >= var9 && var2 < var9 + var11 && var3 >= var10 && var3 < var10 + 20;
         Ui.round(var1, var9, var10, var11, 20.0F, 9.0F, var12 ? -14863017 : (var13 ? -2010958775 : 1141905446));
         Ui.outline(var1, var9, var10, var11, 20.0F, 9.0F, var12 ? Ui.alpha(-11760129, 0.9F) : (var13 ? -13680551 : -14602945));
         this.drawIcon(var1, "cat_" + var7.id(), var9 + 4, var10 + 2, 16, var12 || var13);
         Ui.text(var1, var7.nameRu(), var9 + 24.0F, var10 + 6.0F, var12 ? -1445638 : -6641733);
         if (AquaConfig.get().isPending(var7.id())) {
            Ui.circle(var1, var9 + var11 - 6.0F, var10 + 10.0F, 2.4F, -15253);
         }
      }

      var1.method_44380();
      var1.method_44379(this.contentX + 1, this.gridTop - 2, this.contentX + this.contentW - 1, this.viewBottom() + 2);
      List var24 = TextureCatalog.variants(this.category);
      AquaConfig var25 = AquaConfig.get();
      String var26 = var25.selection(this.category);
      int var27 = this.columns();
      int var28 = (var24.size() + 1 + var27 - 1) / var27;
      int var29 = var28 * 94;
      this.gridMax = Math.max(0.0F, (float)(var29 - (this.viewBottom() - this.gridTop)));
      this.gridScroll = Math.max(0.0F, Math.min(this.gridScroll, this.gridMax));
      int var30 = Math.max(0, (int)Math.floor(this.gridScroll / 94.0F) - 1);
      int var31 = Math.min((var24.size() + var27) / var27, (int)Math.ceil((this.gridScroll + (this.viewBottom() - this.gridTop)) / 94.0F) + 1);

      for (int var14 = var30; var14 <= var31; var14++) {
         for (int var15 = 0; var15 < var27; var15++) {
            int var16 = var14 * var27 + var15;
            if (var16 > var24.size()) {
               break;
            }

            int var17 = this.rowX + var15 * 80;
            int var18 = this.gridTop + var14 * 94 - Math.round(this.gridScroll);
            if (var18 + 88 >= this.gridTop && var18 <= this.viewBottom()) {
               boolean var19 = var2 >= var17 && var2 < var17 + 74 && var3 >= var18 && var3 < var18 + 88;
               if (var16 == 0) {
                  boolean var20 = var25.isVanilla(this.category);
                  Ui.panel(
                     var1,
                     var17,
                     var18,
                     74.0F,
                     88.0F,
                     10.0F,
                     this.glass(1055270, 0.95F),
                     this.glass(791584, 0.9F),
                     var20 ? -11760129 : this.glass(var19 ? 3096665 : 2174271, 0.9F)
                  );
                  Ui.textCenter(var1, "Ваниль", var17 + 37.0F, var18 + 30.0F, var20 ? -1445638 : -6641733);
                  Ui.textCenter(var1, "без пака", var17 + 37.0F, var18 + 44.0F, -10260086);
                  if (var19) {
                     Ui.outline(var1, var17, var18, 74.0F, 88.0F, 10.0F, -13680551);
                  }
               } else {
                  TextureVariant var32 = (TextureVariant)var24.get(var16 - 1);
                  boolean var21 = var32.id().equals(var26);
                  if (var19) {
                     this.hovered = var32;
                  }

                  Ui.panel(
                     var1,
                     var17,
                     var18,
                     74.0F,
                     88.0F,
                     10.0F,
                     this.glass(var21 ? 1451839 : 1055270, 0.95F),
                     this.glass(var21 ? 1187891 : 791584, 0.9F),
                     var21 ? -11760129 : this.glass(var19 ? 3096665 : 2174271, 0.9F)
                  );

                  try {
                     TexturePreview.renderCell(var1, var32, var17 + 5, var18 + 5, 64, 62);
                  } catch (Throwable var23) {
                  }

                  String var22 = Ui.ellipsize(var32.displayName(true), 64);
                  Ui.textCenter(var1, var22, var17 + 37.0F, var18 + 88 - 19.0F, var21 ? -1445638 : -6641733);
                  if (!var32.badge().isEmpty()) {
                     Ui.text(var1, var32.badge(), var17 + 4.0F, var18 + 3.0F, -10260086);
                  }
               }
            }
         }
      }

      var1.method_44380();
      this.renderGridScrollbar(var1);
   }

   private void renderGridScrollbar(class_332 var1) {
      if (!(this.gridMax <= 0.5F)) {
         int var2 = this.contentX + this.contentW - 6;
         int var3 = this.gridTop;
         int var4 = this.viewBottom() - this.gridTop;
         float var5 = Math.max(0.12F, var4 / (var4 + this.gridMax));
         int var6 = Math.max(18, Math.round(var4 * var5));
         int var7 = var3 + Math.round((var4 - var6) * (this.gridScroll / this.gridMax));
         Ui.round(var1, var2, var3, 3.0F, var4, 1.5F, 872415231);
         Ui.round(var1, var2, var7, 3.0F, var6, 1.5F, Ui.alpha(-11760129, 0.8F));
      }
   }

   private void renderStatus(class_332 var1) {
      var1.method_44379(this.contentX + 1, this.viewTop() - 4, this.contentX + this.contentW - 1, this.viewBottom() + 2);
      Map var2 = hooks();
      int var3 = this.statusTop - Math.round(this.scroll);

      for (Entry var5 : var2.entrySet()) {
         if (var3 + 16 >= this.viewTop() && var3 <= this.viewBottom()) {
            boolean var6 = (Boolean)var5.getValue();
            Ui.round(var1, this.rowX, var3, this.rowW, 15.0F, 7.0F, var6 ? 439669657 : 452489585);
            Ui.circle(var1, this.rowX + 9.0F, var3 + 7.5F, 3.0F, var6 ? -13315175 : -495247);
            Ui.text(var1, (String)var5.getKey(), this.rowX + 18.0F, var3 + 4.0F, var6 ? -1445638 : -19276);
            Ui.textRight(var1, var6 ? "OK" : "MISSING", this.rowX + this.rowW - 8.0F, var3 + 4.0F, var6 ? -13315175 : -495247);
            var3 += 18;
         } else {
            var3 += 18;
         }
      }

      var1.method_44380();
      if (this.statusCostY > this.viewTop() && this.statusCostY < this.viewBottom()) {
         String var10 = String.format("отрисовка меню: %.1f мс", renderMs);
         int var12 = renderMs < 4.0 ? -13315175 : (renderMs < 9.0 ? -15253 : -495247);
         Ui.round(var1, this.rowX, this.statusCostY, this.rowW, 15.0F, 7.0F, 441224703);
         Ui.text(var1, var10, this.rowX + 10.0F, this.statusCostY + 4.0F, var12);
      }

      int var11 = this.statusCostY + 20;
      String[] var13 = new String[]{
         "пак в игре: " + (AquaPackManager.isPackActive() ? "активен" : "НЕ подключён"),
         "файлов в паке: " + AquaPackManager.virtualFileCount(),
         "применение: " + AquaPackManager.lastApplyNote()
      };

      for (String var9 : var13) {
         if (var11 > this.viewTop() && var11 < this.viewBottom()) {
            Ui.text(var1, var9, this.rowX + 4.0F, var11, -6641733);
         }

         var11 += 13;
      }
   }

   private void renderPreviewPane(class_332 var1, int var2, int var3, float var4) {
      Ui.panel(
         var1,
         this.previewX,
         this.previewY,
         this.previewW,
         this.previewH,
         12.0F,
         this.glass(791325, 0.78F),
         this.glass(527894, 0.72F),
         this.glass(3096665, 0.5F)
      );
      Ui.text(var1, "ПРЕВЬЮ", this.previewX + 12.0F, this.previewY + 9.0F, -10260086);
      Ui.hLine(var1, this.previewX + 10, this.previewY + 26, this.previewW - 20, 858734681);
      int var5 = this.previewX + 10;
      int var6 = this.previewY + 32;
      int var7 = this.previewW - 20;
      int var8 = this.previewH - 32 - 54;
      if (var8 >= 60) {
         Ui.panel(var1, var5, var6, var7, var8, 10.0F, this.glass(923428, 0.85F), this.glass(659739, 0.8F), this.glass(3096665, 0.45F));
         AquaConfig var9 = AquaConfig.get();
         switch (this.nav) {
            case 0:
               TextureVariant var13 = this.hovered;
               if (var13 == null) {
                  var13 = TextureCatalog.find(this.category, var9.selection(this.category));
               }

               if (var13 != null) {
                  try {
                     this.texturePreview.render(var1, var5 + 1, var6 + 1, var7 - 2, var8 - 2, var13, var4);
                  } catch (Throwable var12) {
                  }

                  String var11 = Ui.ellipsize(var13.displayName(true), var7 - 12);
                  Ui.textCenter(var1, var11, var5 + var7 / 2.0F, var6 + var8 + 6.0F, -1445638);
                  Ui.textCenter(var1, this.hovered == null ? "выбрано" : "наведение", var5 + var7 / 2.0F, var6 + var8 + 18.0F, -10260086);
               } else {
                  Ui.textCenter(var1, "ванильная текстура", var5 + var7 / 2.0F, var6 + var8 / 2.0F, -6641733);
               }
               break;
            case 1:
               this.crystalPreview(var1, var5, var6, var7, var8, var9);
               break;
            case 2:
               this.crosshairPreview(var1, var5, var6, var7, var8, var9);
               break;
            case 3:
            case 4:
            case 5:
            case 6:
            default:
               this.infoCard(var1, var5, var6, var7, var8, var9);
               break;
            case 7:
            case 8:
               int var10 = this.nav == 7 ? var9.hitboxColor : (var9.outlineColor < 0 ? 5017087 : var9.outlineColor);
               if (this.nav == 8 && var9.outlineColor < 0) {
                  Ui.textCenter(var1, "обводка выключена", var5 + var7 / 2.0F, var6 + 10.0F, -10260086);
               }

               this.cubePreview(var1, var5, var6 + 12, var7, var8 - 24, 0xFF000000 | var10 & 16777215);
               Ui.textCenter(var1, String.format("#%06X", var10 & 16777215), var5 + var7 / 2.0F, var6 + var8 - 14.0F, -6641733);
         }
      }
   }

   private void crystalPreview(class_332 var1, int var2, int var3, int var4, int var5, AquaConfig var6) {
      int var7 = var6.crystalCoreColor < 0 ? 16733695 : var6.crystalCoreColor;
      float var8 = var2 + var4 / 2.0F;
      float var9 = var3 + var5 / 2.0F - 6.0F;
      Ui.circle(var1, var8, var9, Math.min(var4, var5) * 0.34F, Ui.alpha(var7, 0.1F));
      Ui.ring(var1, var8, var9, Math.min(var4, var5) * 0.34F, 1.0F, Ui.alpha(var7, 0.25F));

      try {
         CrystalPreviewRenderer.draw(var1, Math.round(var8), Math.round(var9), Math.min(var4, var5) * 0.36F, var6.crystalSpin, var7);
      } catch (Throwable var11) {
      }

      Ui.textCenter(var1, String.format("%.0f%%", var6.crystalSpin * 100.0F), var8, var3 + var5 - 26.0F, -1445638);
      Ui.textCenter(var1, String.format("#%06X", var7 & 16777215), var8, var3 + var5 - 14.0F, -10260086);
   }

   private void crosshairPreview(class_332 var1, int var2, int var3, int var4, int var5, AquaConfig var6) {
      int var7 = var2 + var4 / 2;
      int var8 = var3 + var5 / 2;
      int var9 = Math.min(var4 - 30, var5 - 40);
      int var10 = var9 / 2;
      Ui.round(var1, var7 - var10, var8 - var10, var9, var9, 8.0F, 1426525204);
      Ui.outline(var1, var7 - var10, var8 - var10, var9, var9, 8.0F, -14602945);
      String var11 = var6.customCrosshairEnabled ? var6.crosshairGrid : "";
      byte var12 = 16;
      float var13 = (float)var9 / var12;
      if (var11 != null && !var11.isEmpty()) {
         int var14 = 0;

         for (int var15 = 0; var15 < var12 && var14 < var11.length(); var15++) {
            for (int var16 = 0; var16 < var12 && var14 < var11.length(); var14++) {
               char var17 = var11.charAt(var14);
               if (var17 == '1' || var17 == '#' || var17 == 'X') {
                  Ui.round(
                     var1,
                     var7 - var10 + var16 * var13,
                     var8 - var10 + var15 * var13,
                     Math.max(1.0F, var13 - 0.5F),
                     Math.max(1.0F, var13 - 0.5F),
                     0.0F,
                     -1445638
                  );
               }

               var16++;
            }
         }
      } else {
         Ui.hLine(var1, var7 - 7, var8, 14.0F, -1445638);
         Ui.round(var1, var7 - 0.5F, var8 - 7.0F, 1.0F, 14.0F, 0.0F, -1445638);
      }

      Ui.textCenter(var1, var6.customCrosshairEnabled ? "свой прицел" : "ванильный крест", var7, var3 + var5 - 14.0F, -10260086);
   }

   private void cubePreview(class_332 var1, int var2, int var3, int var4, int var5, int var6) {
      float var7 = Math.min(var4, var5) * 0.26F;
      float var8 = var2 + var4 / 2.0F;
      float var9 = var3 + var5 / 2.0F;
      float var11 = var7 * 0.5F;
      float var12 = var7 * 0.9F;
      float[][] var13 = new float[][]{
         {var8 - var7, var9 - var11 + var12 * 0.15F},
         {var8 + var7, var9 - var11 + var12 * 0.15F},
         {var8 + var7, var9 + var11 + var12 * 0.15F},
         {var8 - var7, var9 + var11 + var12 * 0.15F},
         {var8 - var7, var9 - var11 - var12 * 0.55F},
         {var8 + var7, var9 - var11 - var12 * 0.55F},
         {var8 + var7, var9 + var11 - var12 * 0.55F},
         {var8 - var7, var9 + var11 - var12 * 0.55F}
      };
      int[][] var14 = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};

      for (int[] var18 : var14) {
         this.line(var1, var13[var18[0]][0], var13[var18[0]][1], var13[var18[1]][0], var13[var18[1]][1], 2, var6);
      }

      for (int var20 = 0; var20 < 3; var20++) {
         float[] var21 = var13[var20];
         float[] var22 = var13[var20 + 1];
         float[] var23 = var13[var20 + 5];
         float[] var19 = var13[var20 + 4];
         this.tri(var1, var21, var22, var23, Ui.alpha(var6, 0.1F));
         this.tri(var1, var21, var23, var19, Ui.alpha(var6, 0.1F));
      }
   }

   private void line(class_332 var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      int var8 = (int)Math.max(Math.abs(var4 - var2), Math.abs(var5 - var3));

      for (int var9 = 0; var9 <= var8; var9++) {
         float var10 = var8 == 0 ? 0.0F : (float)var9 / var8;
         float var11 = Ui.lerp(var2, var4, var10);
         float var12 = Ui.lerp(var3, var5, var10);
         var1.method_25294((int)var11, (int)var12, (int)var11 + var6, (int)var12 + var6, var7);
      }
   }

   private void tri(class_332 var1, float[] var2, float[] var3, float[] var4, int var5) {
      int var6 = (int)Math.min(var2[1], Math.min(var3[1], var4[1]));
      int var7 = (int)Math.max(var2[1], Math.max(var3[1], var4[1]));

      for (int var8 = var6; var8 <= var7; var8++) {
         ArrayList var9 = new ArrayList();
         this.edgeHit(var2, var3, var8, var9);
         this.edgeHit(var3, var4, var8, var9);
         this.edgeHit(var4, var2, var8, var9);
         if (var9.size() >= 2) {
            float var10 = (Float)var9.get(0);
            float var11 = (Float)var9.get(0);

            for (float var13 : var9) {
               var10 = Math.min(var10, var13);
               var11 = Math.max(var11, var13);
            }

            var1.method_25294((int)var10, var8, (int)var11 + 1, var8 + 1, var5);
         }
      }
   }

   private void edgeHit(float[] var1, float[] var2, int var3, List<Float> var4) {
      float var5 = Math.min(var1[1], var2[1]);
      float var6 = Math.max(var1[1], var2[1]);
      if (!(var3 < var5) && !(var3 > var6) && !(var6 - var5 < 1.0E-4F)) {
         float var7 = (var3 - var1[1]) / (var2[1] - var1[1]);
         var4.add(var1[0] + (var2[0] - var1[0]) * var7);
      }
   }

   private void infoCard(class_332 var1, int var2, int var3, int var4, int var5, AquaConfig var6) {
      int var7 = -11760129;
      String var8 = NAV[this.nav];
      String var9;
      String var10;
      switch (this.nav) {
         case 3:
            var7 = var6.fireColor < 0 ? 16754688 : var6.fireColor;
            var8 = var6.fireColor < 0 ? "Ванильный огонь" : "Свой цвет огня";
            var9 = String.format("#%06X", var7 & 16777215);
            var10 = "смещение " + String.format("%+.2f / %+.2f", var6.fireScreenX, var6.fireScreenY);
            break;
         case 4:
            var7 = var6.deathFxColor;
            var8 = FX_LABELS[Math.max(0, Math.min(FX_LABELS.length - 1, indexOf(FX_TYPES, var6.deathFx)))];
            var9 = String.format("#%06X", var7 & 16777215);
            var10 = "сила " + String.format("%.2f", var6.deathFxIntensity);
            break;
         case 5:
            var7 = -1445638;
            var8 = "Тотем";
            var9 = String.format("в руке %.2fx", var6.totemOffhandScale);
            var10 = String.format("при сбитии %.2fx", var6.totemPopScale);
            break;
         case 6:
            var7 = -4601893;
            var8 = "Руки";
            var9 = String.format("правая %.2fx", var6.mainHandScale);
            var10 = String.format("левая %.2fx", var6.offHandScale);
            break;
         default:
            var8 = "Мир";
            var9 = var6.customSkyEnabled ? "своё небо включено" : "ванильное небо";
            var10 = "яркость " + String.format("%.2f", var6.skyBrightness);
      }

      int var11 = var2 + var4 / 2;
      int var12 = var3 + var5 / 2 - 20;
      Ui.circle(var1, var11, var12, 26.0F, Ui.alpha(var7, 0.16F));
      Ui.ring(var1, var11, var12, 26.0F, 1.5F, Ui.alpha(var7, 0.55F));
      Ui.circle(var1, var11, var12, 14.0F, var7);
      Ui.textCenter(var1, var8, var11, var12 + 38.0F, -1445638);
      Ui.textCenter(var1, var9, var11, var12 + 52.0F, -6641733);
      Ui.textCenter(var1, var10, var11, var12 + 64.0F, -10260086);
   }

   private void drawIcon(class_332 var1, String var2, int var3, int var4, int var5, boolean var6) {
      int var7 = var6 ? -1445638 : -5325102;

      try {
         Glyphs.draw(var1, var2, var3, var4, var5, var7);
      } catch (Throwable var9) {
         Ui.circle(var1, var3 + var5 / 2.0F, var4 + var5 / 2.0F, var5 * 0.3F, var7);
      }
   }

   private int navAt(double var1, double var3) {
      if (!(var1 < this.railX) && !(var1 >= this.railX + this.railW)) {
         int var5 = (int)((var3 - this.railY) / (this.railItemH + this.railGap));
         if (var5 >= 0 && var5 < NAV.length) {
            return !(var3 < this.railY + var5 * (this.railItemH + this.railGap))
                  && !(var3 > this.railY + var5 * (this.railItemH + this.railGap) + this.railItemH)
               ? var5
               : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      try {
         return this.mouseClickedSafe(var1, var2);
      } catch (Throwable var4) {
         System.err.println("[AquaVisuals] Menu click error: " + var4);
         return true;
      }
   }

   private boolean mouseClickedSafe(class_11909 var1, boolean var2) {
      if (super.method_25402(var1, var2)) {
         return true;
      } else {
         double var3 = var1.comp_4798();
         double var5 = var1.comp_4799();
         int var7 = this.navAt(var3, var5);
         if (var7 >= 0) {
            if (var7 != this.nav) {
               this.nav = var7;
               this.scroll = 0.0F;
               this.gridScroll = 0.0F;
               this.applySectionState();
            }

            return true;
         } else {
            if (this.nav == 0) {
               List var8 = TextureCatalog.categories();
               List var9 = this.chipLayout();

               for (int var10 = 0; var10 < var8.size() && var10 < var9.size(); var10++) {
                  int var11 = ((int[])var9.get(var10))[0];
                  int var12 = ((int[])var9.get(var10))[1];
                  int var13 = ((int[])var9.get(var10))[2];
                  if (var3 >= var11 && var3 < var11 + var13 && var5 >= var12 && var5 < var12 + 20) {
                     this.category = ((TextureCatalog.Category)var8.get(var10)).id();
                     this.gridScroll = 0.0F;
                     this.texturePreview.resetRotation();
                     return true;
                  }
               }

               int var17 = this.columns();
               if (var3 < this.rowX || var3 >= this.rowX + this.rowW || var5 < this.gridTop + 2 || var5 > this.viewBottom()) {
                  return false;
               }

               int var18 = (int)((var3 - this.rowX) / 80.0);
               int var19 = (int)((var5 - this.gridTop + this.gridScroll) / 94.0);
               if (var18 >= 0 && var18 < var17 && var19 >= 0) {
                  int var20 = var19 * var17 + var18;
                  List var14 = TextureCatalog.variants(this.category);
                  AquaConfig var15 = AquaConfig.get();
                  if (var20 == 0) {
                     var15.setVanilla(this.category, true);
                     var15.save();
                     AquaPackManager.markDirty();
                     return true;
                  }

                  if (var20 - 1 < var14.size() && var20 > 0) {
                     TextureVariant var16 = (TextureVariant)var14.get(var20 - 1);
                     var15.select(this.category, var16.id());
                     var15.setVanilla(this.category, false);
                     var15.save();
                     AquaPackManager.markDirty();
                     return true;
                  }
               }
            }

            if (this.hasPreview
               && var3 >= this.previewX
               && var3 < this.previewX + this.previewW
               && var5 >= this.previewY
               && var5 < this.previewY + this.previewH) {
               this.draggingPreview = true;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.draggingPreview && this.nav == 0) {
         try {
            return this.texturePreview.mouseDragged(var1.comp_4798(), var1.comp_4799(), 0);
         } catch (Throwable var7) {
         }
      }

      return super.method_25403(var1, var2, var4);
   }

   public boolean method_25406(class_11909 var1) {
      if (this.draggingPreview) {
         this.draggingPreview = false;

         try {
            this.texturePreview.mouseReleased();
         } catch (Throwable var3) {
         }
      }

      return super.method_25406(var1);
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      boolean var9 = var1 >= this.contentX && var1 < this.contentX + this.contentW && var3 >= this.contentY && var3 < this.contentY + this.contentH;
      if (var9) {
         if (this.nav == 0) {
            if (this.gridMax > 0.5F) {
               this.gridScroll = (float)Math.max(0.0, Math.min((double)this.gridMax, this.gridScroll - var7 * 26.0));
               return true;
            }
         } else if (this.scrollMax > 0.5F) {
            this.scroll = (float)Math.max(0.0, Math.min((double)this.scrollMax, this.scroll - var7 * 26.0));
            return true;
         }
      }

      return super.method_25401(var1, var3, var5, var7);
   }

   private record Item(class_339 widget, int section, int baseY) {
   }

   private record Label(String text, int section, int baseY, int color) {
   }
}
