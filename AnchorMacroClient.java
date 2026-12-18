package dev.anchormacro;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.StartMain;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_490;
import net.minecraft.class_4969;
import net.minecraft.class_746;
import net.minecraft.class_3675.class_307;
import org.lwjgl.glfw.GLFW;

public final class AnchorMacroClient implements ClientModInitializer {
   public static final String MOD_ID = "anchor_macro";
   public static final ModConfig CONFIG = new ModConfig();
   private static final Map<String, Boolean> BIND_KEY_STATES = new HashMap<>();
   private static boolean macroKeyWasDown;
   private static long triggerbotNextAttackAt;
   private static long tickCounter;
   private static long lastCrystalAttackNanos;
   private static String status = "Готово к работе";
   private static class_1937 trackedWorld;
   private static final Set<class_2338> OWNED_ANCHORS = new HashSet<>();
   private static final Map<class_2338, Long> PENDING_ANCHORS = new HashMap<>();
   private static AnchorMacroClient.MacroState macroState = AnchorMacroClient.MacroState.IDLE;
   private static class_2338 macroTarget;
   private static int stateTicks;
   private static boolean macroShouldRestoreSlot;
   private static boolean leftMouseWasDown;
   private static boolean rightMouseWasDown;
   private static class_2338 mechanicalCrystalBase;
   private static long mechanicalInputAt;
   private static long lastPhysicalLeftAt;
   private static long lastPhysicalRightAt;
   private static long nextCrystalActionAt;
   private static boolean crystalNeedsAttack;
   private static class_2338 autoCrystalBase;
   private static boolean customBlockInteraction;
   private static long crystalShakeStartedAt;
   private static boolean anchorPlacementConsumed;
   private static int macroReturnSlot;
   private static int trackedSelectedSlot = -1;
   private static int slotBeforeCurrent = -1;
   private static boolean chargeAttemptSent;
   private static int chargeAttempts;
   private static int chargeConfirmTicks;
   private static AnchorMacroClient.SafePlan safePlan;
   private static int safeChargeClicks;
   private static int safeActionCooldown;
   private static long safeChainStartedAt;
   private static long safeAimSince;
   private static long safeAimRetryAt;
   private static boolean safeFlicking;
   private static Runnable safeFlickAction;
   private static float safeFromYaw;
   private static float safeFromPitch;
   private static float safeToYaw;
   private static float safeToPitch;
   private static float safeArc;
   private static float safeLastYaw;
   private static float safeLastPitch;
   private static long safeFlickStartedAt;
   private static long safeFlickDurationNanos;
   private static long nextShakeSampleAt;
   private static float shakeTargetYaw;
   private static float shakeTargetPitch;
   private static float shakeLastYaw;
   private static float shakeLastPitch;
   private static boolean lastOffhandTotem;
   private static boolean autoTotemHumanUsed;
   private static boolean autoTotemWarned;
   private static boolean autoTotemPending;
   private static long autoTotemNextActionAt;
   private static class_2338 doubleAnchorTarget;
   private static int doubleAnchorStage;
   private static int doubleAnchorWait;
   private static int doubleAnchorPause;
   private static int doubleAnchorReturnSlot = -1;
   private static int doubleAnchorLastSlot = -1;
   private static boolean doubleAnchorChargeSent;
   private static final Set<String> ONE_SHOT_BINDINGS = new HashSet<>();
   private static final Map<String, Long> ONE_SHOT_DEADLINES = new HashMap<>();
   private static long safePreviousFrameAt;

   public void onInitializeClient() {
      CONFIG.load();
      ClientTickEvents.END_CLIENT_TICK.register(AnchorMacroClient::tick);
      HudRenderCallback.EVENT.register((HudRenderCallback)(drawContext, tickCounter) -> {
         class_310 client = class_310.method_1551();
         tickFastCrystal(client);
         renderSafeAnchorIndicator(drawContext, client);
      });
      WorldRenderEvents.START_MAIN.register((StartMain)context -> {
         class_310 client = class_310.method_1551();
         updateSafeCamera(client);
         tickCrystalCursorJitter(client);
      });
      WorldRenderEvents.AFTER_ENTITIES.register(BlockEspRenderer::render);
   }

   public static void rebind(String id, int key) {
      switch (id) {
         case "run":
            CONFIG.runMacroKey = key;
            break;
         case "anchor":
            CONFIG.anchorKey = key;
            break;
         case "safe":
            CONFIG.safeAnchorKey = key;
            break;
         case "crystal":
            CONFIG.crystalKey = key;
            break;
         case "triggerbot":
            CONFIG.triggerbotKey = key;
            break;
         case "esp":
            CONFIG.blockEspKey = key;
            break;
         case "totem":
            CONFIG.autoTotemKey = key;
            break;
         case "double":
            CONFIG.doubleAnchorKey = key;
            break;
         default:
            return;
      }

      BIND_KEY_STATES.remove(id);
      CONFIG.save();
   }

   public static void refreshBindings() {
      BIND_KEY_STATES.clear();
   }

   public static String bindingName(String id) {
      int key = switch (id) {
         case "run" -> CONFIG.runMacroKey;
         case "anchor" -> CONFIG.anchorKey;
         case "safe" -> CONFIG.safeAnchorKey;
         case "crystal" -> CONFIG.crystalKey;
         case "triggerbot" -> CONFIG.triggerbotKey;
         case "esp" -> CONFIG.blockEspKey;
         case "totem" -> CONFIG.autoTotemKey;
         case "double" -> CONFIG.doubleAnchorKey;
         default -> -1;
      };
      return key < 0 ? "—" : class_307.field_1668.method_1447(key).method_27445().getString();
   }

   public static void onAnchorPlacementAttempt(class_2338 placementPos) {
      if (CONFIG.anchorMacroEnabled && placementPos != null) {
         PENDING_ANCHORS.put(immutable(placementPos), tickCounter + 40L);
         anchorPlacementConsumed = true;
      }
   }

   public static void consumeAnchorPlacement() {
      if (CONFIG.anchorMacroEnabled) {
         anchorPlacementConsumed = true;
      }
   }

   public static void onMouseButton(int button, int action) {
      if (button == 1) {
         if (action == 1 && macroState == AnchorMacroClient.MacroState.IDLE && PENDING_ANCHORS.isEmpty()) {
            anchorPlacementConsumed = false;
         }

         if (action == 0) {
            return;
         }
      }

      if (action == 1) {
         class_310 client = class_310.method_1551();
         if (client.field_1755 == null) {
            long now = System.nanoTime();
            if (button == 0) {
               lastPhysicalLeftAt = now;
            }

            if (button == 1) {
               lastPhysicalRightAt = now;
            }

            if (lastPhysicalLeftAt > 0L && lastPhysicalRightAt > 0L && Math.abs(lastPhysicalLeftAt - lastPhysicalRightAt) <= 400000000L) {
               mechanicalInputAt = now;
            }
         }
      }
   }

   public static String getStatus() {
      return macroState != AnchorMacroClient.MacroState.IDLE && stateTicks > 0 ? status + " · " + stateTicks + " т" : status;
   }

   private static void renderSafeAnchorIndicator(class_332 context, class_310 client) {
      if (client.field_1724 != null && client.field_1687 != null && client.field_1755 == null) {
         boolean enabled = CONFIG.safeAnchorEnabled;
         String label = enabled ? "SAFE  ON" : "SAFE  OFF";
         int color = enabled ? -7348046 : -6641998;
         int textWidth = client.field_1772.method_1727(label);
         int x = 8;
         int y = 8;
         int width = textWidth + 18;
         int height = 16;
         context.method_25294(x, y, x + width, y + height, -1609031640);
         context.method_25294(x, y + 3, x + 2, y + height - 3, color);
         context.method_25303(client.field_1772, label, x + 8, y + 4, color);
      }
   }

