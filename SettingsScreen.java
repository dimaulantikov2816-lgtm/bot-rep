package dev.anchormacro;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_437;
import net.minecraft.class_11719.class_11721;

public final class SettingsScreen extends class_437 {
   private static final int TEXT = -854537;
   private static final int MUTED = -6641998;
   private final List<SettingsScreen.Control> controls = new ArrayList<>();
   private final Map<String, Float> anim = new HashMap<>();
   private boolean detail;
   private boolean guiSettings;
   private boolean guiSettingsFromDetail;
   private int guiSection;
   private String awaitingBind;
   private class_342 presetNameField;
   private int selectedFunction;
   private int moduleFilter;
   private int scroll;
   private int x;
   private int y;
   private int w;
   private int h;
   private boolean draggingPanel;
   private boolean draggingSlider;
   private double dragX;
   private double dragY;
   private SettingsScreen.Slider activeSlider;
   private long openedAt = System.nanoTime();
   private long lastFrame = System.nanoTime();
   private boolean closing;
   private long closingAt;
   private int sliderX;
   private int sliderW;
   private final Map<String, int[]> sliderBounds = new HashMap<>();
   private long pageTransitionAt;
   private int pageDirection = 1;
   private float pageOffset;
   private boolean showCrystalInfo;

   public SettingsScreen() {
      super(ui("EnchantedClient"));
   }

   public void method_25394(class_332 ctx, int mx, int my, float delta) {
      float scale = Math.max(0.8F, Math.min(1.1F, AnchorMacroClient.CONFIG.guiScalePercent / 100.0F));
      int panelW = Math.round(Math.min(390, Math.max(1, this.field_22789 - 24)) * scale);
      int panelH = Math.round(Math.min(360, Math.max(1, this.field_22790 - 24)) * scale);
      if (this.w == 0) {
         this.w = panelW;
         this.h = panelH;
         this.x = (this.field_22789 - this.w) / 2;
         this.y = (this.field_22790 - this.h) / 2;
      } else if (this.w != panelW || this.h != panelH) {
         int centerX = this.x + this.w / 2;
         int centerY = this.y + this.h / 2;
         this.w = panelW;
         this.h = panelH;
         this.x = centerX - this.w / 2;
         this.y = centerY - this.h / 2;
      }

      this.w = Math.max(1, Math.min(this.w, Math.max(1, this.field_22789 - 12)));
      this.h = Math.max(1, Math.min(this.h, Math.max(1, this.field_22790 - 12)));
      this.scroll = Math.max(0, Math.min(this.scroll, this.maxScroll()));
      this.x = Math.max(6, Math.min(this.field_22789 - this.w - 6, this.x));
      this.y = Math.max(6, Math.min(this.field_22790 - this.h - 6, this.y));
      long now = System.nanoTime();
      float dt = Math.min(0.05F, (float)(now - this.lastFrame) / 1.0E9F);
      this.lastFrame = now;
      int motion = AnchorMacroClient.CONFIG.guiMotionPercent;
      float opening = motion == 0 ? 1.0F : Math.min(1.0F, (float)(now - this.openedAt) / (2.6E10F / motion));
      float visible = this.closing ? (motion == 0 ? 0.0F : 1.0F - Math.min(1.0F, (float)(now - this.closingAt) / (1.9E10F / motion))) : opening;
      if (this.closing && visible <= 0.0F) {
         class_310.method_1551().method_1507(null);
      } else {
         int inset = Math.round((1.0F - ease(visible)) * 18.0F);
         float pageProgress = this.pageTransitionAt != 0L && motion != 0 ? Math.min(1.0F, (float)(now - this.pageTransitionAt) / (2.2E10F / motion)) : 1.0F;
         this.pageOffset = this.pageTransitionAt == 0L ? 0.0F : (1.0F - ease(pageProgress)) * 20.0F * this.pageDirection;
         if (pageProgress >= 1.0F) {
            this.pageOffset = 0.0F;
         }

         int dimAlpha = Math.round(255 * AnchorMacroClient.CONFIG.guiBackdropPercent / 100.0F);
         ctx.method_25294(0, 0, this.field_22789, this.field_22790, dimAlpha << 24 | 395792);
         this.controls.clear();
         this.sliderBounds.clear();
         this.showCrystalInfo = false;
         int px = this.x + inset;
         int py = this.y + inset;
         int pw = this.w - inset * 2;
         int ph = this.h - inset * 2;
         ctx.method_51448().pushMatrix();
         ctx.method_51448().translate(this.pageOffset, 0.0F);
         int panelAlpha = Math.round(255 * AnchorMacroClient.CONFIG.guiOpacityPercent / 100.0F);
         this.rounded(ctx, px, py, pw, ph, 7, panelAlpha << 24 | 1054752);
         this.roundedOutline(ctx, px, py, pw, ph, 5, 1429882452);
         this.rounded(ctx, px + 1, py + 1, pw - 2, 42, 6, (int)(panelAlpha * 1.2F) << 24 | 2107185);
         ctx.method_25294(px + 10, py + 40, px + pw - 10, py + 41, 1429882452);
         this.drawHeader(ctx, px, py, pw, mx, my, dt);
         if (this.guiSettings) {
            this.drawGuiSettings(ctx, px, py, pw, ph, mx, my, dt);
         } else if (this.detail) {
            this.drawDetail(ctx, px, py, pw, ph, mx, my, dt);
         } else {
            this.drawFunctionList(ctx, px, py, pw, ph, mx, my, dt);
         }

         this.drawScrollbar(ctx, px, py, pw, ph);
         this.drawFooter(ctx, px, py, pw, ph, mx, my, dt);
         if (this.guiSettings && this.guiSection == 2 && this.presetNameField != null) {
            this.presetNameField.method_48579(ctx, mx, my, dt);
         }

         ctx.method_51448().popMatrix();
         if (this.detail && this.selectedFunction == 2 && this.showCrystalInfo) {
            this.drawCrystalInfoTooltip(ctx, mx, my, dt);
         }
      }
   }

   private void drawHeader(class_332 c, int px, int py, int pw, int mx, int my, float dt) {
      this.controls.add(new SettingsScreen.Control("drag", px + pw / 2 - 45, py + 2, 90, 12));
      c.method_25294(px + 17, py + 13, px + 20, py + 33, this.accentGreen());
      boolean subPage = this.detail || this.guiSettings;
      c.method_27535(this.field_22793, ui(subPage ? "‹   " + this.title() : "EnchantedClient"), px + 29, py + 13, -854537);
      c.method_51439(this.field_22793, ui(subPage ? "Настройки" : "Клиентские функции"), px + 29, py + 27, -6641998, false);
      float grip = this.hover("drag", inside(mx, my, px + pw / 2 - 45, py + 2, 90, 12), dt);
      this.rounded(c, px + pw / 2 - 26, py + 7, 52, 2, 1, mix(-855638017, -1, grip));
   }

   private void drawFunctionList(class_332 c, int px, int py, int pw, int ph, int mx, int my, float dt) {
      String[] filters = new String[]{"Все", "Бой", "Визуал"};
      int fx = px + 12;

      for (int i = 0; i < filters.length; i++) {
         int fw = 84;
         int fy = py + 67 + i * 27;
         this.controls.add(new SettingsScreen.Control("filter:" + i, fx, fy, fw, 22));
         this.rounded(c, fx, fy, fw, 22, 3, this.moduleFilter == i ? -1204074929 : 1612785970);
         if (this.moduleFilter == i) {
            this.rounded(c, fx + 2, fy + 4, 2, 14, 1, this.accentGreen());
         }

         c.method_27534(this.field_22793, ui(filters[i]), fx + fw / 2, fy + 6, this.moduleFilter == i ? this.accentGreen() : -6641998);
      }

      int rowX = px + 108;
      int rowW = pw - 124;
      c.method_25294(px + 102, py + 63, px + 103, py + ph - 47, 1144669780);
      c.method_27535(this.field_22793, ui("Модули"), rowX, py + 53, -854537);
      int startY = py + 68 - this.scroll;
      int visibleIndex = 0;
      c.method_44379(rowX, py + 64, px + pw - 12, py + ph - 47);
      String[] ids = new String[]{"anchor", "safe_anchor", "crystal", "triggerbot", "block_esp", "auto_totem"};
      String[] names = new String[]{"Anchor Macro", "Safe Anchor", "Fast Crystal", "Triggerbot", "Block ESP", "Auto Totem"};

      for (int i = 0; i < ids.length; i++) {
         boolean visual = ids[i].equals("block_esp");
         if ((this.moduleFilter != 1 || !visual) && (this.moduleFilter != 2 || visual)) {
            int cy = startY + visibleIndex * 26;
            this.drawFunctionCard(c, ids[i], rowX, cy, rowW, 22, names[i], "", this.moduleEnabled(ids[i]), mx, my, dt);
            visibleIndex++;
         }
      }

      c.method_44380();
   }

