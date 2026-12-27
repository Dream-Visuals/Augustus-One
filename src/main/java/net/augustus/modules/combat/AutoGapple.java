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
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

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
      if ((mc.player.inventory.selectedSlot == this.gappleSlot || this.gappleSlot <= -1)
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
      if ((mc.player.inventory.selectedSlot == this.gappleSlot || this.gappleSlot <= -1)
         && this.gappleSlot >= 0
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() > 3) {
         event.setRightMouseDown(true);
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerRespawnS2CPacket || packet instanceof PlayerMoveS2CPacket) {
         this.timeHelper.reset();
      }
   }

   private boolean shouldEatGapple() {
      boolean flag = false;
      boolean flag2 = false;

      for (StatusEffectInstance potionEffect : (Iterable<StatusEffectInstance>)(Iterable)mc.player.getStatusEffects()) {
         if (potionEffect.getId() == StatusEffect.REGENERATION.id) {
            flag = true;
         } else if (potionEffect.getId() == StatusEffect.ABSORPTION.id) {
            flag2 = true;
         }
      }

      boolean flag3 = true;
      if (this.considerTargetHealth.getValue()) {
         LivingEntity activeTarget = CombatTargetUtil.getActiveTarget();
         if (activeTarget != null && activeTarget.getCurrentHealth() < mc.player.getCurrentHealth()) {
            flag3 = false;
         }
      }

      return flag3
         && mc.player.getCurrentHealth() < this.health.getLastIntValue()
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && (!flag && !flag2 || flag2 && !flag || mc.player.getAbsorption() == 0.0F && this.whileRegeneration.getValue());
   }

   public int getGappleSlot() {
      return this.gappleSlot;
   }

   @Override
   public void onPostSilentSlot() {
      this.gappleSlot = -1;
      if (this.shouldEatGapple() && mc.player.ticks > 10 && mc.isNotInGui() && mc.getTicksWithoutScreen() > 3) {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(Item.byKey("golden_apple")).findFirstSlotIndex();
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