   public static float getCrystalShake() {
      if (CONFIG.crystalShakeEnabled && CONFIG.crystalShakePercent > 0 && crystalShakeStartedAt != 0L) {
         long age = System.nanoTime() - crystalShakeStartedAt;
         if (age >= 0L && age < 420000000L) {
            float envelope = 1.0F - (float)age / 4.2E8F;
            return envelope * Math.max(0, Math.min(100, CONFIG.crystalShakePercent)) / 100.0F;
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private static void tickCrystalCursorJitter(class_310 client) {
      if (client.field_1724 != null) {
         float strength = client.field_1755 == null ? getCrystalShake() : 0.0F;
         if (!(strength <= 0.001F)) {
            long now = System.nanoTime();
            if (now >= nextShakeSampleAt) {
               shakeTargetYaw = (float)ThreadLocalRandom.current().nextDouble(-0.55, 0.55) * strength;
               shakeTargetPitch = (float)ThreadLocalRandom.current().nextDouble(-0.22, 0.22) * strength;
               long gap = ThreadLocalRandom.current().nextLong(24000000L, 51000000L);
               nextShakeSampleAt = now + gap;
               float yawDelta = shakeTargetYaw - shakeLastYaw;
               float pitchDelta = shakeTargetPitch - shakeLastPitch;
               shakeLastYaw = shakeTargetYaw;
               shakeLastPitch = shakeTargetPitch;
               client.field_1724.method_5872(yawDelta / 0.15, pitchDelta / 0.15);
            }
         } else {
            if (shakeTargetYaw != 0.0F || shakeTargetPitch != 0.0F) {
               client.field_1724.method_5872(-shakeTargetYaw / 0.15, -shakeTargetPitch / 0.15);
            }

            shakeTargetPitch = 0.0F;
            shakeTargetYaw = 0.0F;
            shakeLastPitch = 0.0F;
            shakeLastYaw = 0.0F;
            nextShakeSampleAt = 0L;
         }
      }
   }

   public static boolean shouldSuppressVanillaBlockUse() {
      if (customBlockInteraction) {
         return false;
      } else if (macroState != AnchorMacroClient.MacroState.IDLE) {
         return true;
      } else if (!CONFIG.anchorMacroEnabled || !anchorPlacementConsumed && PENDING_ANCHORS.isEmpty()) {
         class_310 client = class_310.method_1551();
         return CONFIG.fastCrystalEnabled
            && CONFIG.crystalMode == 0
            && client.field_1724 != null
            && client.field_1690.field_1904.method_1434()
            && client.field_1724.method_6047().method_31574(class_1802.field_8301)
            && client.field_1687 != null
            && crystalBaseUnderCrosshair(client) != null;
      } else {
         return true;
      }
   }

   public static void cancelMacro(String reason) {
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && macroShouldRestoreSlot) {
         client.field_1724.method_31548().method_61496(Math.max(0, Math.min(8, macroReturnSlot)));
      }

      macroState = AnchorMacroClient.MacroState.IDLE;
      macroTarget = null;
      safePlan = null;
      stateTicks = 0;
      macroShouldRestoreSlot = false;
      safeFlicking = false;
      safeFlickAction = null;
      safeChainStartedAt = 0L;
      status = reason;
   }

   private static void tick(class_310 client) {
      tickCounter++;
      if (client.field_1687 != trackedWorld) {
         trackedWorld = client.field_1687;
         OWNED_ANCHORS.clear();
         PENDING_ANCHORS.clear();
         doubleAnchorTarget = null;
         doubleAnchorStage = 0;
         doubleAnchorWait = 0;
         doubleAnchorChargeSent = false;
         trackedSelectedSlot = -1;
         slotBeforeCurrent = -1;
         resetMacro("Мир изменён");
      }

      if (client.field_1724 != null) {
         trackSelectedSlot(client);
      }

      if (client.field_1687 != null) {
         updateOwnership(client);
      }

      updateBoundFeature("anchor", CONFIG.anchorKey, () -> CONFIG.anchorMacroEnabled, value -> {
         CONFIG.anchorMacroEnabled = value;
         if (!value) {
            cancelMacro("Anchor Macro выключен");
         }
      });
      updateBoundFeature("safe", CONFIG.safeAnchorKey, () -> CONFIG.safeAnchorEnabled, value -> {
         CONFIG.safeAnchorEnabled = value;
         if (!value && macroState != AnchorMacroClient.MacroState.IDLE) {
            cancelMacro("Safe Anchor выключен");
         }
      });
      updateBoundFeature("crystal", CONFIG.crystalKey, () -> CONFIG.fastCrystalEnabled, value -> CONFIG.fastCrystalEnabled = value);
      updateBoundFeature("triggerbot", CONFIG.triggerbotKey, () -> CONFIG.triggerbotEnabled, value -> CONFIG.triggerbotEnabled = value);
      updateBoundFeature("esp", CONFIG.blockEspKey, () -> CONFIG.blockEspEnabled, value -> CONFIG.blockEspEnabled = value);
      updateBoundFeature("totem", CONFIG.autoTotemKey, () -> CONFIG.autoTotemEnabled, value -> CONFIG.autoTotemEnabled = value);
      updateBoundFeature("double", CONFIG.doubleAnchorKey, () -> CONFIG.doubleAnchorEnabled, value -> CONFIG.doubleAnchorEnabled = value);
      expireOneShotBindings();
      boolean openSettingsPressed = keyPressed("open_settings", 344);
      if (openSettingsPressed && client.field_1755 == null) {
         client.method_1507(new SettingsScreen());
      }

      if (client.field_1724 != null && client.field_1687 != null && client.field_1761 != null) {
         boolean inGame = client.field_1755 == null;
         boolean macroDown = inGame && keyDown(CONFIG.runMacroKey);
         boolean macroPressed = keyPressed("run", CONFIG.runMacroKey);
         int runMode = CONFIG.bindMode("run");
         if (runMode == 1) {
            if (macroDown && !macroKeyWasDown && macroState == AnchorMacroClient.MacroState.IDLE && CONFIG.anchorMacroEnabled) {
               startMacro(client, findNearestOwnedAnchor(client, false));
            }

            if (!macroDown && macroKeyWasDown && macroState != AnchorMacroClient.MacroState.IDLE) {
               cancelMacro("Цикл остановлен · бинд отпущен");
            }
         } else if (runMode == 2) {
            if (macroPressed && inGame && macroState == AnchorMacroClient.MacroState.IDLE && CONFIG.anchorMacroEnabled) {
               ONE_SHOT_BINDINGS.add("anchor");
               startMacro(client, findNearestOwnedAnchor(client, false));
            }
         } else if (macroDown && !macroKeyWasDown && macroState == AnchorMacroClient.MacroState.IDLE && CONFIG.anchorMacroEnabled) {
            startMacro(client, findNearestOwnedAnchor(client, false));
         }

         macroKeyWasDown = macroDown;
         if (inGame) {
            advanceMacro(client);
            tickInstantAnchor(client);
            tickTriggerbot(client);
            tickDoubleAnchor(client);
         }

         tickAutoTotem(client);
      } else {
         macroKeyWasDown = false;
      }
   }

   private static boolean keyDown(int key) {
      class_310 client = class_310.method_1551();
      return key >= 0 && GLFW.glfwGetKey(client.method_22683().method_4490(), key) == 1;
   }

   private static boolean keyPressed(String id, int key) {
      boolean down = keyDown(key);
      boolean previous = BIND_KEY_STATES.getOrDefault(id, false);
      BIND_KEY_STATES.put(id, down);
      return down && !previous;
   }

   private static void updateBoundFeature(String id, int key, BooleanSupplier getter, Consumer<Boolean> setter) {
      int mode = CONFIG.bindMode(id);
      boolean down = class_310.method_1551().field_1755 == null && keyDown(key);
      boolean previous = BIND_KEY_STATES.getOrDefault(id, false);
      boolean justPressed = down && !previous;
      BIND_KEY_STATES.put(id, down);
      boolean changed = false;
      if (mode == 0) {
         if (justPressed) {
            setter.accept(!getter.getAsBoolean());
            changed = true;
         }
      } else if (mode == 1) {
         if (getter.getAsBoolean() != down) {
            setter.accept(down);
            changed = true;
         }

         if (!down) {
            ONE_SHOT_BINDINGS.remove(id);
            ONE_SHOT_DEADLINES.remove(id);
         }
      } else if (justPressed) {
         setter.accept(true);
         ONE_SHOT_BINDINGS.add(id);
         if (!id.equals("anchor") && !id.equals("safe")) {
            ONE_SHOT_DEADLINES.put(id, System.nanoTime() + 5000000000L);
         }

         changed = true;
      }

      if (changed) {
         CONFIG.save();
      }
   }

   private static void expireOneShotBindings() {
      long now = System.nanoTime();
      Iterator<Entry<String, Long>> iterator = ONE_SHOT_DEADLINES.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<String, Long> entry = iterator.next();
         if (now >= entry.getValue()) {
            setFeatureEnabled(entry.getKey(), false);
            ONE_SHOT_BINDINGS.remove(entry.getKey());
            iterator.remove();
            CONFIG.save();
         }
      }
   }

   private static void completeOneShot(String id) {
      if (ONE_SHOT_BINDINGS.remove(id)) {
         ONE_SHOT_DEADLINES.remove(id);
         if (id.equals("anchor")) {
            CONFIG.anchorMacroEnabled = false;
         } else if (id.equals("safe")) {
            CONFIG.safeAnchorEnabled = false;
         } else {
            setFeatureEnabled(id, false);
         }

         CONFIG.save();
      }
   }

   public static void completeEspOneShot() {
      completeOneShot("esp");
   }

   private static void setFeatureEnabled(String id, boolean enabled) {
      switch (id) {
         case "anchor":
            CONFIG.anchorMacroEnabled = enabled;
            if (!enabled) {
               cancelMacro("Anchor Macro выключен");
            }
            break;
         case "safe":
            CONFIG.safeAnchorEnabled = enabled;
            if (!enabled && macroState != AnchorMacroClient.MacroState.IDLE) {
               cancelMacro("Safe Anchor выключен");
            }
            break;
         case "crystal":
            CONFIG.fastCrystalEnabled = enabled;
            break;
         case "triggerbot":
            CONFIG.triggerbotEnabled = enabled;
            break;
         case "esp":
            CONFIG.blockEspEnabled = enabled;
            break;
         case "totem":
            CONFIG.autoTotemEnabled = enabled;
            break;
         case "double":
            CONFIG.doubleAnchorEnabled = enabled;
      }
   }

   public static void onDetonationAttempt(class_2338 pos) {
      if (CONFIG.doubleAnchorEnabled && doubleAnchorStage == 0 && pos != null) {
         class_310 client = class_310.method_1551();
         if (client.field_1687 != null) {
            doubleAnchorTarget = immutable(pos);
            doubleAnchorStage = 1;
            doubleAnchorWait = 12;
            doubleAnchorPause = CONFIG.doubleAnchorDelayTicks;
            doubleAnchorChargeSent = false;
            doubleAnchorReturnSlot = client.field_1724 == null ? -1 : client.field_1724.method_31548().method_67532();
            doubleAnchorLastSlot = doubleAnchorReturnSlot;
            status = "Double Anchor · жду освобождения клетки";
         }
      }
   }

   private static void tickDoubleAnchor(class_310 client) {
      if (doubleAnchorStage != 0) {
         if (!CONFIG.doubleAnchorEnabled) {
            clearDoubleAnchor(client);
         } else if (client.field_1724 != null
            && client.field_1687 != null
            && client.field_1761 != null
            && client.field_1755 == null
            && doubleAnchorTarget != null) {
            class_2680 state = client.field_1687.method_8320(doubleAnchorTarget);
            if (doubleAnchorStage != 1) {
               if (doubleAnchorStage == 2) {
                  if (CONFIG.doubleAnchorBlockType == 1) {
                     if (state.method_27852(class_2246.field_10540)) {
                        clearDoubleAnchor(client);
                     } else if (--doubleAnchorWait <= 0) {
                        clearDoubleAnchor(client);
                     }
                  } else if (!state.method_27852(class_2246.field_23152)) {
                     if (--doubleAnchorWait <= 0) {
                        clearDoubleAnchor(client);
                     }
                  } else {
                     doubleAnchorStage = 3;
                     doubleAnchorWait = 12;
                     doubleAnchorPause = CONFIG.doubleAnchorDelayTicks;
                     doubleAnchorChargeSent = false;
                  }
               } else if (doubleAnchorStage == 3) {
                  if ((Integer)state.method_11654(class_4969.field_23153) > 0) {
                     if (doubleAnchorPause > 0) {
                        doubleAnchorPause--;
                     } else {
                        selectDoubleSlot(client, CONFIG.totemSlot);
                        doubleAnchorStage = 4;
                        clickAnchor(client, doubleAnchorTarget);
                        status = "Double Anchor · второй взрыв отправлен";
                     }
                  } else {
                     if (!doubleAnchorChargeSent) {
                        if (doubleAnchorPause > 0) {
                           doubleAnchorPause--;
                           return;
                        }

                        int glow = CONFIG.glowstoneSlot;
                        if (!client.field_1724.method_31548().method_5438(glow).method_31574(class_1802.field_8801)) {
                           clearDoubleAnchor(client);
                           return;
                        }

                        selectDoubleSlot(client, glow);
                        clickAnchor(client, doubleAnchorTarget);
                        doubleAnchorChargeSent = true;
                        doubleAnchorWait = 12;
                        doubleAnchorPause = CONFIG.doubleAnchorDelayTicks;
                     } else if (--doubleAnchorWait <= 0) {
                        clearDoubleAnchor(client);
                     }
                  }
               } else {
                  if (doubleAnchorStage == 4 && !state.method_27852(class_2246.field_23152)) {
                     clearDoubleAnchor(client);
                  }
               }
            } else if (state.method_27852(class_2246.field_23152)) {
               if (--doubleAnchorWait <= 0) {
                  clearDoubleAnchor(client);
               }
            } else if (!state.method_45474()) {
               clearDoubleAnchor(client);
            } else if (doubleAnchorPause > 0) {
               doubleAnchorPause--;
            } else {
               boolean secondAnchor = CONFIG.doubleAnchorBlockType == 0;
               int slot = CONFIG.doubleAnchorSlot;
               class_1799 stack = client.field_1724.method_31548().method_5438(slot);
               if (secondAnchor ? stack.method_31574(class_1802.field_23141) : stack.method_31574(class_1802.field_8281)) {
                  selectDoubleSlot(client, slot);
                  class_3965 hit = new class_3965(class_243.method_24953(doubleAnchorTarget), class_2350.field_11036, doubleAnchorTarget, false);
                  customBlockInteraction = true;

                  try {
                     client.field_1761.method_2896(client.field_1724, class_1268.field_5808, hit);
                  } finally {
                     customBlockInteraction = false;
                  }

                  client.field_1724.method_6104(class_1268.field_5808);
                  doubleAnchorStage = 2;
                  doubleAnchorWait = 12;
                  status = "Double Anchor · air place";
               } else {
                  status = "Double Anchor · в слоте блока неверный предмет";
                  clearDoubleAnchor(client);
               }
            }
         }
      }
   }

   private static void selectDoubleSlot(class_310 client, int slot) {
      client.field_1724.method_31548().method_61496(Math.max(0, Math.min(8, slot)));
      doubleAnchorLastSlot = Math.max(0, Math.min(8, slot));
   }

   private static void clearDoubleAnchor(class_310 client) {
      if (client.field_1724 != null && doubleAnchorReturnSlot >= 0 && client.field_1724.method_31548().method_67532() == doubleAnchorLastSlot) {
         client.field_1724.method_31548().method_61496(doubleAnchorReturnSlot);
      }

      doubleAnchorTarget = null;
      doubleAnchorStage = 0;
      doubleAnchorWait = 0;
      doubleAnchorPause = 0;
      doubleAnchorLastSlot = -1;
      doubleAnchorReturnSlot = -1;
      doubleAnchorChargeSent = false;
      completeOneShot("double");
   }

   private static void tickAutoTotem(class_310 client) {
      if (CONFIG.autoTotemEnabled && client.field_1724 != null && client.field_1761 != null) {
         class_746 player = client.field_1724;
         long now = System.nanoTime();
         boolean offhand = player.method_6079().method_31574(class_1802.field_8288);
         boolean popped = lastOffhandTotem && !offhand;
         lastOffhandTotem = offhand;
         if (popped) {
            autoTotemNextActionAt = now + CONFIG.autoTotemDelay * 100000000L;
            autoTotemHumanUsed = false;
            autoTotemPending = true;
         }

         boolean fillHotbar = CONFIG.autoTotemHotbarFill && !player.method_31548().method_5438(CONFIG.autoTotemSlot).method_31574(class_1802.field_8288);
         if (offhand && !fillHotbar) {
            autoTotemNextActionAt = 0L;
            autoTotemHumanUsed = false;
            if (autoTotemPending && CONFIG.autoTotemCloseAfter && client.field_1755 instanceof class_490) {
               client.method_1507(null);
            }

            autoTotemPending = false;
         } else if (!CONFIG.autoTotemLegit || client.field_1755 instanceof class_490) {
            if (CONFIG.autoTotemLegit || client.field_1755 == null) {
               if (now >= autoTotemNextActionAt) {
                  int target = offhand ? CONFIG.autoTotemSlot : 40;
                  int source = findTotemSlot(player, target == 40 ? -1 : CONFIG.autoTotemSlot);
                  if (source >= 0 || target == 40 || !player.method_31548().method_5438(CONFIG.autoTotemSlot).method_31574(class_1802.field_8288)) {
                     if (source < 0
                        && target != 40
                        && CONFIG.autoTotemHuman
                        && !autoTotemHumanUsed
                        && ThreadLocalRandom.current().nextInt(100) < CONFIG.autoTotemHumanPercent) {
                        source = findHumanItemSlot(player, target == 40 ? -1 : CONFIG.autoTotemSlot);
                        autoTotemHumanUsed = source >= 0;
                     }

                     if (source < 0) {
                        if (!autoTotemWarned) {
                           player.method_7353(class_2561.method_43470("Auto Totem: в инвентаре нет тотемов"), true);
                           autoTotemWarned = true;
                        }
                     } else {
                        int screenSlot = source < 9 ? source + 36 : source;
                        client.field_1761.method_2906(player.field_7512.field_7763, screenSlot, target == 40 ? 40 : target, class_1713.field_7791, player);
                        autoTotemWarned = false;
                        autoTotemPending = true;
                        autoTotemNextActionAt = now + totemActionGap();
                        completeOneShot("totem");
                     }
                  }
               }
            }
         }
      }
   }

   private static int findTotemSlot(class_746 player, int excludedHotbar) {
      for (int i = 9; i < 36; i++) {
         if (player.method_31548().method_5438(i).method_31574(class_1802.field_8288)) {
            return i;
         }
      }

      for (int ix = 0; ix < 9; ix++) {
         if (ix != excludedHotbar && player.method_31548().method_5438(ix).method_31574(class_1802.field_8288)) {
            return ix;
         }
      }

      return -1;
   }

   private static int findHumanItemSlot(class_746 player, int excludedHotbar) {
      ArrayList<Integer> candidates = new ArrayList<>();

      for (int i = 9; i < 36; i++) {
         class_1799 stack = player.method_31548().method_5438(i);
         if (!stack.method_7960()
            && !stack.method_31574(class_1802.field_8288)
            && !stack.method_31573(class_3489.field_42611)
            && !stack.method_31573(class_3489.field_42612)) {
            candidates.add(i);
         }
      }

      for (int ix = 0; ix < 9; ix++) {
         class_1799 stack = player.method_31548().method_5438(ix);
         if (ix != excludedHotbar
            && !stack.method_7960()
            && !stack.method_31574(class_1802.field_8288)
            && !stack.method_31573(class_3489.field_42611)
            && !stack.method_31573(class_3489.field_42612)) {
            candidates.add(ix);
         }
      }

      return candidates.isEmpty() ? -1 : candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
   }

   private static long totemActionGap() {
      long base = Math.max(0, CONFIG.autoTotemDelay) * 100000000L;
      return base == 0L ? 50000000L : base + ThreadLocalRandom.current().nextLong(30000000L);
   }

   private static void startMacro(class_310 client, class_2338 requestedTarget) {
      class_2338 target = requestedTarget == null ? findNearestOwnedAnchor(client, false) : immutable(requestedTarget);
      if (target == null) {
         status = "Сначала поставь якорь, держа ПКМ";
      } else if (OWNED_ANCHORS.contains(target) && client.field_1687.method_8320(target).method_27852(class_2246.field_23152)) {
         int glowstoneSlot = CONFIG.safeAnchorEnabled ? CONFIG.safeGlowstoneSlot : CONFIG.glowstoneSlot;
         int boomSlot = CONFIG.safeAnchorEnabled ? CONFIG.safeBoomSlot : CONFIG.totemSlot;
         if (!client.field_1724.method_31548().method_5438(glowstoneSlot).method_31574(class_1802.field_8801)) {
            status = "В выбранном слоте нет светокамня";
         } else {
            macroTarget = target;
            macroReturnSlot = CONFIG.anchorReturnPreviousSlot && slotBeforeCurrent >= 0 ? slotBeforeCurrent : boomSlot;
            macroShouldRestoreSlot = true;
            chargeConfirmTicks = 0;
            chargeAttemptSent = false;
            chargeAttempts = 0;
            safePlan = null;
            stateTicks = 0;
            if (CONFIG.safeAnchorEnabled) {
               safePlan = buildSafeAnchorPlan(client, target);
               safeChargeClicks = 0;
               safeActionCooldown = 0;
               safeChainStartedAt = System.nanoTime();
               safeAimSince = 0L;
               safeAimRetryAt = 0L;
               safeFlicking = false;
               safeFlickAction = null;
               macroState = AnchorMacroClient.MacroState.SAFE_CHARGE;
               status = "Safe Anchor · зарядка";
            } else {
               macroState = AnchorMacroClient.MacroState.WAIT_FOR_GLOWSTONE;
               status = "Anchor Macro · подготовка светокамня";
            }
         }
      } else {
         status = "Этот якорь не распознан как установленный тобой";
      }
   }

   private static void advanceMacro(class_310 client) {
      if (macroState != AnchorMacroClient.MacroState.IDLE) {
         if (macroTarget == null || !OWNED_ANCHORS.contains(macroTarget) || !client.field_1687.method_8320(macroTarget).method_27852(class_2246.field_23152)) {
            finishMacro(client, "Макрос остановлен · якорь недоступен");
         } else if (CONFIG.safeAnchorEnabled) {
            advanceSafeAnchor(client);
         } else {
            if (stateTicks > 0) {
               stateTicks--;
               if (stateTicks > 0) {
                  return;
               }
            }

            for (int step = 0; step < 4; step++) {
               switch (macroState) {
                  case WAIT_FOR_GLOWSTONE:
                     client.field_1724.method_31548().method_61496(CONFIG.glowstoneSlot);
                     macroState = AnchorMacroClient.MacroState.WAIT_FOR_CHARGE;
                     stateTicks = CONFIG.slotDelayTicks;
                     status = "Заряжаю якорь";
                     break;
                  case WAIT_FOR_CHARGE:
                     if ((Integer)client.field_1687.method_8320(macroTarget).method_11654(class_4969.field_23153) > 0) {
                        afterAnchorCharged();
                     } else if (!chargeAttemptSent) {
                        clickAnchor(client, macroTarget);
                        chargeAttemptSent = true;
                        chargeAttempts++;
                        chargeConfirmTicks = 0;
                        macroState = AnchorMacroClient.MacroState.WAIT_FOR_CHARGE_CONFIRM;
                        status = "Отправлен один заряд · жду подтверждения";
                     }
                     break;
                  case WAIT_FOR_CHARGE_CONFIRM:
                     if ((Integer)client.field_1687.method_8320(macroTarget).method_11654(class_4969.field_23153) > 0) {
                        afterAnchorCharged();
                     } else {
                        if (++chargeConfirmTicks <= 10) {
                           return;
                        }

                        if (chargeAttempts >= 2) {
                           finishMacro(client, "Якорь не подтвердил заряд · попытки завершены");
                           return;
                        }

                        client.field_1724.method_31548().method_61496(CONFIG.glowstoneSlot);
                        if (!client.field_1724.method_6047().method_31574(class_1802.field_8801)) {
                           finishMacro(client, "Заряд отменён · в выбранном слоте нет светокамня");
                           return;
                        }

                        chargeAttemptSent = false;
                        chargeConfirmTicks = 0;
                        macroState = AnchorMacroClient.MacroState.WAIT_FOR_CHARGE;
                        stateTicks = Math.max(1, CONFIG.slotDelayTicks);
                        status = "Подтверждения нет · повторяю заряд один раз";
                     }
                     break;
                  case WAIT_FOR_TOTEM:
                     client.field_1724.method_31548().method_61496(CONFIG.totemSlot);
                     macroState = AnchorMacroClient.MacroState.WAIT_FOR_DETONATION;
                     stateTicks = CONFIG.explodeDelayTicks;
                     status = "Жду прицел на якоре";
                     break;
                  case WAIT_FOR_DETONATION:
                     if (!isLookingAt(client, macroTarget)) {
                        finishMacro(client, "Взрыв отменён · прицел ушёл с якоря");
                        return;
                     }

                     class_2680 state = client.field_1687.method_8320(macroTarget);
                     if (state.method_27852(class_2246.field_23152) && (Integer)state.method_11654(class_4969.field_23153) >= 1) {
                        client.field_1724.method_31548().method_61496(CONFIG.totemSlot);
                        clickAnchor(client, macroTarget);
                        finishMacro(client, "Взаимодействие отправлено");
                        return;
                     }

                     finishMacro(client, "Взрыв отменён · проверь заряд якоря");
                     return;
               }

               if (macroState == AnchorMacroClient.MacroState.IDLE || stateTicks > 0) {
                  return;
               }
            }
         }
      }
   }

   private static void afterAnchorCharged() {
      macroState = AnchorMacroClient.MacroState.WAIT_FOR_TOTEM;
      stateTicks = CONFIG.chargeDelayTicks;
      status = "Якорь заряжен · выбираю слот взрыва";
   }

   private static void advanceSafeAnchor(class_310 client) {
      if (client.field_1755 == null && !client.field_1724.method_6115()) {
         if (client.field_1724.method_6128()) {
            finishMacro(client, "Safe Anchor · отменено при полёте");
         } else if (!safeFlicking) {
            long now = System.nanoTime();
            if (safeChainStartedAt != 0L && now - safeChainStartedAt > 4000000000L) {
               if (!isChargedAnchor(client, macroTarget) && safeChargeClicks < 3) {
                  finishMacro(client, "Safe Anchor · цепочка прервана");
               } else {
                  safeBoomClick(client);
               }
            } else if (safeActionCooldown > 0) {
               safeActionCooldown--;
            } else if (macroState == AnchorMacroClient.MacroState.SAFE_CHARGE
               || macroState == AnchorMacroClient.MacroState.SAFE_BLOCK
               || macroState == AnchorMacroClient.MacroState.SAFE_FINISH) {
               class_243 aim = macroState == AnchorMacroClient.MacroState.SAFE_BLOCK && safePlan != null ? safePlan.aim() : class_243.method_24953(macroTarget);
               double dx = aim.field_1352 - client.field_1724.method_33571().field_1352;
               double dy = aim.field_1351 - client.field_1724.method_33571().field_1351;
               double dz = aim.field_1350 - client.field_1724.method_33571().field_1350;
               double horizontal = Math.sqrt(dx * dx + dz * dz);
               float targetYaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
               float targetPitch = Math.max(-89.0F, Math.min(89.0F, (float)(-Math.toDegrees(Math.atan2(dy, horizontal)))));
               float yawDiff = wrapDegrees(targetYaw - client.field_1724.method_36454());
               float pitchDiff = targetPitch - client.field_1724.method_36455();
               if (Math.max(Math.abs(yawDiff), Math.abs(pitchDiff)) > Math.max(1, CONFIG.safeCameraDeadzone)) {
                  if (safeAimSince == 0L) {
                     safeAimSince = now;
                  }

                  if (now - safeAimSince <= 800000000L) {
                     if (now < safeAimRetryAt) {
                        return;
                     }

                     safeAimSince = 0L;
                     safeStartFlick(client, aim, safeAction(client));
                     return;
                  }

                  safeAimSince = 0L;
               } else {
                  safeAimSince = 0L;
               }

               safeAction(client).run();
            }
         }
      }
   }

   private static Runnable safeAction(class_310 client) {
      return switch (macroState) {
         case SAFE_CHARGE -> () -> safeChargeClick(client);
         case SAFE_BLOCK -> () -> safeBlockClick(client);
         case SAFE_FINISH -> () -> {
            if (!isChargedAnchor(client, macroTarget) && safeChargeClicks < 3) {
               macroState = AnchorMacroClient.MacroState.SAFE_CHARGE;
            } else {
               safeBoomClick(client);
            }
         };
         default -> () -> {};
      };
   }

   private static void safeChargeClick(class_310 client) {
      if (!client.field_1687.method_8320(macroTarget).method_27852(class_2246.field_23152)) {
         finishMacro(client, "Safe Anchor · якорь исчез");
      } else if ((Integer)client.field_1687.method_8320(macroTarget).method_11654(class_4969.field_23153) > 0) {
         macroState = AnchorMacroClient.MacroState.SAFE_BLOCK;
      } else {
         client.field_1724.method_31548().method_61496(CONFIG.safeGlowstoneSlot);
         if (!client.field_1724.method_6047().method_31574(class_1802.field_8801)) {
            if (++safeChargeClicks >= 3) {
               finishMacro(client, "Safe Anchor · в слоте нет светокамня");
            } else {
               safeActionCooldown = safeActionGap();
            }
         } else {
            clickAnchor(client, macroTarget);
            safeChargeClicks++;
            safeActionCooldown = safeActionGap();
            macroState = AnchorMacroClient.MacroState.SAFE_BLOCK;
         }
      }
   }

   private static void safeBlockClick(class_310 client) {
      class_2680 anchor = client.field_1687.method_8320(macroTarget);
      if (!anchor.method_27852(class_2246.field_23152)) {
         finishMacro(client, "Safe Anchor · якорь исчез");
      } else {
         if ((Integer)anchor.method_11654(class_4969.field_23153) == 0 && safeChargeClicks < 3) {
            client.field_1724.method_31548().method_61496(CONFIG.safeGlowstoneSlot);
            if (client.field_1724.method_6047().method_31574(class_1802.field_8801)) {
               clickAnchor(client, macroTarget);
               safeChargeClicks++;
               safeActionCooldown = safeActionGap();
               return;
            }
         }

         if (safePlan != null) {
            class_2680 cell = client.field_1687.method_8320(safePlan.cell());
            boolean already = CONFIG.safeAnchorBlockType == 1 ? cell.method_27852(class_2246.field_10540) : cell.method_27852(class_2246.field_10171);
            if (!already && cell.method_45474()) {
               int blockSlot = CONFIG.safeAnchorBlockType == 1 ? CONFIG.safeObsidianSlot : CONFIG.safeGlowstoneSlot;
               client.field_1724.method_31548().method_61496(blockSlot);
               boolean hasBlock = CONFIG.safeAnchorBlockType == 1
                  ? client.field_1724.method_6047().method_31574(class_1802.field_8281)
                  : client.field_1724.method_6047().method_31574(class_1802.field_8801);
               if (hasBlock) {
                  class_3965 hit = new class_3965(safePlan.aim(), safePlan.face(), safePlan.support(), false);
                  client.field_1690.field_1904.method_23481(false);
                  customBlockInteraction = true;

                  class_1269 result;
                  try {
                     result = client.field_1761.method_2896(client.field_1724, class_1268.field_5808, hit);
                  } finally {
                     customBlockInteraction = false;
                  }

                  if (result.method_23665()) {
                     client.field_1724.method_6104(class_1268.field_5808);
                  }
               } else {
                  status = "Safe Anchor · в слоте нет выбранного блока";
               }
            }
         }

         safeActionCooldown = safeActionGap();
         macroState = AnchorMacroClient.MacroState.SAFE_FINISH;
      }
   }

   private static void safeBoomClick(class_310 client) {
      if (!client.field_1687.method_8320(macroTarget).method_27852(class_2246.field_23152)) {
         finishMacro(client, "Safe Anchor · якорь исчез");
      } else {
         client.field_1724.method_31548().method_61496(CONFIG.safeBoomSlot);
         clickAnchor(client, macroTarget);
         finishMacro(client, "Safe Anchor · готово");
      }
   }

   private static int safeActionGap() {
      return Math.max(0, Math.min(30, CONFIG.safeAnchorSpeed) - 1);
   }

   private static void safeStartFlick(class_310 client, class_243 target, Runnable after) {
      double dx = target.field_1352 - client.field_1724.method_33571().field_1352;
      double dy = target.field_1351 - client.field_1724.method_33571().field_1351;
      double dz = target.field_1350 - client.field_1724.method_33571().field_1350;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      safeFromYaw = client.field_1724.method_36454();
      safeFromPitch = client.field_1724.method_36455();
      safeToYaw = safeFromYaw + wrapDegrees((float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F - safeFromYaw);
      safeToPitch = Math.max(-89.0F, Math.min(89.0F, (float)(-Math.toDegrees(Math.atan2(dy, horizontal)))));
      double dYaw = wrapDegrees(safeToYaw - safeFromYaw);
      double dPitch = safeToPitch - safeFromPitch;
      double angle = Math.sqrt(dYaw * dYaw + dPitch * dPitch);
      safeArc = (float)ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * (float)Math.min(2.0, 0.4 + angle * 0.05) * CONFIG.safeCameraArc / 100.0F;
      safeLastYaw = safeFromYaw;
      safeLastPitch = safeFromPitch;
      safeFlickAction = after;
      if (angle < 1.5) {
         safeFlicking = true;
         safeFlickStartedAt = System.nanoTime();
         safeFlickDurationNanos = 1L;
      } else {
         long base = angle <= 10.0 ? 60L : (angle <= 30.0 ? 100L : 150L);
         double speed = Math.max(25, CONFIG.safeCameraSpeed) / 100.0;
         double jitter = 1.0 + (ThreadLocalRandom.current().nextDouble() * 2.0 - 1.0) * CONFIG.safeCameraJitter / 100.0;
         safeFlickDurationNanos = Math.max(20000000L, (long)(base * jitter / speed) * 1000000L);
         int reaction = Math.max(0, CONFIG.safeCameraReaction);
         long reactionMs = ThreadLocalRandom.current().nextLong(reaction / 3, reaction + 1L);
         safeFlickStartedAt = System.nanoTime() + reactionMs * 1000000L;
         safePreviousFrameAt = System.nanoTime();
         safeFlicking = true;
      }
   }

   private static void updateSafeCamera(class_310 client) {
      if (safeFlicking && client.field_1724 != null) {
         long now = System.nanoTime();
         if (client.field_1755 != null) {
            safeFlickStartedAt = safeFlickStartedAt + (now - safePreviousFrameAt);
            safePreviousFrameAt = now;
         } else {
            safePreviousFrameAt = now;
            if (Math.abs(wrapDegrees(client.field_1724.method_36454() - safeLastYaw)) > 6.0F
               || Math.abs(client.field_1724.method_36455() - safeLastPitch) > 6.0F) {
               safeFlicking = false;
               safeFlickAction = null;
               safeAimRetryAt = now + 250000000L;
            } else if (now >= safeFlickStartedAt) {
               float t = Math.min(1.0F, (float)(now - safeFlickStartedAt) / (float)safeFlickDurationNanos);
               float eased = 1.0F - (float)Math.pow(1.0F - t, Math.max(1, CONFIG.safeCameraSharpness));
               float arc = safeArc * (float)Math.sin(Math.PI * t);
               float yaw = safeFromYaw + (safeToYaw - safeFromYaw) * eased + arc;
               float pitch = Math.max(-89.0F, Math.min(89.0F, safeFromPitch + (safeToPitch - safeFromPitch) * eased + arc * 0.6F));
               client.field_1724.field_5982 = client.field_1724.method_36454();
               client.field_1724.field_6004 = client.field_1724.method_36455();
               client.field_1724.method_36456(yaw);
               client.field_1724.method_36457(pitch);
               safeLastYaw = yaw;
               safeLastPitch = pitch;
               if (t >= 1.0F) {
                  client.field_1724.field_5982 = client.field_1724.method_36454();
                  client.field_1724.field_6004 = client.field_1724.method_36455();
                  client.field_1724.method_36456(safeToYaw);
                  client.field_1724.method_36457(safeToPitch);
                  safeLastYaw = safeToYaw;
                  safeLastPitch = safeToPitch;
                  safeFlicking = false;
                  Runnable action = safeFlickAction;
                  safeFlickAction = null;
                  if (action != null) {
                     action.run();
                  }
               }
            }
         }
      }
   }

   private static AnchorMacroClient.SafePlan buildSafeAnchorPlan(class_310 client, class_2338 anchor) {
      class_2338 feet = client.field_1724.method_24515();
      int dx = anchor.method_10263() - feet.method_10263();
      int dz = anchor.method_10260() - feet.method_10260();
      if (anchor.method_10264() - feet.method_10264() >= 1) {
         return null;
      } else {
         int distance = Math.max(Math.abs(dx), Math.abs(dz));
         if (distance < 2) {
            return null;
         } else {
            int[] heights = new int[]{anchor.method_10264(), feet.method_10264()};
            Map<class_2338, AnchorMacroClient.SafePlan> candidates = new HashMap<>();

            for (int y : heights) {
               for (int i = distance - 1; i >= 1; i--) {
                  int x = feet.method_10263() + Math.round((float)dx * i / distance);
                  int z = feet.method_10260() + Math.round((float)dz * i / distance);
                  class_2338 cell = new class_2338(x, y, z);
                  if (client.field_1687.method_8320(cell).method_45474() && !new class_238(cell).method_994(client.field_1724.method_5829())) {
                     class_2338 below = cell.method_10074();
                     if (!below.equals(anchor) && client.field_1687.method_8320(below).method_26212(client.field_1687, below)) {
                        candidates.putIfAbsent(
                           cell,
                           new AnchorMacroClient.SafePlan(
                              cell,
                              below,
                              class_2350.field_11036,
                              new class_243(below.method_10263() + 0.5, below.method_10264() + 1.0, below.method_10260() + 0.5)
                           )
                        );
                     }
                  }
               }
            }

            if (candidates.isEmpty()) {
               return null;
            } else {
               ArrayList<AnchorMacroClient.SafePlan> points = new ArrayList<>(candidates.values());
               return points.get(ThreadLocalRandom.current().nextInt(points.size()));
            }
         }
      }
   }

   private static boolean isChargedAnchor(class_310 client, class_2338 pos) {
      if (client.field_1687 != null && pos != null) {
         class_2680 state = client.field_1687.method_8320(pos);
         return state.method_27852(class_2246.field_23152) && (Integer)state.method_11654(class_4969.field_23153) > 0;
      } else {
         return false;
      }
   }

   private static float wrapDegrees(float degrees) {
      float wrapped = degrees % 360.0F;
      if (wrapped >= 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   private static void tickTriggerbot(class_310 client) {
      if (CONFIG.triggerbotEnabled
         && client.field_1755 == null
         && client.field_1724 != null
         && client.field_1687 != null
         && client.field_1761 != null
         && client.field_1765 instanceof class_3966 hit
         && hit.method_17782() instanceof class_1657 target
         && target != client.field_1724
         && target.method_5805()
         && !(client.field_1724.method_5858(target) > 36.0)) {
         long now = System.nanoTime();
         if (now >= triggerbotNextAttackAt) {
            client.field_1761.method_2918(client.field_1724, target);
            client.field_1724.method_6104(class_1268.field_5808);
            triggerbotNextAttackAt = now + Math.max(50, Math.min(500, CONFIG.triggerbotDelayMs)) * 1000000L;
            completeOneShot("triggerbot");
         }
      }
   }

   private static void finishMacro(class_310 client, String message) {
      if (client.field_1724 != null && macroShouldRestoreSlot) {
         client.field_1724.method_31548().method_61496(Math.max(0, Math.min(8, macroReturnSlot)));
      }

      macroState = AnchorMacroClient.MacroState.IDLE;
      macroTarget = null;
      stateTicks = 0;
      macroShouldRestoreSlot = false;
      safePlan = null;
      chargeAttemptSent = false;
      chargeAttempts = 0;
      safeFlicking = false;
      safeFlickAction = null;
      safeChainStartedAt = 0L;
      status = message;
      completeOneShot("safe");
      completeOneShot("anchor");
   }

   private static void resetMacro(String message) {
      macroState = AnchorMacroClient.MacroState.IDLE;
      macroTarget = null;
      stateTicks = 0;
      macroShouldRestoreSlot = false;
      chargeAttemptSent = false;
      chargeAttempts = 0;
      status = message;
   }

   private static void trackSelectedSlot(class_310 client) {
      int selected = client.field_1724.method_31548().method_67532();
      if (trackedSelectedSlot < 0) {
         trackedSelectedSlot = selected;
      } else {
         if (selected != trackedSelectedSlot) {
            slotBeforeCurrent = trackedSelectedSlot;
            trackedSelectedSlot = selected;
         }
      }
   }

   private static void tickFastCrystal(class_310 client) {
      if (CONFIG.fastCrystalEnabled && client.field_1755 == null && client.field_1724 != null && client.field_1687 != null && client.field_1761 != null) {
         boolean leftDown = client.field_1690.field_1886.method_1434();
         boolean rightDown = client.field_1690.field_1904.method_1434();
         if (CONFIG.crystalMode == 0) {
            leftMouseWasDown = leftDown;
            rightMouseWasDown = rightDown;
            if (!rightDown) {
               autoCrystalBase = null;
               crystalNeedsAttack = false;
            } else {
               class_2338 base = crystalBaseUnderCrosshair(client);
               if (base != null && client.field_1724.method_6047().method_31574(class_1802.field_8301)) {
                  if (!base.equals(autoCrystalBase)) {
                     autoCrystalBase = base;
                     crystalNeedsAttack = false;
                     nextCrystalActionAt = 0L;
                  }

                  autoCrystalSequence(client, base);
               } else {
                  autoCrystalBase = null;
                  crystalNeedsAttack = false;
               }
            }
         } else {
            class_2338 aimedBase = crystalBaseUnderCrosshair(client);
            if (aimedBase == null) {
               mechanicalCrystalBase = null;
               crystalNeedsAttack = false;
            } else {
               mechanicalCrystalBase = aimedBase;
               if (System.nanoTime() - mechanicalInputAt > 260000000L) {
                  mechanicalCrystalBase = null;
                  crystalNeedsAttack = false;
               } else {
                  if (mechanicalCrystalBase != null && client.field_1724.method_6047().method_31574(class_1802.field_8301)) {
                     autoCrystalSequence(client, mechanicalCrystalBase);
                  }

                  leftMouseWasDown = leftDown;
                  rightMouseWasDown = rightDown;
               }
            }
         }
      } else {
         leftMouseWasDown = false;
         rightMouseWasDown = false;
         autoCrystalBase = null;
         crystalNeedsAttack = false;
      }
   }

   private static void autoCrystalSequence(class_310 client, class_2338 base) {
      long now = System.nanoTime();
      if (now >= nextCrystalActionAt) {
         int cps = Math.max(1, Math.min(20, CONFIG.crystalsPerSecond));
         double jitter = Math.max(0, Math.min(80, CONFIG.crystalJitterPercent)) / 100.0;
         double factor = jitter == 0.0 ? 1.0 : 1.0 + ThreadLocalRandom.current().nextDouble(-jitter, jitter);
         long interval = Math.max(1L, (long)(1.0E9 / (cps * 2.0) * factor));
         if (!crystalNeedsAttack) {
            if (client.field_1687.method_8320(base).method_27852(class_2246.field_10540) && canPlaceCrystal(client, base)) {
               class_243 topCenter = new class_243(base.method_10263() + 0.5, base.method_10264() + 1.0, base.method_10260() + 0.5);
               class_3965 hit = new class_3965(topCenter, class_2350.field_11036, base, false);
               customBlockInteraction = true;

               try {
                  client.field_1761.method_2896(client.field_1724, class_1268.field_5808, hit);
               } finally {
                  customBlockInteraction = false;
               }

               client.field_1724.method_6104(class_1268.field_5808);
               crystalNeedsAttack = true;
               nextCrystalActionAt = now + interval;
            }
         } else {
            class_1511 crystal = findCrystalOnBase(client, base);
            if (crystal != null) {
               client.field_1761.method_2918(client.field_1724, crystal);
               client.field_1724.method_6104(class_1268.field_5808);
               if (CONFIG.crystalShakeEnabled && CONFIG.crystalShakePercent > 0) {
                  crystalShakeStartedAt = System.nanoTime();
               }

               crystalNeedsAttack = false;
               nextCrystalActionAt = now + interval;
               completeOneShot("crystal");
            }
         }
      }
   }

   private static boolean canPlaceCrystal(class_310 client, class_2338 base) {
      class_2338 above = base.method_10084();
      class_2338 above2 = above.method_10084();
      return client.field_1687.method_8320(above).method_26215()
         && client.field_1687.method_8320(above2).method_26215()
         && client.field_1687.method_8335(null, new class_238(above)).isEmpty()
         && client.field_1687.method_8335(null, new class_238(above2)).isEmpty();
   }

   private static void tickInstantAnchor(class_310 client) {
      if (CONFIG.anchorMacroEnabled
         && isInstantAnchorMode()
         && macroState == AnchorMacroClient.MacroState.IDLE
         && client.field_1690.field_1904.method_1434()
         && client.field_1765 instanceof class_3965 hit) {
         class_2338 var4 = immutable(hit.method_17777());
         class_2680 state = client.field_1687.method_8320(var4);
         if (OWNED_ANCHORS.contains(var4)
            && state.method_27852(class_2246.field_23152)
            && (Integer)state.method_11654(class_4969.field_23153) > 0
            && !client.field_1724.method_6047().method_31574(class_1802.field_8801)) {
            if (CONFIG.safeAnchorEnabled) {
               startMacro(client, var4);
            } else {
               clickAnchor(client, var4);
            }
         }
      }
   }

   private static boolean isInstantAnchorMode() {
      return CONFIG.slotDelayTicks == 0 && CONFIG.chargeDelayTicks == 0 && CONFIG.explodeDelayTicks == 0;
   }

   private static boolean isCrosshairCrystal(class_310 client) {
      return client.field_1765 instanceof class_3966 hit && hit.method_17782() instanceof class_1511;
   }

   private static class_2338 crystalBaseUnderCrosshair(class_310 client) {
      if (client.field_1765 instanceof class_3965 hit && client.field_1687.method_8320(hit.method_17777()).method_27852(class_2246.field_10540)) {
         return immutable(hit.method_17777());
      } else {
         if (client.field_1765 instanceof class_3966 hit && hit.method_17782() instanceof class_1511 crystal) {
            class_2338 below = crystal.method_24515().method_10074();
            if (client.field_1687.method_8320(below).method_27852(class_2246.field_10540)) {
               return below;
            }
         }

         return null;
      }
   }

   private static class_1511 findCrystalOnBase(class_310 client, class_2338 base) {
      return (class_1511)client.field_1687
         .method_8390(
            class_1511.class,
            new class_238(
               base.method_10263() - 0.1,
               base.method_10264() + 1,
               base.method_10260() - 0.1,
               base.method_10263() + 1.1,
               base.method_10264() + 3,
               base.method_10260() + 1.1
            ),
            crystal -> crystal.method_24515().method_10074().equals(base)
         )
         .stream()
         .findFirst()
         .orElse(null);
   }

   private static void attackCrystalAtRate(class_310 client, class_1511 crystal) {
      long now = System.nanoTime();
      long interval = 1000000000L / Math.max(1, Math.min(20, CONFIG.crystalsPerSecond));
      if (now - lastCrystalAttackNanos >= interval) {
         lastCrystalAttackNanos = now;
         client.field_1761.method_2918(client.field_1724, crystal);
         client.field_1724.method_6104(class_1268.field_5808);
      }
   }

   private static void updateOwnership(class_310 client) {
      Iterator<Entry<class_2338, Long>> iterator = PENDING_ANCHORS.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<class_2338, Long> entry = iterator.next();
         if (client.field_1687.method_8320(entry.getKey()).method_27852(class_2246.field_23152)) {
            OWNED_ANCHORS.add(entry.getKey());
            iterator.remove();
            if (CONFIG.anchorMacroEnabled && macroState == AnchorMacroClient.MacroState.IDLE) {
               startMacro(client, entry.getKey());
            }
         } else if (tickCounter > entry.getValue()) {
            iterator.remove();
         }
      }

      OWNED_ANCHORS.removeIf(pos -> !client.field_1687.method_8320(pos).method_27852(class_2246.field_23152));
   }

   private static class_2338 findNearestOwnedAnchor(class_310 client, boolean chargedOnly) {
      if (client.field_1724 != null && client.field_1687 != null) {
         class_243 eye = client.field_1724.method_33571();
         double maxDistanceSquared = 20.25;
         class_2338 nearest = null;
         double nearestDistance = Double.MAX_VALUE;

         for (class_2338 candidate : OWNED_ANCHORS) {
            class_2680 state = client.field_1687.method_8320(candidate);
            if (state.method_27852(class_2246.field_23152) && (!chargedOnly || (Integer)state.method_11654(class_4969.field_23153) >= 1)) {
               double distance = eye.method_1025(class_243.method_24953(candidate));
               if (distance <= maxDistanceSquared && distance < nearestDistance) {
                  nearest = candidate;
                  nearestDistance = distance;
               }
            }
         }

         return nearest == null ? null : immutable(nearest);
      } else {
         return null;
      }
   }

   private static boolean isLookingAt(class_310 client, class_2338 expected) {
      return client.field_1765 instanceof class_3965 hit && hit.method_17777().equals(expected);
   }

   private static class_1269 clickAnchor(class_310 client, class_2338 pos) {
      class_2338 target = immutable(pos);
      if (client.field_1687 != null
         && client.field_1724 != null
         && client.field_1761 != null
         && client.field_1687.method_8320(target).method_27852(class_2246.field_23152)) {
         class_3965 hit = anchorHit(client, target);
         client.field_1690.field_1904.method_23481(false);
         customBlockInteraction = true;

         class_1269 result;
         try {
            result = client.field_1761.method_2896(client.field_1724, class_1268.field_5808, hit);
         } finally {
            customBlockInteraction = false;
         }

         if (result.method_23665()) {
            client.field_1724.method_6104(class_1268.field_5808);
         }

         return result;
      } else {
         return class_1269.field_5811;
      }
   }

   private static class_3965 anchorHit(class_310 client, class_2338 pos) {
      class_243 center = class_243.method_24953(pos);
      class_243 d = center.method_1020(client.field_1724.method_33571());
      double ax = Math.abs(d.field_1352);
      double ay = Math.abs(d.field_1351);
      double az = Math.abs(d.field_1350);
      class_2350 side = ay >= ax && ay >= az
         ? (d.field_1351 > 0.0 ? class_2350.field_11036 : class_2350.field_11033)
         : (
            ax >= az
               ? (d.field_1352 > 0.0 ? class_2350.field_11034 : class_2350.field_11039)
               : (d.field_1350 > 0.0 ? class_2350.field_11035 : class_2350.field_11043)
         );
      class_243 hitPos = center.method_1031(side.method_10148() * 0.5, side.method_10164() * 0.5, side.method_10165() * 0.5);
      return new class_3965(hitPos, side, pos, false);
   }

   private static class_2338 immutable(class_2338 pos) {
      return new class_2338(pos.method_10263(), pos.method_10264(), pos.method_10260());
   }

   private static enum MacroState {
      IDLE,
      WAIT_FOR_GLOWSTONE,
      WAIT_FOR_CHARGE,
      WAIT_FOR_CHARGE_CONFIRM,
      WAIT_FOR_TOTEM,
      WAIT_FOR_DETONATION,
      SAFE_CHARGE,
      SAFE_BLOCK,
      SAFE_FINISH;
   }

   private record SafePlan(class_2338 cell, class_2338 support, class_2350 face, class_243 aim) {
   }
}