   private void drawFunctionCard(
      class_332 c, String id, int cx, int cy, int cw, int ch, String name, String subtitle, boolean enabled, int mx, int my, float dt
   ) {
      this.controls.add(new SettingsScreen.Control(id, cx, cy, cw, ch));
      float hover = this.hover(id, inside(mx, my, cx, cy, cw, ch), dt);
      this.rounded(c, cx, cy, cw, ch, 3, mix(1612983092, -1607188919, hover));
      this.roundedOutline(c, cx, cy, cw, ch, 3, mix(959923024, -2141953425, hover));
      int titleY = ch < 50 ? cy + 8 : cy + 17;
      c.method_27535(this.field_22793, ui(name), cx + 14, titleY, -854537);
      if (ch < 50 && id.equals("anchor")) {
         boolean safe = AnchorMacroClient.CONFIG.safeAnchorEnabled;
         int badgeX = cx + 14 + this.field_22793.method_27525(ui(name)) + 8;
         this.rounded(c, badgeX, cy + 5, 34, 12, 5, safe ? -1607772862 : 1613773380);
         c.method_27534(this.field_22793, ui("SAFE"), badgeX + 17, cy + 7, safe ? this.accentGreen() : -6641998);
      }

      if (!subtitle.isEmpty()) {
         c.method_51439(this.field_22793, ui(subtitle), cx + 14, cy + 25, -6641998, false);
      }

      if (ch < 50) {
         c.method_25294(cx + cw - 18, cy + ch / 2 - 2, cx + cw - 14, cy + ch / 2 + 2, enabled ? this.accentGreen() : -9866371);
         c.method_51439(this.field_22793, ui("›"), cx + cw - 9, cy + 5, -6641998, false);
      } else {
         String state = enabled ? "Включено" : "Выключено";
         int stateX = cx + cw - this.field_22793.method_27525(ui(state)) - 36;
         c.method_25294(stateX, cy + ch / 2 - 2, stateX + 5, cy + ch / 2 + 3, enabled ? this.accentGreen() : -9866371);
         c.method_51439(this.field_22793, ui(state), stateX + 11, cy + ch / 2 - 4, enabled ? -854537 : -6641998, false);
         c.method_51439(this.field_22793, ui("›"), cx + cw - 17, cy + ch / 2 - 5, mixColor(-6641998, -854537, hover), false);
      }
   }

   private void drawDetail(class_332 c, int px, int py, int pw, int ph, int mx, int my, float dt) {
      this.controls.add(new SettingsScreen.Control("back", px, py, Math.min(220, pw - 72), 45));
      int bodyX = px + 22;
      int bodyY = py + 62;
      int bodyW = pw - 44;
      c.method_44379(bodyX, bodyY, bodyX + bodyW, py + ph - 48);
      int sy = bodyY - this.scroll;
      switch (this.selectedFunction) {
         case 0:
            this.drawAnchorDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         case 1:
            this.drawSafeAnchorDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         case 2:
            this.drawCrystalDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         case 3:
            this.drawTriggerbotDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         case 4:
            this.drawBlockEspDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         case 5:
            this.drawAutoTotemDetail(c, bodyX, sy, bodyW, mx, my, dt);
            break;
         default:
            this.drawAnchorDetail(c, bodyX, sy, bodyW, mx, my, dt);
      }

      c.method_44380();
      if (this.selectedFunction == 0 || this.selectedFunction == 1) {
         c.method_51439(this.field_22793, ui(AnchorMacroClient.getStatus()), px + 22, py + 48, -6641998, false);
      }
   }

   private void drawSafeAnchorDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      int safeWidth = Math.min(bw, 260);
      bx += (bw - safeWidth) / 2;
      this.drawToggle(
         c,
         bx,
         by,
         safeWidth,
         "safe_anchor_enabled",
         "Safe Anchor",
         "Защитная постановка блока перед взрывом",
         AnchorMacroClient.CONFIG.safeAnchorEnabled,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      int yy = by + 58;
      this.controls.add(new SettingsScreen.Control("safe_block_type", bx, yy, safeWidth, 26));
      this.rounded(c, bx, yy, safeWidth, 26, 3, this.softColor());
      int half = safeWidth / 2;
      int active = bx + AnchorMacroClient.CONFIG.safeAnchorBlockType * half;
      this.rounded(c, active + 2, yy + 2, half - 4, 22, 2, -802466494);
      c.method_27534(
         this.field_22793, ui("Светокамень"), bx + half / 2, yy + 8, AnchorMacroClient.CONFIG.safeAnchorBlockType == 0 ? this.accentGreen() : -6641998
      );
      c.method_27534(
         this.field_22793, ui("Обсидиан"), bx + half + half / 2, yy + 8, AnchorMacroClient.CONFIG.safeAnchorBlockType == 1 ? this.accentGreen() : -6641998
      );
      yy += 31;
      this.drawSlot(c, bx, yy, safeWidth, "Слот светокамня", "safeGlowstone", AnchorMacroClient.CONFIG.safeGlowstoneSlot, mx, my, dt);
      yy += 26;
      this.drawSlot(c, bx, yy, safeWidth, "Слот взрыва", "safeBoom", AnchorMacroClient.CONFIG.safeBoomSlot, mx, my, dt);
      yy += 26;
      if (AnchorMacroClient.CONFIG.safeAnchorBlockType == 1) {
         this.drawSlot(c, bx, yy, safeWidth, "Слот обсидиана", "safeObsidian", AnchorMacroClient.CONFIG.safeObsidianSlot, mx, my, dt);
      }

      if (AnchorMacroClient.CONFIG.safeAnchorBlockType == 1) {
         yy += 26;
      }

      this.drawSafeSlider(c, bx, yy, safeWidth, "Скорость действий", "safeAnchorSpeed", AnchorMacroClient.CONFIG.safeAnchorSpeed, 1, 30, " т.", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Скорость камеры", "safeCameraSpeed", AnchorMacroClient.CONFIG.safeCameraSpeed, 50, 250, "%", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Резкость поворота", "safeCameraSharpness", AnchorMacroClient.CONFIG.safeCameraSharpness, 1, 6, "", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Дуга траектории", "safeCameraArc", AnchorMacroClient.CONFIG.safeCameraArc, 0, 100, "%", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Разброс скорости", "safeCameraJitter", AnchorMacroClient.CONFIG.safeCameraJitter, 0, 50, "%", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Реакция", "safeCameraReaction", AnchorMacroClient.CONFIG.safeCameraReaction, 0, 100, " мс", mx, my);
      yy += 27;
      this.drawSafeSlider(c, bx, yy, safeWidth, "Мёртвая зона довода", "safeCameraDeadzone", AnchorMacroClient.CONFIG.safeCameraDeadzone, 1, 10, "°", mx, my);
      this.drawBindRow(c, bx, by + 400, safeWidth, "safe", "Бинд функции", mx, my, dt);
   }

   private void drawSafeSlider(class_332 c, int bx, int by, int bw, String label, String id, int value, int min, int max, String suffix, int mx, int my) {
      String shown = value + suffix;
      if (id.equals("safeCameraSharpness")) {
         shown = value == 1 ? "ровно" : (value >= 5 ? "резко" : "естественно");
      }

      if (id.equals("safeCameraJitter")) {
         shown = "±" + value + "%";
      }

      if (id.equals("safeAnchorSpeed")) {
         shown = value + " тик." + (value <= 5 ? " ⚠" : "");
      }

      this.controls.add(new SettingsScreen.Control("slider:" + id, bx, by, bw, 25));
      this.sliderBounds.put(id, new int[]{bx + 8, bw - 16});
      boolean over = inside(mx, my, bx, by, bw, 25);
      this.rounded(c, bx, by, bw, 25, 3, over ? -1976287671 : 1612983092);
      this.roundedOutline(c, bx, by, bw, 25, 3, over ? -2141953425 : 959923024);
      c.method_27534(this.field_22793, ui(label + ": " + shown), bx + bw / 2, by + 4, -854537);
      int tx = bx + 8;
      int tw = bw - 16;
      int ty = by + 21;
      float t = (float)(value - min) / Math.max(1, max - min);
      c.method_25294(tx, ty, tx + tw, ty + 2, 1728053247);
      c.method_25294(tx, ty, tx + Math.round(tw * t), ty + 2, this.accentGreen());
      int knob = tx + Math.round(tw * t);
      this.rounded(c, knob - 2, ty - 2, 5, 6, 2, this.accentGreen());
   }

   private void drawTriggerbotDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      this.drawToggle(
         c,
         bx,
         by,
         bw,
         "triggerbot_enabled",
         "Triggerbot",
         "Атакует игрока под прицелом с задержкой",
         AnchorMacroClient.CONFIG.triggerbotEnabled,
         this.accentPurple(),
         mx,
         my,
         dt
      );
      this.drawSlider(
         c,
         bx,
         by + 68,
         bw,
         "Пауза между атаками",
         "triggerbotDelayMs",
         AnchorMacroClient.CONFIG.triggerbotDelayMs,
         50,
         500,
         " мс",
         this.accentPurple(),
         mx,
         my,
         dt
      );
      c.method_51439(this.field_22793, ui("Работает только по игрокам в радиусе 6 блоков."), bx + 2, by + 112, -6641998, false);
      this.drawBindRow(c, bx, by + 139, bw, "triggerbot", "Бинд функции", mx, my, dt);
   }

