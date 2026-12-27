package net.augustus.modules.player;

import java.awt.Color;
import java.util.LinkedList;
import java.util.stream.Stream;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventKey;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.KeybindSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_75579916;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoEnderPearl extends Module implements ClickListener, TickListener, PacketListener, SilentSlotListener, KeyListener, LoadWorldListener {
   private final BooleanValue pearlOnKeyPressed = new BooleanValue(this, "Pearl on key pressed", true);
   private final KeybindSetting keyToThrowPearl;
   private final BooleanValue autoDisable;
   private final BooleanValue autoAirstuck;
   private final BooleanValue unstuckIfCombatPearlDidnTLand;
   private final BooleanValue onlyIfPlayerIsFallingIntoTheVoid;
   private final BooleanValue avoidLandingNearOtherPlayers;
   private final DoubleValue minFallDistanceIntoVoid;
   private final BooleanValue silentSlotSwitching;
   private int pearlHotbarSlot;
   private boolean readyToThrow;
   private boolean airStuckEnabled;
   private boolean pearlThrown;
   private boolean receivedTeleportPacket;
   private long lastSearchTimeMs;
   private boolean pendingAirStuck;
   private final TimeHelper keyPressTimer;
   private final TimeHelper throwTimer;
   private final LinkedList recentSafePositions;

   public AutoEnderPearl() {
      super("AutoEnderPearl", "AutomatischeEnderperle", new Color(155, 66, 245), Categorys.PLAYER);
      KeybindSetting keybindSetting = new KeybindSetting(this, "Key to throw pearl");
      BooleanValue pearlOnKeyPressed2 = this.pearlOnKeyPressed;
      BooleanValue booleanValue = pearlOnKeyPressed2;
      this.keyToThrowPearl = keybindSetting.visibleWhen(() -> booleanValue.getValue());
      BooleanValue booleanValue2 = new BooleanValue(this, "Auto disable", true);
      SettingVisibilityCondition condition2 = () -> !this.pearlOnKeyPressed.getValue();
      this.autoDisable = (BooleanValue)booleanValue2.withVisibility(condition2);
      this.autoAirstuck = new BooleanValue(this, "Auto airstuck", true);
      BooleanValue booleanValue3 = new BooleanValue(this, "Unstuck if combatPearl didn't land", true);
      final BooleanValue autoAirstuck2 = this.autoAirstuck;
      this.unstuckIfCombatPearlDidnTLand = (BooleanValue)booleanValue3.withVisibility(() -> autoAirstuck2.getValue());
      this.onlyIfPlayerIsFallingIntoTheVoid = new BooleanValue(this, "Only if player is falling into the void", true);
      this.avoidLandingNearOtherPlayers = new BooleanValue(this, "Avoid landing near other players", true);
      DoubleValue minFallDistanceIntoVoid2 = new DoubleValue(this, "Min fall distance into void", 3.0, 0.0, 10.0, 1);
      final BooleanValue onlyIfPlayerIsFallingIntoTheVoid2 = this.onlyIfPlayerIsFallingIntoTheVoid;
      this.minFallDistanceIntoVoid = minFallDistanceIntoVoid2.visibleWhen(() -> onlyIfPlayerIsFallingIntoTheVoid2.getValue());
      this.silentSlotSwitching = new BooleanValue(this, "Silent slot switching", true);
      this.pearlHotbarSlot = -1;
      this.readyToThrow = false;
      this.airStuckEnabled = false;
      this.pearlThrown = false;
      this.receivedTeleportPacket = false;
      this.lastSearchTimeMs = 0L;
      this.pendingAirStuck = false;
      this.keyPressTimer = new TimeHelper();
      this.throwTimer = new TimeHelper();
      this.recentSafePositions = new LinkedList();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (this.autoAirstuck.getValue() && ClientManagers.moduleManager != null) {
         ClientManagers.moduleManager.airStuck.setToggled(false);
      }

      this.recentSafePositions.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(14);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEarlyTick() {
      this.recordSafeGroundPosition();
      this.activatePendingAirStuck();
      if (this.autoAirstuck.getValue() && this.unstuckIfCombatPearlDidnTLand.getValue() && this.throwTimer.reached(12000L) && !this.hasPearlInInventory()) {
         ClientManagers.moduleManager.airStuck.setToggled(false);
      }

      if (this.autoAirstuck.getValue()
         && ClientManagers.moduleManager != null
         && ClientManagers.moduleManager.airStuck.mode.getSelectedValue().equals("Intave")) {
         this.sendChatMessage("AutoAirstuck doesn't work with Airstuck Mode Intave!");
         this.setToggled(false);
      }

      if (this.pearlThrown) {
         if (!mc.f_28396371.f_47825615 || !this.receivedTeleportPacket) {
            return;
         }

         this.resetThrowState();
      }

      if (!this.shouldThrowPearl()) {
         if (this.shouldAutoDisable()) {
            this.setToggled(false);
         }
      } else {
         if (this.pearlOnKeyPressed.getValue() && this.keyPressTimer.reached(2000L)) {
            this.pearlHotbarSlot = -1;
            return;
         }

         this.pearlHotbarSlot = this.findPearlHotbarSlot();
         if (this.pearlHotbarSlot != -1 && !this.readyToThrow) {
            if (System.currentTimeMillis() - this.lastSearchTimeMs < 1000L) {
               return;
            }

            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(this.pearlHotbarSlot + 36).m_96527510();
            double d = mc.f_28396371.f_78826675 + (mc.f_28396371.f_59999765 - mc.f_28396371.f_78826675);
            double d2 = mc.f_28396371.f_31030949 + (mc.f_28396371.f_90348373 - mc.f_28396371.f_31030949);
            double d3 = mc.f_28396371.f_97691941 + (mc.f_28396371.f_88346412 - mc.f_28396371.f_97691941);

            for (int i = this.recentSafePositions.size() - 1; i >= 0; i--) {
               C_32594356 pos = (C_32594356)this.recentSafePositions.get(i);
               if (this.isSafeLandingPlatform(pos.m_32364273(), pos.m_62825721(), pos.m_23514936())) {
                  if (this.avoidLandingNearOtherPlayers.getValue()) {
                     Stream stream = mc.f_26407825.f_51003174.stream();
                     C_32594356 pos2 = pos;
                     if (stream.anyMatch(obj -> ((C_42232651)obj).m_65039111(pos2.m_32364273() + 0.5, pos2.m_62825721() + 0.5, pos2.m_23514936() + 0.5) < 10.0)
                        )
                      {
                        continue;
                     }
                  }

                  double d4 = pos.m_32364273() + 0.5 - d;
                  float f = (float)(C_45510667.m_25598974(pos.m_23514936() + 0.5 - d3, d4) * 180.0 / Math.PI - 90.0);

                  for (int j = -90; j < 90; j++) {
                     ProjectileSimulator projectileSimulator = new ProjectileSimulator();
                     float f2 = j;
                     projectileSimulator.initFromPosAndAngles(mc.f_28396371, stack, f, f2, d, d2, d3);
                     projectileSimulator.stepThrowableTicks(200);
                     C_24654288 hitResult = projectileSimulator.getHitResult();
                     if (hitResult != null
                        && hitResult.f_92820457 == C_25850426.f_13890456
                        && hitResult.f_72698539 == C_28786548.f_59813843
                        && this.isSafeLandingPlatform(
                           hitResult.m_76126067().m_32364273(), hitResult.m_76126067().m_62825721(), hitResult.m_76126067().m_23514936()
                        )) {
                        Rotation rotation = RotationUtil.applyGcdFix(
                           RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f, 180.0F),
                           j,
                           ClientManagers.rotationController.getPreviousRotation()
                        );
                        ClientManagers.rotationController.requestRotation(rotation, 11, this);
                        this.readyToThrow = false;
                        this.lastSearchTimeMs = System.currentTimeMillis();
                        return;
                     }
                  }
               }
            }

            for (int k = -180; k < 180; k++) {
               for (int m = -90; m < 90; m++) {
                  ProjectileSimulator projectileSimulator2 = new ProjectileSimulator();
                  float f3 = k;
                  float f4 = m;
                  projectileSimulator2.initFromPosAndAngles(mc.f_28396371, stack, f3, f4, d, d2, d3);
                  projectileSimulator2.stepThrowableTicks(200);
                  C_24654288 hitResult2 = projectileSimulator2.getHitResult();
                  if (hitResult2 != null
                     && hitResult2.f_92820457 == C_25850426.f_13890456
                     && hitResult2.f_72698539 == C_28786548.f_59813843
                     && this.isSafeLandingPlatform(
                        hitResult2.m_76126067().m_32364273(), hitResult2.m_76126067().m_62825721(), hitResult2.m_76126067().m_23514936()
                     )) {
                     Rotation rotation2 = RotationUtil.applyGcdFix(
                        RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, k, 180.0F),
                        m,
                        ClientManagers.rotationController.getPreviousRotation()
                     );
                     ClientManagers.rotationController.requestRotation(rotation2, 11, this);
                     this.readyToThrow = false;
                     this.lastSearchTimeMs = System.currentTimeMillis();
                     return;
                  }
               }
            }

            this.lastSearchTimeMs = System.currentTimeMillis();
            this.readyToThrow = false;
         } else if (this.readyToThrow) {
            ClientManagers.rotationController.requestRotation(ClientManagers.rotationController.getPreviousRotation(), 11, this);
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof C_24866764 && this.autoAirstuck.getValue()) {
         if (this.shouldAutoDisable()) {
            this.setToggled(false);
         }

         ClientManagers.moduleManager.airStuck.setToggled(false);
         this.receivedTeleportPacket = true;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (ClientManagers.rotationController.isOwnedBy(this)) {
         if (this.readyToThrow && mc.f_28396371.m_01577449() != null && mc.f_28396371.m_01577449().m_23235460() instanceof C_75579916 && !this.airStuckEnabled) {
            event.addRightClicks(1);
            this.throwTimer.reset();
            if (this.autoAirstuck.getValue()) {
               this.pendingAirStuck = true;
            } else if (this.shouldAutoDisable()) {
               this.setToggled(false);
            }

            this.pearlHotbarSlot = -1;
            this.pearlThrown = true;
         }

         this.readyToThrow = true;
      }
   }

   @Override
   public void onToggleKey(EventKey event) {
      if (this.pearlOnKeyPressed.getValue()
         && event.getKeyCode() == this.keyToThrowPearl.getKeyCode()
         && mc.f_28396371 != null
         && (!mc.f_28396371.f_47825615 || !this.onlyIfPlayerIsFallingIntoTheVoid.getValue())) {
         this.keyPressTimer.reset();
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.pearlHotbarSlot != -1) {
         SilentSlotManager.requestSlot(this, -2, this.pearlHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   public int findPearlHotbarSlot() {
      for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_75579916) {
            return i - 36;
         }
      }

      return -1;
   }

   public boolean hasPearlInInventory() {
      for (int i = 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_75579916) {
            return true;
         }
      }

      return false;
   }

   private boolean isSafeLandingPlatform(int n, int n2, int n3) {
      boolean flag = true;

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            if (!mc.f_26407825.getBlockState2(n + i, n2, n3 + j).m_41958956().m_80741346() && !BlockUtil.hasCollisionBox(n + i, n2 + 1, n3 + j)) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   private boolean shouldThrowPearl() {
      if (!this.onlyIfPlayerIsFallingIntoTheVoid.getValue()) {
         return true;
      } else if (mc.f_28396371.f_47825615) {
         return false;
      } else if (mc.f_28396371.f_80036488 < this.minFallDistanceIntoVoid.getValue()) {
         return false;
      } else {
         C_24654288 hit = mc.f_26407825
            .rayTraceBlocks(
               mc.f_28396371.f_78826675,
               mc.f_28396371.f_31030949,
               mc.f_28396371.f_97691941,
               mc.f_28396371.f_78826675,
               Math.min(0.0, mc.f_28396371.f_31030949 - 50.0),
               mc.f_28396371.f_97691941,
               true
            );
         if ((hit == null || hit.f_92820457 != C_25850426.f_13890456) && !PlayerUtil.willEntityLandOnGround(mc.f_28396371, 50)) {
            return true;
         } else {
            this.pearlHotbarSlot = -1;
            return false;
         }
      }
   }

   private void recordSafeGroundPosition() {
      if (mc.f_28396371.f_47825615) {
         while (this.recentSafePositions.size() > 100) {
            this.recentSafePositions.removeFirst();
         }

         C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941);
         if (!this.recentSafePositions.contains(pos) && this.isSafeLandingPlatform(pos.m_32364273(), pos.m_62825721(), pos.m_23514936())) {
            this.recentSafePositions.add(pos);
         }
      }
   }

   private void activatePendingAirStuck() {
      if (this.pendingAirStuck) {
         this.airStuckEnabled = true;
         this.pendingAirStuck = false;
         ClientManagers.moduleManager.airStuck.setToggled(true);
      }
   }

   private void resetThrowState() {
      this.readyToThrow = false;
      this.airStuckEnabled = false;
      this.pearlThrown = false;
      this.pendingAirStuck = false;
      this.receivedTeleportPacket = false;
   }

   public boolean shouldAutoDisable() {
      return this.autoDisable.getValue() && !this.pearlOnKeyPressed.getValue();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.recentSafePositions.clear();
   }
}
