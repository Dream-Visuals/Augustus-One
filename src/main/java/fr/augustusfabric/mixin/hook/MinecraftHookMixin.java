package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.utils.IPlayerContext;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.augustusfabric.AugustusMod;
import fr.augustusfabric.added.KeyBindingStatics;
import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.dev.EventCounter;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Queue;
import java.util.concurrent.FutureTask;
import java.util.function.BiFunction;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventTimer;
import net.augustus.events.KeyInputSource;
import net.augustus.events.TickPhase;
import net.augustus.events.TimerEventType;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.InventoryCloseListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.TimerListener;
import net.augustus.events.listeners.WindowResizeListener;
import net.augustus.modules.Module;
import net.augustus.modules.ModuleManager;
import net.augustus.modules.misc.RotationHandler;
import net.augustus.modules.render.Hotbar;
import net.augustus.modules.render.MotionBlur;
import net.augustus.render.AbstractSkeletonRenderer;
import net.augustus.render.GpuVendorDetector;
import net.augustus.settings.DoubleValue;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.MouseWheelTracker;
import net.augustus.utils.RawMouseHelper;
import net.augustus.utils.input.RawMouseInputThread;
import net.augustus.utils.input.ToggleUtil;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ResizableFramebuffer;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationController;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_11429682;
import net.minecraft.unmapped.C_15723796;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftHookMixin {
   private static boolean augustus$autoWorld = FabricLoader.getInstance().isDevelopmentEnvironment() && Boolean.getBoolean("augustus.autoworld");
   private static int augustus$devTicks = 0;
   private static int augustus$menuTicks = 0;
   private static EventCounter augustus$counter;
   private static double[] augustus$startPos;
   @Unique
   private static int augustus$tickIndex = 0;
   @Shadow
   @Final
   private Queue<FutureTask<?>> f_48187382;
   @Unique
   private static EventGameLoop augustus$lastGameLoop;
   @Unique
   private static boolean augustus$inputDone;
   @Unique
   private static MethodHandle augustus$tickInputHandle;

   @Inject(
      method = "m_81815981",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_28235293:Lnet/minecraft/unmapped/C_97866173;", opcode = 181, shift = Shift.AFTER)
   )
   private void augustus$start(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;

      try {
         mc.blurFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
         mc.blurFramebuffer.m_69154025(0.0F, 0.0F, 0.0F, 0.0F);
         Augustus.getInstance().preStart();
         Augustus.getInstance().start();
         Runtime.getRuntime().addShutdownHook(new Thread(Augustus.getInstance()::stop, "Augustus-ShutdownHook"));
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Démarrage d'Augustus impossible", e);
      }

      if (Augustus.getInstance().getModuleManager() != null) {
         GuiIngameHook hud = new GuiIngameHook(mc);
         mc.f_28235293 = hud;
         mc.ingameGUI = hud;
         AugustusMod.LOGGER.info("Augustus démarré : {} modules", Augustus.getInstance().getModuleManager().getModules().size());
      } else {
         AugustusMod.LOGGER.error("Augustus n'a pas démarré : HUD vanilla conservé");
      }
   }

   @Inject(method = "m_67975642", at = @At("HEAD"))
   private void augustus$devAutoWorld(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (Boolean.getBoolean("augustus.autoworld") && mc.f_26407825 != null && mc.f_28396371 != null) {
         augustus$devTicks++;
         if (augustus$devTicks == 1) {
            mc.f_58088711.f_30564865 = false;
         }

         if (augustus$devTicks == 100) {
            augustus$counter = new EventCounter();
            augustus$counter.start();
            C_23708450.m_57566831(mc.f_58088711.f_15607202.m_31350030(), true);
         }

         if (augustus$devTicks == 100) {
            for (String name : System.getProperty("augustus.testmodules", "").split(",")) {
               if (!name.isEmpty()) {
                  boolean off = name.startsWith("-");
                  if (off) {
                     name = name.substring(1);
                  }

                  Module mod = ClientManagers.moduleManager.getModuleByName(name);
                  if (mod == null) {
                     AugustusMod.LOGGER.warn("[dev] module introuvable : " + name);
                  } else {
                     if (mod.isToggled() == off) {
                        mod.toggle();
                     }

                     AugustusMod.LOGGER.info("[dev] module " + name + " actif=" + mod.isToggled());
                  }
               }
            }

            for (String kv : System.getProperty("augustus.testsettings", "").split(",")) {
               if (kv.contains("=")) {
                  try {
                     String[] mk = kv.split("=", 2);
                     String[] ms = mk[0].split("\\.", 2);
                     Object mod = ClientManagers.moduleManager.getModuleByName(ms[0]);
                     Field f = mod.getClass().getField(ms[1]);
                     Object val = f.get(mod);
                     if (val instanceof DoubleValue) {
                        ((DoubleValue)val).setValue(Double.parseDouble(mk[1]));
                     }

                     AugustusMod.LOGGER.info("[dev] réglage " + kv);
                  } catch (Throwable e) {
                     AugustusMod.LOGGER.warn("[dev] réglage impossible : " + kv + " (" + e + ")");
                  }
               }
            }

            AugustusMod.LOGGER
               .info("[dev] blur=" + ClientManagers.moduleManager.blur.isToggled() + " shadow=" + ClientManagers.moduleManager.shadow.isToggled());
            augustus$startPos = new double[]{mc.f_28396371.f_78826675, mc.f_28396371.f_97691941, System.nanoTime()};
         }

         if (augustus$devTicks == 200 && augustus$counter != null) {
            augustus$counter.report();
            double dist = Math.hypot(mc.f_28396371.f_78826675 - augustus$startPos[0], mc.f_28396371.f_97691941 - augustus$startPos[1]);
            double secs = (System.nanoTime() - augustus$startPos[2]) / 1.0E9;
            AugustusMod.LOGGER
               .info(
                  String.format(
                     "[dev] état : sprint=%s, distance=%.2f blocs en 100 ticks, durée réelle=%.2f s, gamma=%.2f",
                     mc.f_28396371.m_27780286(),
                     dist,
                     secs,
                     mc.f_58088711.f_38408446
                  )
               );
            C_23708450.m_57566831(mc.f_58088711.f_15607202.m_31350030(), false);
         }

         if (augustus$devTicks == 140 || augustus$devTicks == 141 || augustus$devTicks == 142) {
            C_23708450.m_48437315(mc.f_58088711.f_16700522.m_31350030());
         }

         if (augustus$devTicks == 150 && Boolean.getBoolean("augustus.testclickgui")) {
            AugustusMod.LOGGER.info("[dev] ouverture de la ClickGui");
            ClientManagers.moduleManager.clickGui.toggle();
         }

         if (augustus$devTicks == 90 && !System.getProperty("augustus.testconfig", "").isEmpty()) {
            Augustus.getInstance().getConfigManager().moduleConfigStorage.loadConfig(System.getProperty("augustus.testconfig"), "configs");

            for (String n : new String[]{"KillAura", "ProjectileAimBot", "AutoRodNew", "Scaffold", "Hotbar"}) {
               Module m = ClientManagers.moduleManager.getModuleByName(n);
               if (m != null) {
                  AugustusMod.LOGGER
                     .info("[dev] " + n + " touche=" + m.getKeyCode() + " mode=" + (n.equals("Hotbar") ? ((Hotbar)m).mode.getSelectedValue() : ""));
               }
            }
         }

         if (augustus$devTicks >= 95 && augustus$devTicks <= 300 && mc.f_70816363 != null && !Boolean.getBoolean("augustus.testclickgui")) {
            mc.m_52715402(null);
         }

         if (augustus$devTicks >= 95 && augustus$devTicks <= 100) {
            mc.f_28396371.f_03549461 = 45.0F;
         }

         if (augustus$devTicks == 100 || augustus$devTicks == 300) {
            AugustusMod.LOGGER
               .info(
                  "[dev] capture "
                     + C_51413985.m_82944719(mc.f_25803373, "augustus-test-" + augustus$devTicks + ".png", mc.f_31800787, mc.f_74192110, mc.f_14235564)
               );
         }
      }

      if (augustus$autoWorld && mc.f_26407825 == null && ++augustus$menuTicks > 100) {
         augustus$autoWorld = false;
         String target = System.getProperty("augustus.autoconnect", "");
         if (!target.isEmpty()) {
            AugustusMod.LOGGER.info("[dev] connexion au serveur de test " + target);
            String[] hp = target.split(":");
            mc.m_52715402(new C_43496149(mc.f_70816363, mc, hp[0], hp.length > 1 ? Integer.parseInt(hp[1]) : 25565));
            return;
         }

         AugustusMod.LOGGER.info("[dev] création du monde de test");
         mc.m_16362034("augustus-test", "augustus-test", new C_06007608(0L, C_36868821.f_11202516, false, false, C_61837504.f_74160535));
      }
   }

   @Inject(method = "m_81815981", at = @At("TAIL"))
   private void augustus$initBaritone(CallbackInfo ci) {
      try {
         BaritoneAPI.getProvider().getPrimaryBaritone();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Baritone n'a pas pu démarrer", e);
      }
   }

   @Inject(
      method = "m_97212553",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_31706472(Ljava/lang/String;)V", args = "ldc=tick", shift = Shift.AFTER)
   )
   private void augustus$preTicks(CallbackInfo ci) {
      augustus$tickIndex = 0;

      try {
         ClientManagers.moduleManager.rotationHandler.framesSinceLastTick++;
      } catch (Throwable e) {
      }

      if (((Minecraft)(Object)this).f_45385386.f_92994442 > 0) {
         TickListener.postTick(TickPhase.PRE);
      }
   }

   @Inject(
      method = "m_97212553",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_00042816(Ljava/lang/String;)V", args = "ldc=preRenderErrors")
   )
   private void augustus$postTicks(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (mc.f_45385386.f_92994442 > 0) {
         mc.ranMultipleTicks = mc.f_45385386.f_92994442 > 1;
         TickListener.postTick(TickPhase.POST);

         try {
            RotationHandler rh = ClientManagers.moduleManager.rotationHandler;
            rh.framesPerTick = rh.framesSinceLastTick;
            rh.framesSinceLastTick = 0;
         } catch (Throwable e) {
         }

         mc.previousScreen = mc.f_70816363;
      }
   }

   @Inject(method = "m_67975642", at = @At("HEAD"))
   private void augustus$tickEarly(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      mc.remainingTicksInFrame = Math.max(0, mc.f_45385386.f_92994442 - 1 - augustus$tickIndex);

      try {
         ModuleManager mm0 = ClientManagers.moduleManager;
         if (mm0 != null && mm0.packetHandler.eventToHandlePacket.getSelectedValue().equals("Tick")) {
            this.augustus$runTasks();
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Tâches réseau (tick)", e);
      }

      try {
         mc.previousObjectMouseOver = Ctors.new_HitResult(mc.lastObjectMouseOver);
         if (mc.f_26407825 != null
            && mc.f_28396371 != null
            && (augustus$tickIndex == 0 || ClientManagers.moduleManager.rotationHandler.rotationMode.getSelectedValue().equals("Tick"))) {
            RotationController rot = Augustus.getInstance().getRotationController();
            rot.beginRotationTick(new Rotation(mc.f_28396371.f_80130373, mc.f_28396371.f_03549461), augustus$tickIndex + 1);
            TickListener.postTick(TickPhase.EARLY);
            rot.applyServerRotation();
            InventoryCloseListener.postInventoryClose();
         }

         if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
            BiFunction next = TickEvent.createNextProvider();

            for (IBaritone b : BaritoneAPI.getProvider().getAllBaritones()) {
               IPlayerContext ctx = b.getPlayerContext();
               TickEvent.Type type = ctx.player() != null && ctx.world() != null ? TickEvent.Type.IN : TickEvent.Type.OUT;
               b.getGameEventHandler().onTick((TickEvent)next.apply(EventState.PRE, type));
            }
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Tick (rotations)", e);
      }
   }

   @Inject(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_09175101(F)V", shift = Shift.AFTER))
   private void augustus$afterPick(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;

      try {
         if (Augustus.getInstance().getModuleManager().smartRaytrace.isToggled()) {
            Augustus.getInstance().getModuleManager().smartRaytrace.updateSmartRaytrace();
         }

         if (mc.f_26407825 != null && mc.f_28396371 != null) {
            RayCastListener.postRayCast();
            mc.lastObjectMouseOver = Ctors.new_HitResult(mc.f_81460813);
         }

         boolean hitLiving = mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
         mc.ticksLookingAtEntity = hitLiving ? mc.ticksLookingAtEntity + 1 : 0;
         mc.ticksNotLookingAtEntity = hitLiving ? 0 : mc.ticksNotLookingAtEntity + 1;
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Tick (raycast)", e);
      }
   }

   @Redirect(method = "m_67975642", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_12143847:I", opcode = 181, ordinal = 0))
   private void augustus$attackCooldown(Minecraft mc, int value) {
      boolean keep = false;

      try {
         keep = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.inInv.getValue();
      } catch (Throwable e) {
      }

      if (!keep) {
         mc.f_12143847 = value;
      }
   }

   @Inject(method = "m_67975642", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_34691537:I", opcode = 180, ordinal = 0))
   private void augustus$tickMain(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (mc.isNotInGui()) {
         mc.ticksWithoutScreen++;
      } else {
         mc.ticksWithoutScreen = 0;
      }

      TickListener.postTick(TickPhase.TICK);
   }

   @Inject(method = "m_67975642", at = @At("TAIL"))
   private void augustus$tickLate(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      augustus$tickIndex++;
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         TickListener.postTick(TickPhase.LATE);
      }

      try {
         if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
            BiFunction next = TickEvent.createNextProvider();

            for (IBaritone b : BaritoneAPI.getProvider().getAllBaritones()) {
               IPlayerContext ctx = b.getPlayerContext();
               TickEvent.Type type = ctx.player() != null && ctx.world() != null ? TickEvent.Type.IN : TickEvent.Type.OUT;
               b.getGameEventHandler().onPostTick((TickEvent)next.apply(EventState.POST, type));
            }
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Tick (Baritone)", e);
      }
   }

   @WrapWithCondition(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_23708450;m_57566831(IZ)V", ordinal = 0))
   private boolean augustus$mouseKey(int key, boolean pressed) {
      return !KeyListener.postKey(Mouse.getEventButton(), true, Mouse.getEventButtonState(), KeyInputSource.MOUSE).isCancelled();
   }

   @WrapWithCondition(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_23708450;m_57566831(IZ)V", ordinal = 1))
   private boolean augustus$keyboardKey(int key, boolean pressed) {
      return !KeyListener.postKey(key, false, Keyboard.getEventKeyState(), KeyInputSource.KEYBOARD).isCancelled();
   }

   @Inject(method = "m_17688331", at = @At("HEAD"), cancellable = true)
   private void augustus$hudRenderTarget(CallbackInfoReturnable<C_06196994> cir) {
      Minecraft mc = (Minecraft)(Object)this;
      if (BlurShadowManager.isHudCompositionActive() && mc.blurFramebuffer != null) {
         cir.setReturnValue(mc.blurFramebuffer);
      }
   }

   @Inject(method = "m_60801884", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_74192110:I", opcode = 181, shift = Shift.AFTER))
   private void augustus$resize(int width, int height, CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      WindowResizeListener.postWindowResize(mc.f_31800787, mc.f_74192110);
   }

   @Inject(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;m_86051941()V", shift = Shift.AFTER))
   private void augustus$keyboardToggles(CallbackInfo ci) {
      if (((Minecraft)(Object)this).f_70816363 == null) {
         try {
            ToggleUtil.onKeyboardInput(false);
         } catch (Throwable e) {
            AugustusMod.LOGGER.error("Raccourci clavier", e);
         }
      }
   }

   @Inject(
      method = "m_67975642",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventButton()I", ordinal = 0, shift = Shift.AFTER, remap = false)
   )
   private void augustus$mouseToggles(CallbackInfo ci) {
      try {
         ToggleUtil.onMouseInput(false);
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Raccourci souris", e);
      }
   }

   @Inject(method = "m_67975642", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_16905843:J", opcode = 181, shift = Shift.AFTER))
   private void augustus$flushToggles(CallbackInfo ci) {
      try {
         ToggleUtil.flushPendingToggles();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Bascule des modules", e);
      }
   }

   @Inject(
      method = "m_97212553",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_31706472(Ljava/lang/String;)V", args = "ldc=scheduledExecutables")
   )
   private void augustus$afterTimers(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;

      try {
         augustus$lastGameLoop = null;
         if (mc.realTimer != null) {
            if (mc.f_91843158 && mc.f_26407825 != null) {
               float pt = mc.realTimer.f_09102819;
               mc.realTimer.m_32485346();
               mc.realTimer.f_09102819 = pt;
            } else {
               mc.realTimer.m_32485346();
            }
         }

         MouseWheelTracker wheel = Augustus.getInstance().getMouseWheelTracker();
         if (wheel != null) {
            wheel.pollMouseWheel();
         }

         ModuleManager mm = ClientManagers.moduleManager;
         if (mm == null) {
            return;
         }

         if (mc.realTimer != null && mm.timeManipulation.isToggled()) {
            int gameTicks = mc.f_45385386.f_92994442;
            int realTicks = mc.realTimer.f_92994442;
            if (realTicks >= 1) {
               mc.projectedRealTicks = mc.realElapsedTicks + realTicks;
               mc.projectedGameTicks = mc.gameElapsedTicks + gameTicks;
               int diff = (int)(mc.projectedRealTicks - mc.projectedGameTicks);
               mc.skipGameTick = mm.timeManipulation.shouldChargeTick(diff);
               if (mc.skipGameTick) {
                  mc.projectedGameTicks -= gameTicks;
               }
            }

            if (mc.skipGameTick) {
               mc.f_45385386.f_92994442 = 0;
               mc.f_45385386.f_09102819 = 0.0F;
            }

            int available = (int)(mc.gameElapsedTicks + mc.f_45385386.f_92994442 - (mc.realElapsedTicks + mc.realTimer.f_92994442));
            if (!mc.skipGameTick) {
               if (available < mm.timeManipulation.minTicksAvailable.getValue() - 1.0 && mc.f_26407825 != null) {
                  EventTimer ev = TimerListener.onTimer(0, mc.realTimer.f_18308006, TimerEventType.TIMER);
                  mc.f_45385386.f_18308006 = ev.getTimerSpeed();
                  if (mc.f_45385386.f_92994442 >= 1) {
                     ev = TimerListener.onTimer(0, mc.realTimer.f_18308006, TimerEventType.TICK);
                     mc.f_45385386.f_92994442 = mc.f_45385386.f_92994442
                        + (int)Math.min((double)ev.getExtraTicks(), mm.timeManipulation.minTicksAvailable.getValue() - available);
                  }
               } else {
                  mc.f_45385386.f_18308006 = mc.realTimer.f_18308006;
                  if (available < mm.timeManipulation.minTicksAvailable.getValue() && mc.realTimer.f_92994442 >= 1) {
                     boolean had = mc.f_45385386.f_92994442 >= 1;
                     mc.f_45385386.copyFrom(mc.realTimer);
                     if (had) {
                        mc.f_45385386.f_92994442 -= available;
                     }
                  }
               }
            }
         } else {
            mc.skipGameTick = false;
         }

         if (mc.realTimer != null) {
            mc.realElapsedTicks = mc.realElapsedTicks + mc.realTimer.f_92994442;
            mc.gameElapsedTicks = mc.gameElapsedTicks + mc.f_45385386.f_92994442;
            mc.realTotalTicks = (float)mc.realElapsedTicks + mc.realTimer.f_15357361;
            mc.gameTotalTicks = (float)mc.gameElapsedTicks + mc.f_45385386.f_15357361;
         }

         if (mc.f_28396371 != null && mc.f_26407825 != null) {
            EventGameLoop ev = GameLoopListener.onGameLoop(mc.f_45385386.f_92994442, mc.f_45385386.f_09102819);
            augustus$lastGameLoop = ev;
            mc.f_45385386.f_92994442 = ev.getElapsedTicks();
            mc.f_45385386.f_09102819 = ev.getRenderPartialTicks();
            String macro = mm.packetHandler.macroDelayModes.getSelectedValue();
            if (mc.f_45385386.f_92994442 >= 1 && (macro.equals("OtherMacroDelay") || macro.equals("ExperimentalMacroDelay"))) {
               PacketFlushMarker marker = new PacketFlushMarker();
               marker.tickBoundary = true;
               mc.m_55181026().m_35397109().receivePacketAsync(marker);
               mm.packetHandler.setFlushingPackets(false);
            }
         }

         if (mc.priorityScheduledTasks != null) {
            synchronized (mc.priorityScheduledTasks) {
               while (!mc.priorityScheduledTasks.isEmpty()) {
                  C_11429682.m_82911414((FutureTask)mc.priorityScheduledTasks.poll(), LogManager.getLogger());
               }
            }
         }

         if (mc.skipGameTick && mm.timeManipulation.updateEntityPositions.getValue() && mc.realTimer != null) {
            for (int i = 0; i < mc.realTimer.f_92994442; i++) {
               mm.timeManipulation.updateOtherEntities();
            }
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Boucle de jeu (timers)", e);
      }
   }

   @Unique
   private void augustus$runTasks() {
      synchronized (this.f_48187382) {
         while (!this.f_48187382.isEmpty()) {
            C_11429682.m_82911414(this.f_48187382.poll(), LogManager.getLogger());
         }
      }
   }

   @WrapOperation(method = "m_97212553", at = @At(value = "INVOKE", target = "Ljava/util/Queue;isEmpty()Z", ordinal = 0), require = 0)
   private boolean augustus$frameTasksGate(Queue<?> queue, Operation<Boolean> original) {
      try {
         Minecraft mc = (Minecraft)(Object)this;
         ModuleManager mm = ClientManagers.moduleManager;
         if (mm != null) {
            if (mm.packetHandler.macroDelayModes.getSelectedValue().equals("ExperimentalMacroDelay") && mm.packetHandler.isFlushingPackets()) {
               return true;
            }

            if (!mm.packetHandler.eventToHandlePacket.getSelectedValue().equals("Vanilla")) {
               return true;
            }

            if (mm.timeManipulation.isToggled()
               && mc.skipGameTick
               && !mm.timeManipulation.updateEntityPositions.getValue()
               && mm.timeManipulation.correct.getValue()) {
               return true;
            }

            EventGameLoop ev = augustus$lastGameLoop;
            if (ev != null && ev.isSkipRender() && ev.isAllowSkipRender()) {
               return true;
            }
         }
      } catch (Throwable e) {
      }

      return (Boolean)original.call(new Object[]{queue});
   }

   @WrapWithCondition(method = "m_97212553", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_15723796;m_01993877()V"), require = 0)
   private boolean augustus$toast(C_15723796 toast) {
      try {
         return !ClientManagers.moduleManager.antiAchievement.isToggled();
      } catch (Throwable e) {
         return true;
      }
   }

   @Inject(method = "m_97212553", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;m_66101954()V"), require = 0)
   private void augustus$motionBlur(CallbackInfo ci) {
      try {
         MotionBlur mb = ClientManagers.moduleManager.motionBlur;
         if (mb.isToggled() && GpuVendorDetector.isNvidia()) {
            mb.applyMotionBlur();
         }
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_67975642", at = @At("HEAD"))
   private void augustus$resetInput(CallbackInfo ci) {
      augustus$inputDone = false;
   }

   private boolean augustus$isInputKey(C_23708450 k) {
      C_76792751 o = ((Minecraft)(Object)this).f_58088711;
      if (k != o.f_09184409 && k != o.f_53542110 && k != o.f_02302636 && k != o.f_38000340 && k != o.f_16700522 && k != o.f_49149367 && k != o.f_77334082) {
         for (C_23708450 h : o.f_81621289) {
            if (k == h) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @WrapOperation(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_23708450;m_37810647()Z"))
   private boolean augustus$consumeClick(C_23708450 key, Operation<Boolean> original) {
      Minecraft mc = (Minecraft)(Object)this;
      if (!augustus$inputDone && key == mc.f_58088711.f_81621289[0] && Augustus.getInstance().getModuleManager() != null) {
         augustus$inputDone = true;

         try {
            if (augustus$tickInputHandle == null) {
               augustus$tickInputHandle = MethodHandles.lookup().findVirtual(Minecraft.class, "augustus$tickInput", MethodType.methodType(void.class));
            }

            augustus$tickInputHandle.invoke((Minecraft)mc);
         } catch (Throwable e) {
            AugustusMod.LOGGER.error("Entrées en jeu (Augustus)", e);
         }
      }

      return augustus$inputDone && this.augustus$isInputKey(key) ? false : (Boolean)original.call(new Object[]{key});
   }

   @WrapOperation(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_23708450;m_70603120()Z"))
   private boolean augustus$isPressed(C_23708450 key, Operation<Boolean> original) {
      Minecraft mc = (Minecraft)(Object)this;
      if (augustus$inputDone) {
         if (key == mc.f_58088711.f_49149367) {
            return mc.f_28396371 != null && mc.f_28396371.m_14571956();
         }

         if (key == mc.f_58088711.f_16700522) {
            return false;
         }
      }

      return (Boolean)original.call(new Object[]{key});
   }

   @WrapWithCondition(method = "m_67975642", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;m_77225877(Z)V"))
   private boolean augustus$vanillaMouseDown(Minecraft mc, boolean down) {
      return !augustus$inputDone;
   }

   @Inject(method = "m_81815981", at = @At("HEAD"))
   private void augustus$initHead(CallbackInfo ci) {
      try {
         RawMouseInputThread.INSTANCE.start();
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("Souris brute indisponible : " + e);
      }
   }

   @Inject(
      method = "m_81815981",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_58088711:Lnet/minecraft/unmapped/C_76792751;", opcode = 181, shift = Shift.AFTER)
   )
   private void augustus$afterOptions(CallbackInfo ci) {
      try {
         KeyBindingStatics.rebuildMovementKeyMap();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Touches de mouvement", e);
      }
   }

   @Inject(method = "m_81815981", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;m_19170469()V", shift = Shift.AFTER))
   private void augustus$afterDisplay(CallbackInfo ci) {
      try {
         AbstractSkeletonRenderer.captureModelViewMatrix();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Matrice SkeletonESP", e);
      }
   }

   @Inject(
      method = "m_81815981",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_50256989:Lnet/minecraft/unmapped/C_49760106;", opcode = 181, shift = Shift.AFTER)
   )
   private void augustus$rawMouse(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;

      try {
         RawMouseHelper raw = new RawMouseHelper();
         mc.f_50256989 = raw;
         mc.mouseHelper = raw;
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Souris brute", e);
      }
   }

   @Inject(method = "m_57091929", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_12143847:I", opcode = 181, shift = Shift.AFTER))
   private void augustus$lockMouse(CallbackInfo ci) {
      try {
         Augustus.getInstance().getModuleManager().saveMoveKeys.resetInGameTicks();
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_53086118", at = @At("HEAD"), cancellable = true)
   private void augustus$maxFramerate(CallbackInfoReturnable<Integer> cir) {
      try {
         Minecraft mc = (Minecraft)(Object)this;
         ModuleManager mm = Augustus.getInstance().getModuleManager();
         if (mm == null) {
            return;
         }

         boolean active = Display.isActive();
         if (mm.clientSettings.removeFramerateLimitInScreens.getValue() && active) {
            cir.setReturnValue(mc.f_58088711.f_35709851);
         } else if (!active && mm.clientSettings.limitFrameRateIfScreenNotFocused.getValue()) {
            cir.setReturnValue(30);
         }
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_87006267", at = @At("TAIL"))
   private void augustus$fullscreen(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      WindowResizeListener.postWindowResize(mc.f_31800787, mc.f_74192110);
   }

   @Inject(method = "m_16362034", at = @At("TAIL"))
   private void augustus$singleplayerPresence(CallbackInfo ci) {
      try {
         Augustus.getInstance().getDiscordRpcManager().updatePresence("Playing lonely in singleplayer", "Ingame");
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_42765535", at = @At("HEAD"))
   private void augustus$shutdown(CallbackInfo ci) {
      try {
         Augustus.getInstance().stop();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Arrêt d'Augustus", e);
      }

      try {
         Augustus.getInstance().getDiscordRpcManager().shutdown();
      } catch (Throwable e) {
      }
   }

   @Inject(
      method = "m_67975642",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_00042816(Ljava/lang/String;)V", args = "ldc=mouse")
   )
   private void augustus$restoreKeys(CallbackInfo ci) {
      try {
         Augustus.getInstance().getModuleManager().saveMoveKeys.restoreKeyStates();
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_52715402", at = @At("TAIL"))
   private void augustus$openScreen(C_85740840 ignored, CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;

      try {
         mc.lastDisplayedScreen = mc.f_70816363;
         if (mc.f_28396371 != null) {
            mc.f_28396371.setSpoofedScreen(mc.f_70816363);
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("openScreen", e);
      }
   }
}