   private void drawBlockEspDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      this.drawToggle(
         c,
         bx,
         by,
         bw,
         "block_esp_enabled",
         "Block ESP",
         "Контур выбранных руд в загруженных чанках",
         AnchorMacroClient.CONFIG.blockEspEnabled,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      c.method_51439(this.field_22793, ui("Что подсвечивать"), bx + 2, by + 65, -854537, false);
      int yy = by + 86;
      this.controls.add(new SettingsScreen.Control("esp_target", bx, yy, bw, 34));
      this.rounded(c, bx, yy, bw, 34, 9, this.softColor());
      int third = bw / 3;
      int selected = bx + AnchorMacroClient.CONFIG.blockEspTarget * third;
      this.rounded(c, selected + 3, yy + 3, third - 6, 28, 7, -802466494);
      c.method_27534(this.field_22793, ui("Алмазы"), bx + third / 2, yy + 12, AnchorMacroClient.CONFIG.blockEspTarget == 0 ? this.accentGreen() : -6641998);
      c.method_27534(
         this.field_22793, ui("Древние обломки"), bx + third + third / 2, yy + 12, AnchorMacroClient.CONFIG.blockEspTarget == 1 ? this.accentGreen() : -6641998
      );
      c.method_27534(
         this.field_22793, ui("Изумруды"), bx + third * 2 + third / 2, yy + 12, AnchorMacroClient.CONFIG.blockEspTarget == 2 ? this.accentGreen() : -6641998
      );
      this.drawSlider(
         c, bx, by + 135, bw, "Радиус поиска", "blockEspRange", AnchorMacroClient.CONFIG.blockEspRange, 6, 32, " блоков", this.accentGreen(), mx, my, dt
      );
      c.method_51439(this.field_22793, ui("Сканируются только уже загруженные чанки."), bx + 2, by + 181, -6641998, false);
      this.drawBindRow(c, bx, by + 205, bw, "esp", "Бинд функции", mx, my, dt);
   }

   private void drawGuiSettings(class_332 c, int px, int py, int pw, int ph, int mx, int my, float dt) {
      this.controls.add(new SettingsScreen.Control("gui_back", px, py, Math.min(220, pw - 72), 45));
      int bx = px + 22;
      int by = py + 68;
      int bw = pw - 44;
      c.method_44379(bx, py + 62, bx + bw, py + ph - 48);
      String[] sections = new String[]{"Вид", "Конфиги"};
      int sw = bw / 2;

      for (int i = 0; i < sections.length; i++) {
         int sx = bx + i * sw;
         int section = i == 0 ? 0 : 2;
         this.controls.add(new SettingsScreen.Control("gui_section:" + section, sx, by, sw, 28));
         this.rounded(c, sx + 2, by, sw - 4, 25, 7, this.guiSection == section ? -1204074929 : 1612785970);
         c.method_27534(this.field_22793, ui(sections[i]), sx + sw / 2, by + 8, this.guiSection == section ? this.accentGreen() : -6641998);
      }

      int yy = by + 38 - this.scroll;
      if (this.guiSection == 2) {
         c.method_27535(this.field_22793, ui("Наборы настроек"), bx, yy, -854537);
         c.method_51439(this.field_22793, ui("Хранятся в config/enchantedclient/presets"), bx, yy + 17, -6641998, false);
         int saveY = yy + 42;
         int fieldW = Math.max(100, bw - 92);
         if (this.presetNameField == null) {
            this.presetNameField = new class_342(this.field_22793, bx, saveY, fieldW, 27, class_2561.method_43473());
            this.presetNameField.method_1880(32);
            this.presetNameField.method_1858(false);
            this.presetNameField.method_47404(class_2561.method_43470("Имя конфига"));
         }

         this.presetNameField.method_46421(bx);
         this.presetNameField.method_46419(saveY);
         this.presetNameField.method_25358(fieldW);
         this.rounded(c, bx, saveY, fieldW, 27, 7, 1881221426);
         this.controls.add(new SettingsScreen.Control("preset_name", bx, saveY, fieldW, 27));
         this.controls.add(new SettingsScreen.Control("preset_save", bx + fieldW + 6, saveY, bw - fieldW - 6, 27));
         float saveHover = this.hover("preset_save", inside(mx, my, bx + fieldW + 6, saveY, bw - fieldW - 6, 27), dt);
         this.rounded(c, bx + fieldW + 6, saveY, bw - fieldW - 6, 27, 9, mix(-1523886782, -801147815, saveHover));
         c.method_27534(this.field_22793, ui("Сохранить"), bx + fieldW + 6 + (bw - fieldW - 6) / 2, saveY + 9, -854537);
         yy = saveY + 38;

         for (String preset : AnchorMacroClient.CONFIG.presets()) {
            int nameW = Math.max(70, bw - 197);
            int saveX = bx + nameW + 4;
            int saveW = 70;
            int loadX = saveX + saveW + 4;
            int loadW = 65;
            int deleteX = loadX + loadW + 4;
            int deleteW = bw - (deleteX - bx);
            this.controls.add(new SettingsScreen.Control("preset_name_row:" + preset, bx, yy, nameW, 27));
            this.controls.add(new SettingsScreen.Control("preset_update:" + preset, saveX, yy, saveW, 27));
            this.controls.add(new SettingsScreen.Control("preset_load:" + preset, loadX, yy, loadW, 27));
            this.controls.add(new SettingsScreen.Control("preset_delete:" + preset, deleteX, yy, deleteW, 27));
            this.rounded(c, bx, yy, nameW, 26, 7, 1612785970);
            String shownPreset = this.field_22793.method_27523(preset, nameW - 18);
            c.method_51439(this.field_22793, ui(shownPreset), bx + 9, yy + 9, -854537, false);
            float saveV = this.hover("preset_update:" + preset, inside(mx, my, saveX, yy, saveW, 26), dt);
            float loadV = this.hover("preset_load:" + preset, inside(mx, my, loadX, yy, loadW, 26), dt);
            float deleteV = this.hover("preset_delete:" + preset, inside(mx, my, deleteX, yy, deleteW, 26), dt);
            this.rounded(c, saveX, yy, saveW, 26, 9, mix(1883062608, -1604623755, saveV));
            c.method_27534(this.field_22793, ui("Сохранить"), saveX + saveW / 2, yy + 9, mixColor(-6641998, -854537, saveV));
            this.rounded(c, loadX, yy, loadW, 26, 9, mix(1882409788, -1606847403, loadV));
            c.method_27534(this.field_22793, ui("Загрузить"), loadX + loadW / 2, yy + 9, mixColor(this.accentGreen(), -854537, loadV));
            this.rounded(c, deleteX, yy, deleteW, 26, 9, mix(-2143670219, -1336786615, deleteV));
            c.method_27534(this.field_22793, ui("Удалить"), deleteX + deleteW / 2, yy + 9, mixColor(-6641998, -854537, deleteV));
            yy += 31;
         }

         if (AnchorMacroClient.CONFIG.presets().isEmpty()) {
            c.method_51439(this.field_22793, ui("Пока нет сохранённых наборов"), bx, yy + 4, -6641998, false);
         }
      } else {
         c.method_27535(this.field_22793, ui("Внешний вид"), bx, yy, -854537);
         c.method_51439(this.field_22793, ui("Подстрой меню под экран"), bx, yy + 19, -6641998, false);
         yy += 48;
         c.method_51439(this.field_22793, ui("Цветовая тема"), bx + 2, yy + 10, -854537, false);
         this.controls.add(new SettingsScreen.Control("gui_theme", bx + 150, yy, bw - 150, 34));
         this.rounded(c, bx + 150, yy, bw - 150, 34, 17, this.softColor());
         int half = (bw - 150) / 2;
         int active = bx + 150 + (AnchorMacroClient.CONFIG.guiTheme == 0 ? 0 : half);
         this.rounded(c, active + 3, yy + 3, half - 6, 28, 14, AnchorMacroClient.CONFIG.guiTheme == 0 ? -802466494 : -800834719);
         c.method_27534(this.field_22793, ui("Мята"), bx + 150 + half / 2, yy + 12, AnchorMacroClient.CONFIG.guiTheme == 0 ? this.accentGreen() : -6641998);
         c.method_27534(
            this.field_22793, ui("Лаванда"), bx + 150 + half + half / 2, yy + 12, AnchorMacroClient.CONFIG.guiTheme == 1 ? this.accentPurple() : -6641998
         );
         yy += 48;
         this.drawSlider(
            c, bx, yy, bw, "Размер меню", "guiScalePercent", AnchorMacroClient.CONFIG.guiScalePercent, 80, 110, "%", this.accentGreen(), mx, my, dt
         );
         yy += 43;
         this.drawSlider(
            c,
            bx,
            yy,
            bw,
            "Непрозрачность панели",
            "guiOpacityPercent",
            AnchorMacroClient.CONFIG.guiOpacityPercent,
            20,
            60,
            "%",
            this.accentGreen(),
            mx,
            my,
            dt
         );
         yy += 43;
         this.drawSlider(
            c, bx, yy, bw, "Скорость анимаций", "guiMotionPercent", AnchorMacroClient.CONFIG.guiMotionPercent, 0, 150, "%", this.accentGreen(), mx, my, dt
         );
         yy += 43;
         this.drawSlider(
            c, bx, yy, bw, "Затемнение игры", "guiBackdropPercent", AnchorMacroClient.CONFIG.guiBackdropPercent, 0, 30, "%", this.accentGreen(), mx, my, dt
         );
      }

      c.method_44380();
   }

