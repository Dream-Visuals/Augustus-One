package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.events.KeyInputSource;
import net.augustus.events.TickPhase;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.utils.input.ToggleUtil;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.render.ResizableFramebuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.augustus.events.listeners.WindowResizeListener;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.render.pipeline.RenderTarget;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

/**
 * Crochets d'Augustus dans Minecraft : démarrage, boucle de jeu, tick, touches.
 * Version patchée : Minecraft.startGame / runGameLoop / runTick (HOOKS-DIFF.md).
 */
@Mixin(Minecraft.class)
public abstract class MinecraftHookMixin {
	/** Juste après la création du HUD : HUD d'Augustus, framebuffer de flou, démarrage du client. */
	@Inject(method = "init", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gui:Lnet/minecraft/client/gui/GameGui;", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$start(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		try {
			mc.blurFramebuffer = new ResizableFramebuffer(mc.width, mc.height, true);
			mc.blurFramebuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
			Augustus.getInstance().preStart();
			Augustus.getInstance().start();
			Runtime.getRuntime().addShutdownHook(new Thread(Augustus.getInstance()::stop, "Augustus-ShutdownHook"));
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Démarrage d'Augustus impossible", t);
		}
		// Le HUD d'Augustus n'est installé que si le client a vraiment démarré (sinon on garde le HUD vanilla).
		if (Augustus.getInstance().getModuleManager() != null) {
			GuiIngameHook hud = new GuiIngameHook(mc);
			mc.gui = hud;
			mc.ingameGUI = hud;
			AugustusMod.LOGGER.info("Augustus démarré : {} modules", Augustus.getInstance().getModuleManager().getModules().size());
		} else {
			AugustusMod.LOGGER.error("Augustus n'a pas démarré : HUD vanilla conservé");
		}
	}

	/** Client de dev uniquement : -Daugustus.autoworld=true crée et rejoint un monde plat pour tester. */
	private static boolean augustus$autoWorld = net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment() && Boolean.getBoolean("augustus.autoworld");

	private static int augustus$devTicks = 0;
	private static int augustus$menuTicks = 0;
	private static fr.augustusfabric.dev.EventCounter augustus$counter;
	private static double[] augustus$startPos;

	@Inject(method = "tick", at = @At("HEAD"))
	private void augustus$devAutoWorld(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		if (Boolean.getBoolean("augustus.autoworld") && mc.world != null && mc.player != null) {
			augustus$devTicks++;
			if (augustus$devTicks == 1) mc.options.pauseOnUnfocus = false;
			if (augustus$devTicks == 100) { augustus$counter = new fr.augustusfabric.dev.EventCounter(); augustus$counter.start(); KeyBinding.set(mc.options.forwardKey.getKeyCode(), true); }
			if (augustus$devTicks == 100) {
				for (String name : System.getProperty("augustus.testmodules", "").split(",")) {
					if (name.isEmpty()) continue;
					boolean off = name.startsWith("-");
					if (off) name = name.substring(1);
					net.augustus.modules.Module mod = net.augustus.ClientManagers.moduleManager.getModuleByName(name);
					if (mod == null) { AugustusMod.LOGGER.warn("[dev] module introuvable : " + name); continue; }
					if (mod.isToggled() == off) mod.toggle();
					AugustusMod.LOGGER.info("[dev] module " + name + " actif=" + mod.isToggled());
				}
				// réglages de test : -Daugustus.testsettings=Timer.time=2.0,...
				for (String kv : System.getProperty("augustus.testsettings", "").split(",")) {
					if (!kv.contains("=")) continue;
					try {
						String[] mk = kv.split("=", 2), ms = mk[0].split("\\.", 2);
						Object mod = net.augustus.ClientManagers.moduleManager.getModuleByName(ms[0]);
						java.lang.reflect.Field f = mod.getClass().getField(ms[1]);
						Object val = f.get(mod);
						if (val instanceof net.augustus.settings.DoubleValue) ((net.augustus.settings.DoubleValue) val).setValue(Double.parseDouble(mk[1]));
						AugustusMod.LOGGER.info("[dev] réglage " + kv);
					} catch (Throwable t) { AugustusMod.LOGGER.warn("[dev] réglage impossible : " + kv + " (" + t + ")"); }
				}
				AugustusMod.LOGGER.info("[dev] blur=" + net.augustus.ClientManagers.moduleManager.blur.isToggled() + " shadow=" + net.augustus.ClientManagers.moduleManager.shadow.isToggled());
				augustus$startPos = new double[]{mc.player.x, mc.player.z, System.nanoTime()};
			}
			if (augustus$devTicks == 200 && augustus$counter != null) {
				augustus$counter.report();
				double dist = Math.hypot(mc.player.x - augustus$startPos[0], mc.player.z - augustus$startPos[1]);
				double secs = (System.nanoTime() - augustus$startPos[2]) / 1e9;
				AugustusMod.LOGGER.info(String.format("[dev] état : sprint=%s, distance=%.2f blocs en 100 ticks, durée réelle=%.2f s, gamma=%.2f", mc.player.isSprinting(), dist, secs, mc.options.gamma));
				KeyBinding.set(mc.options.forwardKey.getKeyCode(), false);
			}
			if (augustus$devTicks == 140 || augustus$devTicks == 141 || augustus$devTicks == 142) KeyBinding.click(mc.options.attackKey.getKeyCode());
			if (augustus$devTicks == 150 && Boolean.getBoolean("augustus.testclickgui")) {
				AugustusMod.LOGGER.info("[dev] ouverture de la ClickGui");
				net.augustus.ClientManagers.moduleManager.clickGui.toggle();
			}
			if (augustus$devTicks == 90 && !System.getProperty("augustus.testconfig", "").isEmpty()) {
				net.augustus.Augustus.getInstance().getConfigManager().moduleConfigStorage.loadConfig(System.getProperty("augustus.testconfig"), "configs");
				for (String n : new String[]{"KillAura", "ProjectileAimBot", "AutoRodNew", "Scaffold", "Hotbar"}) {
					net.augustus.modules.Module m = net.augustus.ClientManagers.moduleManager.getModuleByName(n);
					if (m != null) AugustusMod.LOGGER.info("[dev] " + n + " touche=" + m.getKeyCode() + " mode=" + (n.equals("Hotbar") ? ((net.augustus.modules.render.Hotbar) m).mode.getSelectedValue() : ""));
				}
			}
			if (augustus$devTicks >= 95 && augustus$devTicks <= 300 && mc.screen != null && !Boolean.getBoolean("augustus.testclickgui")) mc.openScreen(null); // fenêtre sans focus : menu pause
			if (augustus$devTicks >= 95 && augustus$devTicks <= 100) mc.player.pitch = 45.0F; // regarde le sol pour la capture
			if (augustus$devTicks == 100 || augustus$devTicks == 300) {
				AugustusMod.LOGGER.info("[dev] capture " + net.minecraft.client.Screenshot.take(mc.gameDir, "augustus-test-" + augustus$devTicks + ".png", mc.width, mc.height, mc.renderTarget));
			}
		}
		if (augustus$autoWorld && mc.world == null && ++augustus$menuTicks > 100) {
			augustus$autoWorld = false;
			String target = System.getProperty("augustus.autoconnect", "");
			if (!target.isEmpty()) {
				AugustusMod.LOGGER.info("[dev] connexion au serveur de test " + target);
				String[] hp = target.split(":");
				mc.openScreen(new net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen(mc.screen, mc, hp[0], hp.length > 1 ? Integer.parseInt(hp[1]) : 25565));
				return;
			}
			AugustusMod.LOGGER.info("[dev] création du monde de test");
			mc.startGame("augustus-test", "augustus-test", new net.minecraft.world.WorldSettings(0L, net.minecraft.world.WorldSettings.GameMode.CREATIVE, false, false, net.minecraft.world.gen.WorldGeneratorType.FLAT));
		}
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void augustus$initBaritone(CallbackInfo ci) {
		try {
			BaritoneAPI.getProvider().getPrimaryBaritone();
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Baritone n'a pas pu démarrer", t);
		}
	}

	// ---- boucle de jeu : PRE avant les ticks de la frame, POST après ----
	@Inject(method = "runGame", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V", args = "ldc=tick", shift = At.Shift.AFTER))
	private void augustus$preTicks(CallbackInfo ci) {
		augustus$tickIndex = 0;
		try { net.augustus.ClientManagers.moduleManager.rotationHandler.framesSinceLastTick++; } catch (Throwable ignored) { }
		if (((Minecraft) (Object) this).timer.ticksThisFrame > 0) TickListener.postTick(TickPhase.PRE);
	}

	@Inject(method = "runGame", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=preRenderErrors"))
	private void augustus$postTicks(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.timer.ticksThisFrame > 0) {
			mc.ranMultipleTicks = mc.timer.ticksThisFrame > 1;
			TickListener.postTick(TickPhase.POST);
			try {
				net.augustus.modules.misc.RotationHandler rh = net.augustus.ClientManagers.moduleManager.rotationHandler;
				rh.framesPerTick = rh.framesSinceLastTick;
				rh.framesSinceLastTick = 0;
			} catch (Throwable ignored) { }
			mc.previousScreen = mc.screen;
		}
	}

	// ---- tick ----
	/** Index du tick dans la frame courante (0 = premier), comme le paramètre de runTick patché. */
	@org.spongepowered.asm.mixin.Unique private static int augustus$tickIndex = 0;

	@Inject(method = "tick", at = @At("HEAD"))
	private void augustus$tickEarly(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		// runTick(n, index) patché : ticks restants dans l'image (KillAura/AutoClicker « NoLoopHit »)
		mc.remainingTicksInFrame = Math.max(0, mc.timer.ticksThisFrame - 1 - augustus$tickIndex);
		// PacketHandler « EventToHandlePacket = Tick » : les tâches réseau sont traitées au début de chaque tick
		try {
			net.augustus.modules.ModuleManager mm0 = net.augustus.ClientManagers.moduleManager;
			if (mm0 != null && mm0.packetHandler.eventToHandlePacket.getSelectedValue().equals("Tick")) augustus$runTasks();
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Tâches réseau (tick)", t);
		}
		try {
			mc.previousObjectMouseOver = fr.augustusfabric.compat.Ctors.new_HitResult(mc.lastObjectMouseOver);
			if (mc.world != null && mc.player != null && (augustus$tickIndex == 0
					|| net.augustus.ClientManagers.moduleManager.rotationHandler.rotationMode.getSelectedValue().equals("Tick"))) {
				net.augustus.utils.rotation.RotationController rot = Augustus.getInstance().getRotationController();
				rot.beginRotationTick(new net.augustus.utils.rotation.Rotation(mc.player.yaw, mc.player.pitch), augustus$tickIndex + 1);
				TickListener.postTick(TickPhase.EARLY);
				rot.applyServerRotation();
				net.augustus.events.listeners.InventoryCloseListener.postInventoryClose();
			}
			if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
				java.util.function.BiFunction next = baritone.api.event.events.TickEvent.createNextProvider();
				for (baritone.api.IBaritone b : (Iterable<baritone.api.IBaritone>) (Iterable) BaritoneAPI.getProvider().getAllBaritones()) {
					baritone.api.utils.IPlayerContext ctx = b.getPlayerContext();
					baritone.api.event.events.TickEvent.Type type = ctx.player() != null && ctx.world() != null ? baritone.api.event.events.TickEvent.Type.IN : baritone.api.event.events.TickEvent.Type.OUT;
					b.getGameEventHandler().onTick((baritone.api.event.events.TickEvent) next.apply(baritone.api.event.events.type.EventState.PRE, type));
				}
			}
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Tick (rotations)", t);
		}
	}

	/** Juste après le calcul de la cible visée : SmartRaytrace, événement RayCast, compteurs de visée. */
	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;pick(F)V", shift = At.Shift.AFTER))
	private void augustus$afterPick(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		try {
			if (Augustus.getInstance().getModuleManager().smartRaytrace.isToggled()) Augustus.getInstance().getModuleManager().smartRaytrace.updateSmartRaytrace();
			if (mc.world != null && mc.player != null) {
				net.augustus.events.listeners.RayCastListener.postRayCast();
				mc.lastObjectMouseOver = fr.augustusfabric.compat.Ctors.new_HitResult(mc.crosshairTarget);
			}
			boolean hitLiving = mc.crosshairTarget != null && mc.crosshairTarget.type == net.minecraft.world.HitResult.Type.ENTITY && mc.crosshairTarget.entity instanceof net.minecraft.entity.living.LivingEntity;
			mc.ticksLookingAtEntity = hitLiving ? mc.ticksLookingAtEntity + 1 : 0;
			mc.ticksNotLookingAtEntity = hitLiving ? 0 : mc.ticksNotLookingAtEntity + 1;
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Tick (raycast)", t);
		}
	}

	/** Écran ouvert : KillAura « InInv » garde la possibilité d'attaquer. */
	@org.spongepowered.asm.mixin.injection.Redirect(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;attackCooldown:I", opcode = org.objectweb.asm.Opcodes.PUTFIELD, ordinal = 0))
	private void augustus$attackCooldown(Minecraft mc, int value) {
		boolean keep = false;
		try { keep = net.augustus.ClientManagers.moduleManager.killAura.isToggled() && net.augustus.ClientManagers.moduleManager.killAura.inInv.getValue(); } catch (Throwable ignored) { }
		if (!keep) mc.attackCooldown = value;
	}

	@Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;joinPlayerCounter:I", opcode = org.objectweb.asm.Opcodes.GETFIELD, ordinal = 0))
	private void augustus$tickMain(CallbackInfo ci) {
		// runTick patché : compteur de ticks sans écran, juste après le bloc d'entrées (resté hors de augustus$tickInput).
		// Toujours à 0 avant la 0.0.21 : KillAura ne cliquait jamais et le retour de rotation restait figé.
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.isNotInGui()) mc.ticksWithoutScreen++;
		else mc.ticksWithoutScreen = 0;
		TickListener.postTick(TickPhase.TICK);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void augustus$tickLate(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		augustus$tickIndex++;
		if (mc.world != null && mc.player != null) TickListener.postTick(TickPhase.LATE);
		try {
			if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
				java.util.function.BiFunction next = baritone.api.event.events.TickEvent.createNextProvider();
				for (baritone.api.IBaritone b : (Iterable<baritone.api.IBaritone>) (Iterable) BaritoneAPI.getProvider().getAllBaritones()) {
					baritone.api.utils.IPlayerContext ctx = b.getPlayerContext();
					baritone.api.event.events.TickEvent.Type type = ctx.player() != null && ctx.world() != null ? baritone.api.event.events.TickEvent.Type.IN : baritone.api.event.events.TickEvent.Type.OUT;
					b.getGameEventHandler().onPostTick((baritone.api.event.events.TickEvent) next.apply(baritone.api.event.events.type.EventState.POST, type));
				}
			}
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Tick (Baritone)", t);
		}
	}

	// ---- touches : l'événement peut annuler la touche ----
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/options/KeyBinding;set(IZ)V", ordinal = 0))
	private boolean augustus$mouseKey(int key, boolean pressed) {
		return !KeyListener.postKey(Mouse.getEventButton(), true, Mouse.getEventButtonState(), KeyInputSource.MOUSE).isCancelled();
	}

	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/options/KeyBinding;set(IZ)V", ordinal = 1))
	private boolean augustus$keyboardKey(int key, boolean pressed) {
		return !KeyListener.postKey(key, false, Keyboard.getEventKeyState(), KeyInputSource.KEYBOARD).isCancelled();
	}

	// ---- framebuffers d'Augustus ----
	/** Pendant la composition du HUD, tout le rendu va dans le framebuffer de flou (Minecraft.getFramebuffer patché). */
	@Inject(method = "getRenderTarget", at = @At("HEAD"), cancellable = true)
	private void augustus$hudRenderTarget(CallbackInfoReturnable<RenderTarget> cir) {
		Minecraft mc = (Minecraft) (Object) this;
		if (BlurShadowManager.isHudCompositionActive() && mc.blurFramebuffer != null) cir.setReturnValue(mc.blurFramebuffer);
	}

	/** Redimensionnement : les framebuffers d'Augustus suivent la fenêtre (Minecraft.resize patché). */
	@Inject(method = "resize", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;height:I", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$resize(int width, int height, CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		WindowResizeListener.postWindowResize(mc.width, mc.height);
	}

	// ---- raccourcis des modules (ToggleUtil), comme dans runTick patché ----
	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;handleGuiKeyBindings()V", shift = At.Shift.AFTER))
	private void augustus$keyboardToggles(CallbackInfo ci) {
		if (((Minecraft) (Object) this).screen == null) {
			try { ToggleUtil.onKeyboardInput(false); } catch (Throwable t) { AugustusMod.LOGGER.error("Raccourci clavier", t); }
		}
	}

	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventButton()I", ordinal = 0, shift = At.Shift.AFTER, remap = false))
	private void augustus$mouseToggles(CallbackInfo ci) {
		try { ToggleUtil.onMouseInput(false); } catch (Throwable t) { AugustusMod.LOGGER.error("Raccourci souris", t); }
	}

	@Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;lastTickTime:J", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$flushToggles(CallbackInfo ci) {
		try { ToggleUtil.flushPendingToggles(); } catch (Throwable t) { AugustusMod.LOGGER.error("Bascule des modules", t); }
	}

	// ---- boucle de jeu : timer réel, TimeManipulation, GameLoop (runGameLoop patché) ----
	@Inject(method = "runGame", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V", args = "ldc=scheduledExecutables"))
	private void augustus$afterTimers(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		try {
			augustus$lastGameLoop = null;
			if (mc.realTimer != null) {
				if (mc.paused && mc.world != null) { float pt = mc.realTimer.partialTick; mc.realTimer.advance(); mc.realTimer.partialTick = pt; }
				else mc.realTimer.advance();
			}
			net.augustus.utils.MouseWheelTracker wheel = Augustus.getInstance().getMouseWheelTracker();
			if (wheel != null) wheel.pollMouseWheel();
			net.augustus.modules.ModuleManager mm = net.augustus.ClientManagers.moduleManager;
			if (mm == null) return;
			if (mc.realTimer != null && mm.timeManipulation.isToggled()) {
				int gameTicks = mc.timer.ticksThisFrame, realTicks = mc.realTimer.ticksThisFrame;
				if (realTicks >= 1) {
					mc.projectedRealTicks = mc.realElapsedTicks + realTicks;
					mc.projectedGameTicks = mc.gameElapsedTicks + gameTicks;
					int diff = (int) (mc.projectedRealTicks - mc.projectedGameTicks);
					mc.skipGameTick = mm.timeManipulation.shouldChargeTick(diff);
					if (mc.skipGameTick) mc.projectedGameTicks -= gameTicks;
				}
				if (mc.skipGameTick) { mc.timer.ticksThisFrame = 0; mc.timer.partialTick = 0.0F; }
				int available = (int) (mc.gameElapsedTicks + mc.timer.ticksThisFrame - (mc.realElapsedTicks + mc.realTimer.ticksThisFrame));
				if (!mc.skipGameTick) {
					if (available < mm.timeManipulation.minTicksAvailable.getValue() - 1.0 && mc.world != null) {
						net.augustus.events.EventTimer ev = net.augustus.events.listeners.TimerListener.onTimer(0, mc.realTimer.tpsScale, net.augustus.events.TimerEventType.TIMER);
						mc.timer.tpsScale = ev.getTimerSpeed();
						if (mc.timer.ticksThisFrame >= 1) {
							ev = net.augustus.events.listeners.TimerListener.onTimer(0, mc.realTimer.tpsScale, net.augustus.events.TimerEventType.TICK);
							mc.timer.ticksThisFrame += (int) Math.min(ev.getExtraTicks(), mm.timeManipulation.minTicksAvailable.getValue() - available);
						}
					} else {
						mc.timer.tpsScale = mc.realTimer.tpsScale;
						if (available < mm.timeManipulation.minTicksAvailable.getValue() && mc.realTimer.ticksThisFrame >= 1) {
							boolean had = mc.timer.ticksThisFrame >= 1;
							mc.timer.copyFrom(mc.realTimer);
							if (had) mc.timer.ticksThisFrame -= available;
						}
					}
				}
			} else {
				mc.skipGameTick = false;
			}
			if (mc.realTimer != null) {
				mc.realElapsedTicks += mc.realTimer.ticksThisFrame;
				mc.gameElapsedTicks += mc.timer.ticksThisFrame;
				mc.realTotalTicks = (float) mc.realElapsedTicks + mc.realTimer.tickDelta;
				mc.gameTotalTicks = (float) mc.gameElapsedTicks + mc.timer.tickDelta;
			}
			if (mc.player != null && mc.world != null) {
				net.augustus.events.EventGameLoop ev = net.augustus.events.listeners.GameLoopListener.onGameLoop(mc.timer.ticksThisFrame, mc.timer.partialTick);
				augustus$lastGameLoop = ev;
				mc.timer.ticksThisFrame = ev.getElapsedTicks();
				mc.timer.partialTick = ev.getRenderPartialTicks();
				String macro = mm.packetHandler.macroDelayModes.getSelectedValue();
				if (mc.timer.ticksThisFrame >= 1 && (macro.equals("OtherMacroDelay") || macro.equals("ExperimentalMacroDelay"))) {
					net.augustus.utils.network.PacketFlushMarker marker = new net.augustus.utils.network.PacketFlushMarker();
					marker.tickBoundary = true;
					mc.getNetworkHandler().getConnection().receivePacketAsync(marker);
					mm.packetHandler.setFlushingPackets(false);
				}
			}
			if (mc.priorityScheduledTasks != null) {
				synchronized (mc.priorityScheduledTasks) {
					while (!mc.priorityScheduledTasks.isEmpty()) net.minecraft.util.Utils.run((java.util.concurrent.FutureTask) mc.priorityScheduledTasks.poll(), org.apache.logging.log4j.LogManager.getLogger());
				}
			}
			if (mc.skipGameTick && mm.timeManipulation.updateEntityPositions.getValue() && mc.realTimer != null)
				for (int i = 0; i < mc.realTimer.ticksThisFrame; i++) mm.timeManipulation.updateOtherEntities();
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Boucle de jeu (timers)", t);
		}
	}

	// ---- tâches planifiées (runGameLoop patché) ----
	@org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final private java.util.Queue<java.util.concurrent.FutureTask<?>> tasks;
	@org.spongepowered.asm.mixin.Unique private static net.augustus.events.EventGameLoop augustus$lastGameLoop;

	@org.spongepowered.asm.mixin.Unique
	private void augustus$runTasks() {
		synchronized (this.tasks) {
			while (!this.tasks.isEmpty()) net.minecraft.util.Utils.run(this.tasks.poll(), org.apache.logging.log4j.LogManager.getLogger());
		}
	}

	/** Boucle de jeu : le traitement des paquets par image est sauté en mode « Tick », pendant un flush expérimental,
	 *  un tick retenu par TimeManipulation, ou quand TimerRange/BackTrack demandent de sauter le rendu. */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "runGame", at = @At(value = "INVOKE", target = "Ljava/util/Queue;isEmpty()Z", ordinal = 0), require = 0)
	private boolean augustus$frameTasksGate(java.util.Queue<?> queue, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		try {
			Minecraft mc = (Minecraft) (Object) this;
			net.augustus.modules.ModuleManager mm = net.augustus.ClientManagers.moduleManager;
			if (mm != null) {
				if (mm.packetHandler.macroDelayModes.getSelectedValue().equals("ExperimentalMacroDelay") && mm.packetHandler.isFlushingPackets()) return true;
				if (!mm.packetHandler.eventToHandlePacket.getSelectedValue().equals("Vanilla")) return true;
				if (mm.timeManipulation.isToggled() && mc.skipGameTick && !mm.timeManipulation.updateEntityPositions.getValue() && mm.timeManipulation.correct.getValue()) return true;
				net.augustus.events.EventGameLoop ev = augustus$lastGameLoop;
				if (ev != null && ev.isSkipRender() && ev.isAllowSkipRender()) return true;
			}
		} catch (Throwable ignored) {
		}
		return original.call(queue);
	}

	/** AntiAchievement : pas de fenêtre de succès. */
	@WrapWithCondition(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/ToastGui;render()V"), require = 0)
	private boolean augustus$toast(net.minecraft.client.gui.ToastGui toast) {
		try { return !net.augustus.ClientManagers.moduleManager.antiAchievement.isToggled(); } catch (Throwable t) { return true; }
	}

	/** MotionBlur (cartes NVIDIA seulement, comme l'original), juste avant l'affichage de l'image. */
	@Inject(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"), require = 0)
	private void augustus$motionBlur(CallbackInfo ci) {
		try {
			net.augustus.modules.render.MotionBlur mb = net.augustus.ClientManagers.moduleManager.motionBlur;
			if (mb.isToggled() && net.augustus.render.GpuVendorDetector.isNvidia()) mb.applyMotionBlur();
		} catch (Throwable ignored) {
		}
	}

	// ---- bloc d'entrées en jeu : version d'Augustus (augustus$tickInput, extraite de runTick patché) ----
	@org.spongepowered.asm.mixin.Unique private static boolean augustus$inputDone;
	@org.spongepowered.asm.mixin.Unique private static java.lang.invoke.MethodHandle augustus$tickInputHandle;

	@Inject(method = "tick", at = @At("HEAD"))
	private void augustus$resetInput(CallbackInfo ci) {
		augustus$inputDone = false;
	}

	private boolean augustus$isInputKey(KeyBinding k) {
		net.minecraft.client.options.GameOptions o = ((Minecraft) (Object) this).options;
		if (k == o.inventoryKey || k == o.dropKey || k == o.chatKey || k == o.commandKey || k == o.attackKey || k == o.useKey || k == o.pickItemKey) return true;
		for (KeyBinding h : o.hotbarKeyBindings) if (k == h) return true;
		return false;
	}

	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/options/KeyBinding;consumeClick()Z"))
	private boolean augustus$consumeClick(KeyBinding key, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		Minecraft mc = (Minecraft) (Object) this;
		if (!augustus$inputDone && key == mc.options.hotbarKeyBindings[0] && Augustus.getInstance().getModuleManager() != null) {
			augustus$inputDone = true;
			try {
				if (augustus$tickInputHandle == null)
					augustus$tickInputHandle = java.lang.invoke.MethodHandles.lookup().findVirtual(Minecraft.class, "augustus$tickInput", java.lang.invoke.MethodType.methodType(void.class));
				augustus$tickInputHandle.invoke(mc);
			} catch (Throwable t) {
				AugustusMod.LOGGER.error("Entrées en jeu (Augustus)", t);
			}
		}
		if (augustus$inputDone && this.augustus$isInputKey(key)) return false;
		return original.call(key);
	}

	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/options/KeyBinding;isPressed()Z"))
	private boolean augustus$isPressed(KeyBinding key, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		Minecraft mc = (Minecraft) (Object) this;
		if (augustus$inputDone) {
			if (key == mc.options.useKey) return mc.player != null && mc.player.hasItemInUse();
			if (key == mc.options.attackKey) return false;
		}
		return original.call(key);
	}

	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;handleMouseDown(Z)V"))
	private boolean augustus$vanillaMouseDown(Minecraft mc, boolean down) {
		return !augustus$inputDone;
	}

	// ---- init : éléments ajoutés par Augustus dans startGame ----
	@Inject(method = "init", at = @At("HEAD"))
	private void augustus$initHead(CallbackInfo ci) {
		try { net.augustus.utils.input.RawMouseInputThread.INSTANCE.start(); } catch (Throwable t) { AugustusMod.LOGGER.warn("Souris brute indisponible : " + t); }
	}

	@Inject(method = "init", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;options:Lnet/minecraft/client/options/GameOptions;", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$afterOptions(CallbackInfo ci) {
		try { KeyBinding.rebuildMovementKeyMap(); } catch (Throwable t) { AugustusMod.LOGGER.error("Touches de mouvement", t); }
	}

	@Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;initDisplay()V", shift = At.Shift.AFTER))
	private void augustus$afterDisplay(CallbackInfo ci) {
		try { net.augustus.render.AbstractSkeletonRenderer.captureModelViewMatrix(); } catch (Throwable t) { AugustusMod.LOGGER.error("Matrice SkeletonESP", t); }
	}

	/** Souris : RawMouseHelper (entrée brute d'Augustus) à la place du Mouse vanilla, dont il hérite. */
	@Inject(method = "init", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;mouse:Lnet/minecraft/client/Mouse;", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$rawMouse(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		try {
			net.augustus.utils.RawMouseHelper raw = new net.augustus.utils.RawMouseHelper();
			mc.mouse = raw;
			mc.mouseHelper = raw;
		} catch (Throwable t) { AugustusMod.LOGGER.error("Souris brute", t); }
	}

	// ---- divers (lockMouse, getMaxFramerate, toggleFullscreen, startGame, shutdown patchés) ----
	@Inject(method = "lockMouse", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;attackCooldown:I", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void augustus$lockMouse(CallbackInfo ci) {
		try { Augustus.getInstance().getModuleManager().saveMoveKeys.resetInGameTicks(); } catch (Throwable ignored) { }
	}

	@Inject(method = "getMaxFramerate", at = @At("HEAD"), cancellable = true)
	private void augustus$maxFramerate(CallbackInfoReturnable<Integer> cir) {
		try {
			Minecraft mc = (Minecraft) (Object) this;
			net.augustus.modules.ModuleManager mm = Augustus.getInstance().getModuleManager();
			if (mm == null) return;
			boolean active = org.lwjgl.opengl.Display.isActive();
			if (mm.clientSettings.removeFramerateLimitInScreens.getValue() && active) cir.setReturnValue(mc.options.fpsLimit);
			else if (!active && mm.clientSettings.limitFrameRateIfScreenNotFocused.getValue()) cir.setReturnValue(30);
		} catch (Throwable ignored) { }
	}

	@Inject(method = "toggleFullscreen", at = @At("TAIL"))
	private void augustus$fullscreen(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		WindowResizeListener.postWindowResize(mc.width, mc.height);
	}

	@Inject(method = "startGame", at = @At("TAIL"))
	private void augustus$singleplayerPresence(CallbackInfo ci) {
		try { Augustus.getInstance().getDiscordRpcManager().updatePresence("Playing lonely in singleplayer", "Ingame"); } catch (Throwable ignored) { }
	}

	@Inject(method = "shutdown", at = @At("HEAD"))
	private void augustus$shutdown(CallbackInfo ci) {
		try { Augustus.getInstance().stop(); } catch (Throwable t) { AugustusMod.LOGGER.error("Arrêt d'Augustus", t); }
		try { Augustus.getInstance().getDiscordRpcManager().shutdown(); } catch (Throwable ignored) { }
	}

	/** Avant la boucle souris du tick : SaveMoveKeys restaure l'état des touches de déplacement. */
	@Inject(method = "tick", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=mouse"))
	private void augustus$restoreKeys(CallbackInfo ci) {
		try { Augustus.getInstance().getModuleManager().saveMoveKeys.restoreKeyStates(); } catch (Throwable ignored) { }
	}

	/** Ajouts d'Augustus à openScreen (sans remplacer la méthode : OneClient garde son menu principal). */
	@Inject(method = "openScreen", at = @At("TAIL"))
	private void augustus$openScreen(net.minecraft.client.gui.screen.Screen ignored, CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		try {
			mc.lastDisplayedScreen = mc.screen;
			if (mc.player != null) mc.player.setSpoofedScreen(mc.screen);
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("openScreen", t);
		}
	}
}
