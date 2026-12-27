package net.augustus.modules.combat;

import java.awt.Color;
import java.util.OptionalInt;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_98888256;

public class AutoGapple extends Module implements ClickListener, PacketListener, SilentSlotListener, MoveInputListener {
   private final RandomizedRangeSettings health = new RandomizedRangeSettings(this, "Health", 13.0, 15.0, 0.0, 20.0, 0).withoutNotInARow();
   private final BooleanValue considerTargetHealth = new BooleanValue(this, "ConsiderTargetHealth", false);
   private final BooleanValue notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
   private final BooleanValue whileRegeneration = new BooleanValue(this, "WhileRegeneration", false);
   private final BooleanValue jumpAndPressS = new BooleanValue(this, "JumpAndPressS", false);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final TimeHelper timeHelper = new TimeHelper();
   private int gappleSlot = -1;

   public AutoGapple() {
      super("AutoGapple", "AutoApfel", new Color(100, 217, 203), Categorys.COMBAT);
      this.health.nextValue();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(21, 100);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if ((mc.f_28396371.f_29439708.f_13682807 == this.gappleSlot || this.gappleSlot <= -1)
         && this.gappleSlot >= 0
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() > 3
         && this.jumpAndPressS.getValue()) {
         event.setMoveForward(-1.0F);
         event.setJump(true);
      }
   }

   @Override
   public void onClick(EventClick event) {
      if ((mc.f_28396371.f_29439708.f_13682807 == this.gappleSlot || this.gappleSlot <= -1)
         && this.gappleSlot >= 0
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() > 3) {
         event.setRightMouseDown(true);
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721 || packet instanceof C_24866764) {
         this.timeHelper.reset();
      }
   }

   private boolean shouldEatGapple() {
      boolean flag = false;
      boolean flag2 = false;

      for (C_30281404 potionEffect : mc.f_28396371.m_90679760()) {
         if (potionEffect.m_18765928() == C_26934808.f_20427533.f_00979005) {
            flag = true;
         } else if (potionEffect.m_18765928() == C_26934808.f_81493979.f_00979005) {
            flag2 = true;
         }
      }

      boolean flag3 = true;
      if (this.considerTargetHealth.getValue()) {
         C_74425583 activeTarget = CombatTargetUtil.getActiveTarget();
         if (activeTarget != null && activeTarget.getCurrentHealth() < mc.f_28396371.getCurrentHealth()) {
            flag3 = false;
         }
      }

      return flag3
         && mc.f_28396371.getCurrentHealth() < this.health.getLastIntValue()
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && (!flag && !flag2 || flag2 && !flag || mc.f_28396371.m_25185826() == 0.0F && this.whileRegeneration.getValue());
   }

   public int getGappleSlot() {
      return this.gappleSlot;
   }

   @Override
   public void onPostSilentSlot() {
      this.gappleSlot = -1;
      if (this.shouldEatGapple() && mc.f_28396371.f_41909716 > 10 && mc.isNotInGui() && mc.getTicksWithoutScreen() > 3) {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_98888256.m_57542431("golden_apple")).findFirstSlotIndex();
         if (optionalInt.isPresent()) {
            this.gappleSlot = optionalInt.getAsInt() - 36;
         }
      } else {
         this.health.nextValue();
      }

      if (!this.timeHelper.reached(250L)) {
         this.gappleSlot = -1;
      }

      if (this.gappleSlot >= 0) {
         SilentSlotManager.requestSlot(this, 3, this.gappleSlot, this.silentSlotSwitching.getValue());
      }
   }
}