   private void drawAnchorDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      this.drawToggle(
         c,
         bx,
         by,
         bw,
         "anchor_enabled",
         "Anchor Macro",
         "Зажми ПКМ с якорем в руке у нужного блока",
         AnchorMacroClient.CONFIG.anchorMacroEnabled,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      this.drawToggle(
         c,
         bx,
         by + 58,
         bw,
         "anchor_return_previous",
         "Возврат к прошлому слоту",
         "Слот, выбранный до переключения на якорь",
         AnchorMacroClient.CONFIG.anchorReturnPreviousSlot,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      boolean instant = AnchorMacroClient.CONFIG.slotDelayTicks == 0
         && AnchorMacroClient.CONFIG.chargeDelayTicks == 0
         && AnchorMacroClient.CONFIG.explodeDelayTicks == 0;
      String note = instant ? "Все задержки 0 тиков · быстрый цикл" : "Задержки применяются к действиям отдельно";
      c.method_51439(this.field_22793, ui(note), bx + 2, by + 112, -6641998, false);
      c.method_51439(this.field_22793, ui("Каждое деление задержки — один тик"), bx + 2, by + 128, -6641998, false);
      int yy = by + 147;
      this.drawSlot(c, bx, yy, bw, "Слот для якоря", "anchor", AnchorMacroClient.CONFIG.anchorSlot, mx, my, dt);
      yy += 38;
      this.drawSlot(c, bx, yy, bw, "Слот светокамня", "glowstone", AnchorMacroClient.CONFIG.glowstoneSlot, mx, my, dt);
      yy += 38;
      this.drawSlot(c, bx, yy, bw, "Слот взрыва / возврата", "totem", AnchorMacroClient.CONFIG.totemSlot, mx, my, dt);
      yy += 45;
      this.drawSlider(
         c, bx, yy, bw, "Светокамень → заряд", "slotDelayTicks", AnchorMacroClient.CONFIG.slotDelayTicks, 0, 20, " т", this.accentGreen(), mx, my, dt
      );
      yy += 43;
      this.drawSlider(
         c, bx, yy, bw, "После зарядки", "chargeDelayTicks", AnchorMacroClient.CONFIG.chargeDelayTicks, 0, 20, " т", this.accentGreen(), mx, my, dt
      );
      yy += 43;
      this.drawSlider(
         c, bx, yy, bw, "Слот взрыва → клик", "explodeDelayTicks", AnchorMacroClient.CONFIG.explodeDelayTicks, 0, 20, " т", this.accentGreen(), mx, my, dt
      );
      this.drawBindRow(c, bx, by + 162 + 114 + 129, bw, "run", "Запустить цикл", mx, my, dt);
      this.drawBindRow(c, bx, by + 195 + 114 + 129, bw, "anchor", "Anchor Macro", mx, my, dt);
      int doubleY = by + 470;
      this.drawToggle(
         c,
         bx,
         doubleY,
         bw,
         "double_anchor_enabled",
         "Double Anchor",
         "После взрыва пытается поставить второй блок в ту же клетку",
         AnchorMacroClient.CONFIG.doubleAnchorEnabled,
         this.accentPurple(),
         mx,
         my,
         dt
      );
      this.drawBindRow(c, bx, doubleY + 57, bw, "double", "Бинд функции", mx, my, dt);
      this.controls.add(new SettingsScreen.Control("double_anchor_type", bx, doubleY + 86, bw, 27));
      float typeHover = this.hover("double_anchor_type", inside(mx, my, bx, doubleY + 86, bw, 27), dt);
      this.rounded(c, bx, doubleY + 86, bw, 26, 10, mix(this.softColor(), -1606728110, typeHover));
      String secondBlock = AnchorMacroClient.CONFIG.doubleAnchorBlockType == 0 ? "Второй якорь · 2 взрыва" : "Обсидиан · замена клетки";
      c.method_27534(this.field_22793, ui(secondBlock), bx + bw / 2, doubleY + 95, -6641998);
      this.drawSlider(
         c,
         bx,
         doubleY + 120,
         bw,
         "Пауза между действиями",
         "doubleAnchorDelayTicks",
         AnchorMacroClient.CONFIG.doubleAnchorDelayTicks,
         0,
         20,
         " т",
         this.accentPurple(),
         mx,
         my,
         dt
      );
      this.drawSlot(c, bx, doubleY + 158, bw, "Слот блока для air place", "doubleAnchor", AnchorMacroClient.CONFIG.doubleAnchorSlot, mx, my, dt);
   }

   private void drawBindRow(class_332 c, int bx, int by, int bw, String id, String label, int mx, int my, float dt) {
      String key = this.awaitingBind != null && this.awaitingBind.equals(id) ? "Нажми клавишу…" : AnchorMacroClient.bindingName(id);
      int modeX = bx + bw - 97;
      this.controls.add(new SettingsScreen.Control("bind:" + id, bx, by, bw - 101, 25));
      this.controls.add(new SettingsScreen.Control("bindmode:" + id, modeX, by, 97, 25));
      float keyHover = this.hover("bind:" + id, inside(mx, my, bx, by, bw - 101, 23), dt);
      float modeHover = this.hover("bindmode:" + id, inside(mx, my, modeX, by, 97, 23), dt);
      this.rounded(c, bx, by, bw - 101, 23, 9, this.awaitingBind != null && this.awaitingBind.equals(id) ? -1204074929 : mix(1612785970, -1606728110, keyHover));
      c.method_51439(this.field_22793, ui(label), bx + 9, by + 7, -854537, false);
      int keyMaxWidth = Math.max(25, bw - 130 - this.field_22793.method_27525(ui(label)));
      String shownKey = this.field_22793.method_27523(key, keyMaxWidth);
      int kw = this.field_22793.method_27525(ui(shownKey));
      c.method_51439(this.field_22793, ui(shownKey), bx + bw - 110 - kw, by + 7, this.accentGreen(), false);
      this.rounded(c, modeX, by, 97, 23, 9, mix(-2144257210, -1337371035, modeHover));
      c.method_27534(this.field_22793, ui(bindModeLabel(AnchorMacroClient.CONFIG.bindMode(id))), modeX + 48, by + 7, mixColor(-6641998, -854537, modeHover));
   }

   private static String bindModeLabel(int mode) {
      return switch (mode) {
         case 1 -> "Удержание";
         case 2 -> "Один раз";
         default -> "Переключатель";
      };
   }

   private void drawAutoTotemDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      this.drawToggle(
         c,
         bx,
         by,
         bw,
         "auto_totem_enabled",
         "Auto Totem",
         "Возвращает тотем в дополнительную руку после срабатывания",
         AnchorMacroClient.CONFIG.autoTotemEnabled,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      int yy = by + 67;
      this.drawBindRow(c, bx, yy, bw, "totem", "Бинд функции", mx, my, dt);
      yy += 34;
      this.drawToggle(
         c,
         bx,
         yy,
         bw,
         "auto_totem_mode",
         "Режим: " + (AnchorMacroClient.CONFIG.autoTotemLegit ? "Легит" : "Быстрый"),
         AnchorMacroClient.CONFIG.autoTotemLegit ? "Работа при открытом инвентаре" : "Обмен через интерфейс игрока",
         AnchorMacroClient.CONFIG.autoTotemLegit,
         this.accentPurple(),
         mx,
         my,
         dt
      );
      yy += 58;
      this.drawSlider(
         c,
         bx,
         yy,
         bw,
         "Задержка после срабатывания",
         "autoTotemDelay",
         AnchorMacroClient.CONFIG.autoTotemDelay,
         0,
         20,
         " × 100 мс",
         this.accentGreen(),
         mx,
         my,
         dt
      );
      yy += 40;
      this.drawToggle(
         c,
         bx,
         yy,
         bw,
         "auto_totem_fill",
         "Заполнять слот хотбара",
         "После восстановления тотема в оффхенде",
         AnchorMacroClient.CONFIG.autoTotemHotbarFill,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      yy += 58;
      this.drawSlot(c, bx, yy, bw, "Слот хотбара", "autoTotem", AnchorMacroClient.CONFIG.autoTotemSlot, mx, my, dt);
      yy += 34;
      this.drawToggle(
         c,
         bx,
         yy,
         bw,
         "auto_totem_close",
         "Закрывать инвентарь",
         "После завершения легит обмена",
         AnchorMacroClient.CONFIG.autoTotemCloseAfter,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      yy += 58;
      this.drawToggle(
         c,
         bx,
         yy,
         bw,
         "auto_totem_human",
         "Случайный предмет",
         "Редкая промежуточная замена при заполнении хотбара",
         AnchorMacroClient.CONFIG.autoTotemHuman,
         this.accentGreen(),
         mx,
         my,
         dt
      );
      yy += 58;
      this.drawSlider(
         c, bx, yy, bw, "Вероятность", "autoTotemHumanPercent", AnchorMacroClient.CONFIG.autoTotemHumanPercent, 0, 30, "%", this.accentGreen(), mx, my, dt
      );
   }

   private void drawCrystalDetail(class_332 c, int bx, int by, int bw, int mx, int my, float dt) {
      this.drawToggle(
         c,
         bx,
         by,
         bw,
         "crystal_enabled",
         "Fast Crystal",
         "Разрешить обработку нажатий мыши",
         AnchorMacroClient.CONFIG.fastCrystalEnabled,
         this.accentPurple(),
         mx,
         my,
         dt
      );
      int yy = by + 67;
      this.controls.add(new SettingsScreen.Control("crystal_mode", bx, yy, bw - 34, 34));
      this.rounded(c, bx, yy, bw - 34, 34, 17, this.softColor());
      int part = (bw - 34) / 2;
      int active = bx + (AnchorMacroClient.CONFIG.crystalMode == 0 ? 0 : part);
      this.rounded(c, active + 3, yy + 3, part - 6, 28, 14, AnchorMacroClient.CONFIG.crystalMode == 0 ? -802466494 : -800834719);
      c.method_27534(this.field_22793, ui("Авто"), bx + part / 2, yy + 12, AnchorMacroClient.CONFIG.crystalMode == 0 ? this.accentGreen() : -6641998);
      c.method_27534(
         this.field_22793, ui("Механика"), bx + part + part / 2, yy + 12, AnchorMacroClient.CONFIG.crystalMode == 1 ? this.accentPurple() : -6641998
      );
      this.showCrystalInfo = this.drawInfo(c, bx + bw - 27, yy + 3, mx, my);
      this.drawSlider(
         c, bx, yy + 53, bw, "Скорость", "crystalsPerSecond", AnchorMacroClient.CONFIG.crystalsPerSecond, 1, 20, " /с", this.accentPurple(), mx, my, dt
      );
      this.drawSlider(
         c, bx, yy + 92, bw, "Разброс", "crystalJitterPercent", AnchorMacroClient.CONFIG.crystalJitterPercent, 0, 80, "%", this.accentPurple(), mx, my, dt
      );
      this.drawToggle(
         c,
         bx,
         yy + 125,
         bw,
         "crystal_shake",
         "Тряска курсора",
         "Мышиное движение при каждом взрыве кристалла",
         AnchorMacroClient.CONFIG.crystalShakeEnabled,
         this.accentPurple(),
         mx,
         my,
         dt
      );
      this.drawSlider(
         c,
         bx,
         yy + 183,
         bw,
         "Сила движения",
         "crystalShakePercent",
         AnchorMacroClient.CONFIG.crystalShakePercent,
         0,
         100,
         "%",
         this.accentPurple(),
         mx,
         my,
         dt
      );
      int descY = yy + 222;
      this.rounded(c, bx, descY, bw, 55, 9, -1875887805);
      String desc = AnchorMacroClient.CONFIG.crystalMode == 0
         ? "Авто: держи ПКМ по кристаллу над обсидианом."
         : "Механика: ЛКМ + ПКМ запускают серию до паузы.";
      c.method_51439(this.field_22793, ui(desc), bx + 12, descY + 13, -854537, false);
      c.method_51439(this.field_22793, ui("Частота ограничена выбранным значением и тиками клиента."), bx + 12, descY + 32, -6641998, false);
      this.drawBindRow(c, bx, yy + 282, bw, "crystal", "Бинд функции", mx, my, dt);
   }

   private boolean drawInfo(class_332 c, int ix, int iy, int mx, int my) {
      this.controls.add(new SettingsScreen.Control("info", ix, iy, 22, 22));
      boolean over = inside(mx, my, ix, iy, 22, 22);
      this.rounded(c, ix, iy, 22, 22, 11, over ? -935442080 : -1607781313);
      c.method_27534(this.field_22793, ui("i"), ix + 11, iy + 6, over ? this.accentPurple() : -6641998);
      return over;
   }

   private void drawCrystalInfoTooltip(class_332 c, int mx, int my, float dt) {
      float fade = this.hover("crystal-info-tooltip", true, dt);
      if (!(fade < 0.08F)) {
         int tw = Math.min(238, Math.max(120, this.field_22789 - 12));
         int th = 52;
         int tx = Math.max(6, Math.min(this.field_22789 - tw - 6, mx + 14));
         int ty = my + th + 18 > this.field_22790 ? Math.max(6, my - th - 12) : my + 12;
         this.rounded(c, tx, ty, tw, th, 10, mix(1581096, -266854360, fade));
         this.roundedOutline(c, tx, ty, tw, th, 10, mix(3819092, -1069922732, fade));
         c.method_51439(
            this.field_22793, ui(this.field_22793.method_27523("Авто · держи ПКМ — мод ставит и взрывает.", tw - 20)), tx + 10, ty + 9, -854537, false
         );
         c.method_51439(this.field_22793, ui(this.field_22793.method_27523("Механика · нажимай ЛКМ и ПКМ сам.", tw - 20)), tx + 10, ty + 23, -854537, false);
         c.method_51439(
            this.field_22793, ui(this.field_22793.method_27523("Только при подходящем кристалле и обсидиане.", tw - 20)), tx + 10, ty + 37, -6641998, false
         );
      }
   }

   private void drawToggle(class_332 c, int bx, int by, int bw, String id, String title, String subtitle, boolean enabled, int color, int mx, int my, float dt) {
      this.controls.add(new SettingsScreen.Control(id, bx, by, bw, 51));
      float hover = this.hover(id, inside(mx, my, bx, by, bw, 51), dt);
      String stateKey = "state:" + id;
      float progress = approach(this.anim.getOrDefault(stateKey, enabled ? 1.0F : 0.0F), enabled ? 1.0F : 0.0F, dt);
      this.anim.put(stateKey, progress);
      this.rounded(c, bx, by, bw, 51, 13, mix(1428434231, -2144059315, hover));
      c.method_27535(this.field_22793, ui(title), bx + 13, by + 10, -854537);
      c.method_51439(this.field_22793, ui(subtitle), bx + 13, by + 27, -6641998, false);
      this.rounded(c, bx + bw - 48, by + 15, 36, 20, 10, mix(-13353658, mix(-13543356, color, 0.32F), progress));
      int knob = bx + bw - 45 + Math.round(14.0F * progress);
      this.rounded(c, knob, by + 18, 14, 14, 7, enabled ? -851976 : -6641998);
   }

   private void drawSlot(class_332 c, int bx, int by, int bw, String label, String key, int slot, int mx, int my, float dt) {
      c.method_51439(this.field_22793, ui(label), bx + 2, by + 9, -854537, false);
      int sw = 94;
      int sx = bx + bw - sw;
      this.drawChip(c, key + "_minus", "‹", sx, by, 25, 26, mx, my, dt);
      this.rounded(c, sx + 31, by, 32, 26, 7, this.softColor());
      c.method_27534(this.field_22793, ui(slot + 1 + ""), sx + 47, by + 8, -854537);
      this.drawChip(c, key + "_plus", "›", sx + 69, by, 25, 26, mx, my, dt);
   }

   private void drawSlider(
      class_332 c, int bx, int by, int bw, String label, String id, int value, int min, int max, String suffix, int color, int mx, int my, float dt
   ) {
      String shown = value + suffix;
      if (id.equals("safeCameraSharpness")) {
         shown = value == 1 ? "ровно" : (value >= 5 ? "резко" : "естественно");
      } else if (id.equals("safeCameraJitter")) {
         shown = "±" + value + "%";
      } else if (id.equals("safeAnchorSpeed") && value <= 5) {
         shown = shown + " ⚠";
      }

      c.method_51439(this.field_22793, ui(label), bx + 2, by, -854537, false);
      c.method_51439(this.field_22793, ui(shown), bx + bw - this.field_22793.method_27525(ui(shown)), by, color, false);
      int barY = by + 23;
      this.controls.add(new SettingsScreen.Control("slider:" + id, bx, barY - 7, bw, 18));
      this.sliderBounds.put(id, new int[]{bx, bw});
      float t = (float)(value - min) / (max - min);
      this.rounded(c, bx, barY, bw, 4, 2, -12958641);
      this.rounded(c, bx, barY, Math.max(4, Math.round(bw * t)), 4, 2, color);
      int knob = bx + Math.round((bw - 8) * t);
      this.rounded(c, knob - 2, barY - 3, 12, 12, 6, color);
   }

   private void drawChip(class_332 c, String id, String text, int cx, int cy, int cw, int ch, int mx, int my, float dt) {
      this.controls.add(new SettingsScreen.Control(id, cx, cy, cw, ch));
      float v = this.hover(id, inside(mx, my, cx, cy, cw, ch), dt);
      this.rounded(c, cx, cy, cw, ch, 7, mix(-1474221774, -801355434, v));
      c.method_27534(this.field_22793, ui(text), cx + cw / 2, cy + 8, -854537);
   }

   private void drawFooter(class_332 c, int px, int py, int pw, int ph, int mx, int my, float dt) {
      c.method_25294(px + 16, py + ph - 37, px + pw - 16, py + ph - 36, 1429882452);
      String footnote = this.guiSettings ? "Колесо · скролл" : (this.detail ? "Бинды · Controls" : "F6–F10 · Controls");
      c.method_51439(this.field_22793, ui(footnote), px + 20, py + ph - 24, -6641998, false);
      if (!this.guiSettings) {
         this.controls.add(new SettingsScreen.Control("gui", px + pw - 174, py + ph - 31, 70, 22));
         float settingsHover = this.hover("gui", inside(mx, my, px + pw - 174, py + ph - 31, 70, 22), dt);
         this.rounded(c, px + pw - 174, py + ph - 31, 70, 22, 8, mix(-1523960511, -801355434, settingsHover));
         c.method_27534(this.field_22793, ui("Вид"), px + pw - 139, py + ph - 24, -854537);
      }

      this.controls.add(new SettingsScreen.Control("close", px + pw - 92, py + ph - 31, 76, 22));
      float v = this.hover("close", inside(mx, my, px + pw - 92, py + ph - 31, 76, 22), dt);
      this.rounded(c, px + pw - 92, py + ph - 31, 76, 22, 8, mix(-1523954885, -532974507, v));
      c.method_27534(this.field_22793, ui("Готово"), px + pw - 54, py + ph - 24, -854537);
   }

   private void rounded(class_332 c, int x, int y, int w, int h, int r, int color) {
      if (w > 0 && h > 0) {
         r = Math.max(1, Math.min(r, Math.min(w, h) / 2));
         c.method_25294(x + r, y, x + w - r, y + h, color);
         c.method_25294(x, y + r, x + r, y + h - r, color);
         c.method_25294(x + w - r, y + r, x + w, y + h - r, color);

         for (int i = 0; i < r; i++) {
            int span = (int)Math.sqrt(r * r - (r - i - 1) * (r - i - 1));
            c.method_25294(x + r - span, y + i, x + r, y + i + 1, color);
            c.method_25294(x + w - r, y + i, x + w - r + span, y + i + 1, color);
            c.method_25294(x + r - span, y + h - i - 1, x + r, y + h - i, color);
            c.method_25294(x + w - r, y + h - i - 1, x + w - r + span, y + h - i, color);
         }
      }
   }

   private void roundedOutline(class_332 c, int x, int y, int w, int h, int r, int color) {
      c.method_25294(x + r, y, x + w - r, y + 1, color);
      c.method_25294(x + r, y + h - 1, x + w - r, y + h, color);
      c.method_25294(x, y + r, x + 1, y + h - r, color);
      c.method_25294(x + w - 1, y + r, x + w, y + h - r, color);
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      if (this.closing) {
         return true;
      } else {
         double mx = click.comp_4798() - this.pageOffset;
         double my = click.comp_4799();
         if (click.method_74245() != 0) {
            return super.method_25402(click, doubled);
         } else {
            for (SettingsScreen.Control control : this.controls) {
               if (control.hit(mx, my) && this.isControlVisible(control, my)) {
                  String var9 = control.id;
                  switch (var9) {
                     case "drag":
                        this.draggingPanel = true;
                        this.dragX = mx - this.x;
                        this.dragY = my - this.y;
                        return true;
                     case "filter:0":
                        this.moduleFilter = 0;
                        this.scroll = 0;
                        return true;
                     case "filter:1":
                        this.moduleFilter = 1;
                        this.scroll = 0;
                        return true;
                     case "filter:2":
                        this.moduleFilter = 2;
                        this.scroll = 0;
                        return true;
                     case "anchor":
                        this.selectedFunction = 0;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "safe_anchor":
                        this.selectedFunction = 1;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "crystal":
                        this.selectedFunction = 2;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "triggerbot":
                        this.selectedFunction = 3;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "block_esp":
                        this.selectedFunction = 4;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "auto_totem":
                        this.selectedFunction = 5;
                        this.detail = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "back":
                        this.detail = false;
                        this.scroll = 0;
                        this.beginPageTransition(-1);
                        return true;
                     case "gui":
                        this.guiSettingsFromDetail = this.detail;
                        this.guiSettings = true;
                        this.scroll = 0;
                        this.beginPageTransition(1);
                        return true;
                     case "gui_back":
                        this.guiSettings = false;
                        this.detail = this.guiSettingsFromDetail;
                        this.scroll = 0;
                        this.beginPageTransition(-1);
                        return true;
                     case "gui_section:0":
                        this.guiSection = 0;
                        this.scroll = 0;
                        this.awaitingBind = null;
                        return true;
                     case "gui_section:1":
                        this.guiSection = 1;
                        this.scroll = 0;
                        this.awaitingBind = null;
                        return true;
                     case "gui_section:2":
                        this.guiSection = 2;
                        this.scroll = 0;
                        this.awaitingBind = null;
                        return true;
                     case "preset_save":
                        if (this.presetNameField != null && !this.presetNameField.method_1882().isBlank()) {
                           AnchorMacroClient.CONFIG.savePreset(this.presetNameField.method_1882());
                        }

                        return true;
                     case "preset_name":
                        if (this.presetNameField != null) {
                           this.presetNameField.method_25365(true);
                           this.presetNameField.method_25402(click, doubled);
                        }

                        return true;
                     case "close":
                        this.method_25419();
                        return true;
                     case "anchor_enabled":
                        AnchorMacroClient.CONFIG.anchorMacroEnabled = !AnchorMacroClient.CONFIG.anchorMacroEnabled;
                        if (!AnchorMacroClient.CONFIG.anchorMacroEnabled) {
                           AnchorMacroClient.cancelMacro("Anchor Macro выключен");
                        }

                        save();
                        return true;
                     case "anchor_return_previous":
                        AnchorMacroClient.CONFIG.anchorReturnPreviousSlot = !AnchorMacroClient.CONFIG.anchorReturnPreviousSlot;
                        save();
                        return true;
                     case "safe_anchor_enabled":
                        AnchorMacroClient.CONFIG.safeAnchorEnabled = !AnchorMacroClient.CONFIG.safeAnchorEnabled;
                        if (!AnchorMacroClient.CONFIG.safeAnchorEnabled) {
                           AnchorMacroClient.cancelMacro("Safe Anchor выключен");
                        }

                        save();
                        return true;
                     case "crystal_enabled":
                        AnchorMacroClient.CONFIG.fastCrystalEnabled = !AnchorMacroClient.CONFIG.fastCrystalEnabled;
                        save();
                        return true;
                     case "crystal_shake":
                        AnchorMacroClient.CONFIG.crystalShakeEnabled = !AnchorMacroClient.CONFIG.crystalShakeEnabled;
                        save();
                        return true;
                     case "triggerbot_enabled":
                        AnchorMacroClient.CONFIG.triggerbotEnabled = !AnchorMacroClient.CONFIG.triggerbotEnabled;
                        save();
                        return true;
                     case "block_esp_enabled":
                        AnchorMacroClient.CONFIG.blockEspEnabled = !AnchorMacroClient.CONFIG.blockEspEnabled;
                        save();
                        return true;
                     case "auto_totem_enabled":
                        AnchorMacroClient.CONFIG.autoTotemEnabled = !AnchorMacroClient.CONFIG.autoTotemEnabled;
                        save();
                        return true;
                     case "auto_totem_mode":
                        AnchorMacroClient.CONFIG.autoTotemLegit = !AnchorMacroClient.CONFIG.autoTotemLegit;
                        save();
                        return true;
                     case "auto_totem_fill":
                        AnchorMacroClient.CONFIG.autoTotemHotbarFill = !AnchorMacroClient.CONFIG.autoTotemHotbarFill;
                        save();
                        return true;
                     case "auto_totem_close":
                        AnchorMacroClient.CONFIG.autoTotemCloseAfter = !AnchorMacroClient.CONFIG.autoTotemCloseAfter;
                        save();
                        return true;
                     case "auto_totem_human":
                        AnchorMacroClient.CONFIG.autoTotemHuman = !AnchorMacroClient.CONFIG.autoTotemHuman;
                        save();
                        return true;
                     case "double_anchor_enabled":
                        AnchorMacroClient.CONFIG.doubleAnchorEnabled = !AnchorMacroClient.CONFIG.doubleAnchorEnabled;
                        save();
                        return true;
                     case "double_anchor_type":
                        AnchorMacroClient.CONFIG.doubleAnchorBlockType = 1 - AnchorMacroClient.CONFIG.doubleAnchorBlockType;
                        save();
                        return true;
                     case "safe_block_type":
                        AnchorMacroClient.CONFIG.safeAnchorBlockType = mx >= control.x + control.w / 2 ? 1 : 0;
                        save();
                        return true;
                     case "esp_target":
                        AnchorMacroClient.CONFIG.blockEspTarget = Math.min(2, Math.max(0, (int)((mx - control.x) / (control.w / 3.0))));
                        save();
                        return true;
                     case "crystal_mode":
                        AnchorMacroClient.CONFIG.crystalMode = mx >= control.x + control.w / 2 ? 1 : 0;
                        save();
                        return true;
                     case "gui_theme":
                        AnchorMacroClient.CONFIG.guiTheme = mx >= control.x + control.w / 2 ? 1 : 0;
                        save();
                        return true;
                     case "info":
                        return true;
                  }

                  if (control.id.startsWith("bind:")) {
                     if (this.presetNameField != null) {
                        this.presetNameField.method_25365(false);
                     }

                     this.awaitingBind = control.id.substring(5);
                     return true;
                  }

                  if (control.id.startsWith("bindmode:")) {
                     String id = control.id.substring(9);
                     AnchorMacroClient.CONFIG.setBindMode(id, (AnchorMacroClient.CONFIG.bindMode(id) + 1) % 3);
                     save();
                     return true;
                  }

                  if (control.id.startsWith("preset_load:")) {
                     if (AnchorMacroClient.CONFIG.loadPreset(control.id.substring(12))) {
                        AnchorMacroClient.refreshBindings();
                     }

                     return true;
                  }

                  if (control.id.startsWith("preset_update:")) {
                     AnchorMacroClient.CONFIG.savePreset(control.id.substring(14));
                     return true;
                  }

                  if (control.id.startsWith("preset_delete:")) {
                     AnchorMacroClient.CONFIG.deletePreset(control.id.substring(14));
                     return true;
                  }

                  if (control.id.startsWith("slider:")) {
                     String key = control.id.substring(7);
                     this.activeSlider = this.slider(key);
                     int[] bounds = this.sliderBounds.get(key);
                     if (bounds != null) {
                        this.sliderX = bounds[0];
                        this.sliderW = bounds[1];
                     }

                     this.draggingSlider = true;
                     this.setSlider(mx);
                     return true;
                  }

                  if (control.id.endsWith("_minus") || control.id.endsWith("_plus")) {
                     this.changeSlot(control.id);
                     save();
                     return true;
                  }
               }
            }

            return super.method_25402(click, doubled);
         }
      }
   }

   public boolean method_25404(class_11908 input) {
      if (this.presetNameField != null && this.presetNameField.method_25370() && this.presetNameField.method_25404(input)) {
         return true;
      } else if (this.awaitingBind == null) {
         return super.method_25404(input);
      } else if (input.comp_4795() == 256) {
         AnchorMacroClient.rebind(this.awaitingBind, -1);
         this.awaitingBind = null;
         return true;
      } else {
         int key = input.comp_4795() == 259 ? -1 : input.comp_4795();
         if (key >= 0 || key == -1) {
            AnchorMacroClient.rebind(this.awaitingBind, key);
            this.awaitingBind = null;
         }

         return true;
      }
   }

   public boolean method_25400(class_11905 input) {
      return this.presetNameField != null && this.presetNameField.method_25370() && this.presetNameField.method_25400(input) ? true : super.method_25400(input);
   }

   public boolean method_25403(class_11909 click, double dx, double dy) {
      if (this.draggingPanel) {
         this.x = (int)(click.comp_4798() - this.pageOffset - this.dragX);
         this.y = (int)(click.comp_4799() - this.dragY);
         return true;
      } else if (this.draggingSlider && this.activeSlider != null) {
         this.setSlider(click.comp_4798() - this.pageOffset);
         return true;
      } else {
         return super.method_25403(click, dx, dy);
      }
   }

   public boolean method_25406(class_11909 click) {
      this.draggingPanel = false;
      if (this.draggingSlider) {
         this.draggingSlider = false;
         this.activeSlider = null;
         save();
         return true;
      } else {
         return super.method_25406(click);
      }
   }

   public boolean method_25401(double mx, double my, double horizontal, double vertical) {
      int maxScroll = this.maxScroll();
      if (maxScroll > 0 && mx >= this.x && mx <= this.x + this.w && my >= this.y + 50 && my <= this.y + this.h - 40) {
         this.scroll = Math.max(0, Math.min(maxScroll, this.scroll + (vertical < 0.0 ? 22 : -22)));
         return true;
      } else {
         return super.method_25401(mx, my, horizontal, vertical);
      }
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      if (!this.closing) {
         save();
         this.closing = true;
         this.closingAt = System.nanoTime();
      }
   }

   private SettingsScreen.Slider slider(String id) {
      return switch (id) {
         case "slotDelayTicks" -> new SettingsScreen.Slider(0, 20, v -> AnchorMacroClient.CONFIG.slotDelayTicks = v);
         case "chargeDelayTicks" -> new SettingsScreen.Slider(0, 20, v -> AnchorMacroClient.CONFIG.chargeDelayTicks = v);
         case "explodeDelayTicks" -> new SettingsScreen.Slider(0, 20, v -> AnchorMacroClient.CONFIG.explodeDelayTicks = v);
         case "crystalJitterPercent" -> new SettingsScreen.Slider(0, 80, v -> AnchorMacroClient.CONFIG.crystalJitterPercent = v);
         case "guiScalePercent" -> new SettingsScreen.Slider(80, 110, v -> AnchorMacroClient.CONFIG.guiScalePercent = v);
         case "guiOpacityPercent" -> new SettingsScreen.Slider(20, 60, v -> AnchorMacroClient.CONFIG.guiOpacityPercent = v);
         case "guiMotionPercent" -> new SettingsScreen.Slider(0, 150, v -> AnchorMacroClient.CONFIG.guiMotionPercent = v);
         case "guiBackdropPercent" -> new SettingsScreen.Slider(0, 30, v -> AnchorMacroClient.CONFIG.guiBackdropPercent = v);
         case "crystalShakePercent" -> new SettingsScreen.Slider(0, 100, v -> AnchorMacroClient.CONFIG.crystalShakePercent = v);
         case "triggerbotDelayMs" -> new SettingsScreen.Slider(50, 500, v -> AnchorMacroClient.CONFIG.triggerbotDelayMs = v);
         case "blockEspRange" -> new SettingsScreen.Slider(6, 32, v -> AnchorMacroClient.CONFIG.blockEspRange = v);
         case "safeAnchorSpeed" -> new SettingsScreen.Slider(1, 30, v -> AnchorMacroClient.CONFIG.safeAnchorSpeed = v);
         case "safeCameraSpeed" -> new SettingsScreen.Slider(50, 250, v -> AnchorMacroClient.CONFIG.safeCameraSpeed = v);
         case "safeCameraSharpness" -> new SettingsScreen.Slider(1, 6, v -> AnchorMacroClient.CONFIG.safeCameraSharpness = v);
         case "safeCameraArc" -> new SettingsScreen.Slider(0, 100, v -> AnchorMacroClient.CONFIG.safeCameraArc = v);
         case "safeCameraJitter" -> new SettingsScreen.Slider(0, 50, v -> AnchorMacroClient.CONFIG.safeCameraJitter = v);
         case "safeCameraReaction" -> new SettingsScreen.Slider(0, 100, v -> AnchorMacroClient.CONFIG.safeCameraReaction = v);
         case "safeCameraDeadzone" -> new SettingsScreen.Slider(1, 10, v -> AnchorMacroClient.CONFIG.safeCameraDeadzone = v);
         case "doubleAnchorDelayTicks" -> new SettingsScreen.Slider(0, 20, v -> AnchorMacroClient.CONFIG.doubleAnchorDelayTicks = v);
         case "autoTotemDelay" -> new SettingsScreen.Slider(0, 20, v -> AnchorMacroClient.CONFIG.autoTotemDelay = v);
         case "autoTotemHumanPercent" -> new SettingsScreen.Slider(0, 30, v -> AnchorMacroClient.CONFIG.autoTotemHumanPercent = v);
         default -> new SettingsScreen.Slider(1, 20, v -> AnchorMacroClient.CONFIG.crystalsPerSecond = v);
      };
   }

   private void setSlider(double mx) {
      if (this.activeSlider != null) {
         double t = Math.max(0.0, Math.min(1.0, (mx - this.sliderX) / Math.max(1, this.sliderW)));
         this.activeSlider.setter.accept(this.activeSlider.min + (int)Math.round(t * (this.activeSlider.max - this.activeSlider.min)));
      }
   }

   private void changeSlot(String id) {
      int d = id.endsWith("_plus") ? 1 : 8;
      String var3 = id.substring(0, id.indexOf(95));
      switch (var3) {
         case "anchor":
            AnchorMacroClient.CONFIG.anchorSlot = (AnchorMacroClient.CONFIG.anchorSlot + d) % 9;
            break;
         case "glowstone":
            AnchorMacroClient.CONFIG.glowstoneSlot = (AnchorMacroClient.CONFIG.glowstoneSlot + d) % 9;
            break;
         case "totem":
            AnchorMacroClient.CONFIG.totemSlot = (AnchorMacroClient.CONFIG.totemSlot + d) % 9;
            break;
         case "obsidian":
            AnchorMacroClient.CONFIG.obsidianSlot = (AnchorMacroClient.CONFIG.obsidianSlot + d) % 9;
            break;
         case "safeGlowstone":
            AnchorMacroClient.CONFIG.safeGlowstoneSlot = (AnchorMacroClient.CONFIG.safeGlowstoneSlot + d) % 9;
            break;
         case "safeBoom":
            AnchorMacroClient.CONFIG.safeBoomSlot = (AnchorMacroClient.CONFIG.safeBoomSlot + d) % 9;
            break;
         case "safeObsidian":
            AnchorMacroClient.CONFIG.safeObsidianSlot = (AnchorMacroClient.CONFIG.safeObsidianSlot + d) % 9;
            break;
         case "doubleAnchor":
            AnchorMacroClient.CONFIG.doubleAnchorSlot = (AnchorMacroClient.CONFIG.doubleAnchorSlot + d) % 9;
            break;
         case "autoTotem":
            AnchorMacroClient.CONFIG.autoTotemSlot = (AnchorMacroClient.CONFIG.autoTotemSlot + d) % 9;
      }
   }

   private String title() {
      if (this.guiSettings) {
         return this.guiSection == 2 ? "Конфиги" : "Внешний вид";
      } else {
         return switch (this.selectedFunction) {
            case 0 -> "Anchor Macro";
            case 1 -> "Safe Anchor";
            case 2 -> "Fast Crystal";
            case 3 -> "Triggerbot";
            case 4 -> "Block ESP";
            case 5 -> "Auto Totem";
            default -> "Функция";
         };
      }
   }

   private boolean moduleEnabled(String id) {
      return switch (id) {
         case "anchor" -> AnchorMacroClient.CONFIG.anchorMacroEnabled;
         case "safe_anchor" -> AnchorMacroClient.CONFIG.safeAnchorEnabled;
         case "crystal" -> AnchorMacroClient.CONFIG.fastCrystalEnabled;
         case "triggerbot" -> AnchorMacroClient.CONFIG.triggerbotEnabled;
         case "block_esp" -> AnchorMacroClient.CONFIG.blockEspEnabled;
         case "auto_totem" -> AnchorMacroClient.CONFIG.autoTotemEnabled;
         default -> false;
      };
   }

   private int maxScroll() {
      int viewport = Math.max(0, this.h - (!this.detail && !this.guiSettings ? 111 : 110));
      return Math.max(0, this.scrollContentHeight() - viewport);
   }

   private int scrollContentHeight() {
      if (this.detail) {
         return switch (this.selectedFunction) {
            case 0 -> 670;
            case 1 -> 450;
            case 2 -> 390;
            case 3 -> 180;
            case 4 -> 230;
            case 5 -> 490;
            default -> 200;
         };
      } else if (this.guiSettings) {
         return this.guiSection == 2 ? Math.max(300, 220 + AnchorMacroClient.CONFIG.presets().size() * 31) : 310;
      } else {
         return 26 + Math.max(0, this.moduleCount() - 1) * 26;
      }
   }

   private int moduleCount() {
      return this.moduleFilter == 0 ? 6 : (this.moduleFilter == 1 ? 5 : 1);
   }

   private static int moduleColumns(int panelWidth) {
      return panelWidth >= 460 ? 2 : 1;
   }

   private void drawScrollbar(class_332 c, int px, int py, int pw, int ph) {
      int max = this.maxScroll();
      if (max > 0) {
         int top = py + 62;
         int bottom = py + ph - (!this.detail && !this.guiSettings ? 47 : 48);
         int trackHeight = Math.max(1, bottom - top);
         int viewport = Math.max(1, trackHeight);
         int content = Math.max(viewport, this.scrollContentHeight());
         int thumbHeight = Math.max(18, trackHeight * viewport / content);
         int thumbY = top + (trackHeight - thumbHeight) * this.scroll / max;
         this.rounded(c, px + pw - 12, top, 3, trackHeight, 2, 1430474072);
         this.rounded(c, px + pw - 13, thumbY, 5, thumbHeight, 2, -1263880768);
      }
   }

   private boolean isControlVisible(SettingsScreen.Control control, double mouseY) {
      if (!this.detail && !this.guiSettings) {
         boolean card = control.id.equals("anchor")
            || control.id.equals("safe_anchor")
            || control.id.equals("crystal")
            || control.id.equals("triggerbot")
            || control.id.equals("block_esp")
            || control.id.equals("auto_totem");
         return !card
            ? true
            : mouseY >= this.y + 62 && mouseY < this.y + this.h - 47 && control.y + control.h > this.y + 62 && control.y < this.y + this.h - 47;
      } else {
         return !control.id.equals("back") && !control.id.equals("gui_back")
            ? control.y + control.h > this.y + 62 && control.y < this.y + this.h - 48 && mouseY >= this.y + 62 && mouseY < this.y + this.h - 48
            : true;
      }
   }

   private static class_2561 ui(String value) {
      return class_2561.method_43470(value).method_10862(class_2583.field_24360.method_27704(new class_11721(class_2960.method_60655("anchor_macro", "ui"))));
   }

   private static void save() {
      AnchorMacroClient.CONFIG.save();
   }

   private void beginPageTransition(int direction) {
      this.pageDirection = direction;
      this.pageTransitionAt = System.nanoTime();
   }

   private int accentGreen() {
      return AnchorMacroClient.CONFIG.guiTheme == 0 ? -9117532 : -4741633;
   }

   private int accentPurple() {
      return AnchorMacroClient.CONFIG.guiTheme == 0 ? -4741633 : -8201752;
   }

   private int softColor() {
      return AnchorMacroClient.CONFIG.guiTheme == 0 ? 1612785970 : 1613113652;
   }

   private float hover(String key, boolean target, float dt) {
      float v = this.anim.getOrDefault(key, 0.0F);
      v = approach(v, target ? 1.0F : 0.0F, dt);
      this.anim.put(key, v);
      return v;
   }

   private static float approach(float a, float b, float dt) {
      return a + (b - a) * Math.min(1.0F, dt * 13.0F);
   }

   private static float ease(float t) {
      return 1.0F - (float)Math.pow(1.0F - t, 3.0);
   }

   private static boolean inside(int mx, int my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   private static int mix(int a, int b, float t) {
      int aa = a >>> 24 & 0xFF;
      int ar = a >>> 16 & 0xFF;
      int ag = a >>> 8 & 0xFF;
      int ab = a & 0xFF;
      int ba = b >>> 24 & 0xFF;
      int br = b >>> 16 & 0xFF;
      int bg = b >>> 8 & 0xFF;
      int bb = b & 0xFF;
      return (int)(aa + (ba - aa) * t) << 24 | (int)(ar + (br - ar) * t) << 16 | (int)(ag + (bg - ag) * t) << 8 | (int)(ab + (bb - ab) * t);
   }

   private static int mixColor(int a, int b, float t) {
      return mix(a, b, t);
   }

   private record Control(String id, int x, int y, int w, int h) {
      boolean hit(double mx, double my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }
   }

   private record Slider(int min, int max, IntConsumer setter) {
   }
}
