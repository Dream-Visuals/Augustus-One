package net.augustus.modules.combat;

import java.awt.Color;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.options.AutoPotPotionOption;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TuplePair;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;

public class AutoPot extends Module implements TickListener, MotionListener, SilentSlotListener, ClickListener, PacketListener {
   public final RangeSetting pitchSpeed = new RangeSetting(this, "PitchSpeed", 30.0, 50.0, 0.0, 180.0, 0);
   public final DoubleValue healHearts = new DoubleValue(this, "HealHearts", 14.0, 2.0, 20.0, 0);
   public final BooleanValue instant = new BooleanValue(this, "Instant", true);
   public final RangeSetting tickDelayBeforeClick = new RangeSetting(this, "TickDelayBeforeClick", 0.0, 0.0, 0.0, 7.0, 0)
      .visibleWhen(() -> this.isDelayBeforeClickVisible());
   public final RandomizedRangeSettings tickDelayBetweenClick = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this, "TickDelayBetweenClick", 0.0, 0.0, 0.0, 7.0, 0
      )
      .withoutNotInARow()
      .withVisibility(() -> this.isDelayBetweenClickVisible());
   public final RangeSetting tickDelayAfterClick;
   private final BooleanValue silentSlotSwitching;
   public final BooleanValue hotbarOnly;
   public final BooleanValue inInv;
   public final BooleanValue notWhileKillAura;
   private final MultiOptionSetting potions;
   public final TimeHelper timeHelper;
   private int potionSlot;
   private PotionItem selectedPotion;
   private ItemStack selectedPotionStack;
   private int delayBeforeClick;
   private int delayAfterClick;
   private int ticksSinceSlotSwitch;
   private int ticksSinceThrow;
   private int ticksSinceLastClick;
   private boolean needsAdditionalHeal;
   private float predictedHealth;
   private boolean wasSwitchingSlot;
   private float lastServerHealth;
   private boolean hasThrownInSequence;

   public AutoPot() {
      super("AutoPot", "AutoTrank", new Color(227, 66, 101), Categorys.COMBAT);
      RangeSetting rangeSetting2 = new RangeSetting(this, "TickDelayAfterClick", 1.0, 1.0, 0.0, 7.0, 0);
      SettingVisibilityCondition condition3 = () -> !this.instant.getValue();
      this.tickDelayAfterClick = rangeSetting2.visibleWhen(condition3);
      this.silentSlotSwitching = (BooleanValue)new BooleanValue(this, "SilentSlotSwitching", true).withVisibility(() -> this.isSilentSlotSettingVisible());
      this.hotbarOnly = new BooleanValue(this, "HotbarOnly", true);
      this.inInv = new BooleanValue(this, "InInv", false);
      this.notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", true);
      this.potions = new MultiOptionSetting(this, "Potions", AutoPotPotionOption.values());
      this.timeHelper = new TimeHelper();
      this.potionSlot = -1;
      this.selectedPotion = null;
      this.selectedPotionStack = null;
      this.delayBeforeClick = 1;
      this.delayAfterClick = 1;
      this.ticksSinceSlotSwitch = 0;
      this.ticksSinceThrow = 0;
      this.ticksSinceLastClick = 0;
      this.needsAdditionalHeal = false;
      this.predictedHealth = 0.0F;
      this.wasSwitchingSlot = false;
      this.hasThrownInSequence = false;
   }

   @Override
   public void onEnable() {
      this.potionSlot = -1;
      this.selectedPotion = null;
      this.wasSwitchingSlot = false;
      this.randomizeClickDelays();
   }

   @Override
   public void onDisable() {
      this.potionSlot = -1;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(7, 20);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerHealthS2CPacket) {
         PlayerHealthS2CPacket packet2 = (PlayerHealthS2CPacket)packet;
         if (packet2.getHealth() < this.lastServerHealth) {
            this.predictedHealth = packet2.getHealth();
         }

         this.lastServerHealth = packet2.getHealth();
      }
   }

   @Override
   public void onEarlyTick() {
      if ((this.timeHelper.reached(1000L) || this.needsAdditionalHeal) && this.canThrowPotion()) {
         TuplePair tuplePair = this.findBestPotionSlot(this.hotbarOnly.getValue());
         this.potionSlot = (Integer)tuplePair.getFirst();
         this.selectedPotionStack = (ItemStack)tuplePair.getSecond();
         this.selectedPotion = this.selectedPotionStack != null ? (PotionItem)this.selectedPotionStack.getItem() : null;
         this.ticksSinceThrow = 1000;
      }

      if (!this.instant.getValue() && this.canThrowPotion() && this.hasValidPotionTarget()) {
         RotationController rotationController = ClientManagers.rotationController;
         float pitch = ClientManagers.rotationController.getPreviousRotation().pitch;
         RandomNumberGenerator instance = DefaultRandomGenerator.instance;
         double minValue = this.pitchSpeed.getMinValue();
         double maxValue = this.pitchSpeed.getMaxValue();
         rotationController.requestPitch(RotationUtil.updatePitchWithGcd(pitch, 90.0F, instance.nextSecureFloat(minValue, maxValue)), 1, this);
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.ticksSinceLastClick++;
      if (!this.instant.getValue() && this.canThrowPotion() && this.hasValidPotionTarget()) {
         int n = this.resolveHotbarSlot(this.potionSlot);
         if (n != this.potionSlot - 36) {
            this.swapToHotbar(this.potionSlot, n);
            this.potionSlot = n;
         }

         ItemStack currentEquippedItem = mc.player.getItemInHand();
         if (currentEquippedItem != null
            && currentEquippedItem.getItem() instanceof PotionItem
            && n == mc.player.inventory.selectedSlot
            && ((PotionItem)currentEquippedItem.getItem()).equals(this.selectedPotion)
            && ClientManagers.rotationController.getPreviousRotation().pitch > 85.0F
            && this.ticksSinceSlotSwitch > this.delayBeforeClick
            && (this.ticksSinceLastClick > this.tickDelayBetweenClick.getLastIntValue() || !this.hasThrownInSequence)) {
            this.tickDelayBetweenClick.nextValue();
            event.addRightClicks(1);
            event.setRightMouseDown(true);
            this.updateChainHealState();
            this.ticksSinceThrow = 0;
            this.hasThrownInSequence = true;
            this.ticksSinceLastClick = 0;
            this.timeHelper.reset();
            this.selectedPotion = null;
         }
      } else {
         this.ticksSinceLastClick = 0;
         this.hasThrownInSequence = false;
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.ticksSinceSlotSwitch++;
      boolean flag = false;
      if (this.getTargetHotbarSlot() >= 0
            && Augustus.getInstance().getRotationController().isOwnedBy(this)
            && ClientManagers.rotationController.getPreviousRotation().pitch > 85.0F
         || this.ticksSinceThrow
            < (this.needsAdditionalHeal ? Math.max(this.delayAfterClick, this.tickDelayBetweenClick.getLastIntValue()) : this.delayAfterClick)) {
         SilentSlotManager.requestSlot(this, 4, this.getTargetHotbarSlot(), this.silentSlotSwitching.getValue());
         flag = true;
      }

      if (flag != this.wasSwitchingSlot) {
         this.randomizeClickDelays();
      }

      this.wasSwitchingSlot = flag;
      this.ticksSinceThrow++;
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.instant.getValue() && this.canThrowPotion() && this.hasValidPotionTarget()) {
         int currentItem = mc.player.inventory.selectedSlot;
         if (currentItem != this.potionSlot - 36) {
            int n = this.resolveHotbarSlot(this.potionSlot);
            if (n != this.potionSlot - 36) {
               this.swapToHotbar(this.potionSlot, n);
            }

            mc.player.networkHandler.sendPacket(new SelectSlotC2SPacket(n));
            mc.player.networkHandler.sendPacket(new Angles(mc.player.yaw, 90.0F, mc.player.onGround));
            mc.player.networkHandler.sendPacket(new PlayerUseC2SPacket(mc.player.inventory.getItem(n)));
            this.updateChainHealState();
            mc.player.networkHandler.sendPacket(new SelectSlotC2SPacket(currentItem));
         } else {
            mc.player.networkHandler.sendPacket(new Angles(mc.player.yaw, 90.0F, mc.player.onGround));
            mc.player.networkHandler.sendPacket(new PlayerUseC2SPacket(mc.player.inventory.getItem(this.potionSlot - 36)));
         }

         this.timeHelper.reset();
         this.potionSlot = -1;
      }
   }

   private void updateChainHealState() {
      if (this.selectedPotion != null && this.selectedPotionStack != null && this.selectedPotion.hasEnchantmentGlint(this.selectedPotionStack)) {
         StatusEffectInstance potionEffect = (StatusEffectInstance)this.selectedPotion.getPotionEffects(this.selectedPotionStack).get(0);
         if (potionEffect.getId() != 6) {
            this.needsAdditionalHeal = false;
         } else {
            int n = (int)(1.0 * (4 << potionEffect.getAmplifier()) + 0.5);
            this.needsAdditionalHeal = (int)((mc.player.getMaxHealth() - this.predictedHealth) / n) > 0.85;
            this.predictedHealth += n;
            System.out.println(this.needsAdditionalHeal);
         }
      }
   }

   private void randomizeClickDelays() {
      RandomNumberGenerator instance = DefaultRandomGenerator.instance;
      double minValue = this.tickDelayBeforeClick.getMinValue();
      double maxValue = this.tickDelayBeforeClick.getMaxValue();
      this.delayBeforeClick = instance.nextInt(minValue, maxValue);
      RandomNumberGenerator instance2 = DefaultRandomGenerator.instance;
      minValue = this.tickDelayAfterClick.getMinValue();
      maxValue = this.tickDelayAfterClick.getMaxValue();
      this.delayAfterClick = instance2.nextInt(minValue, maxValue);
      this.ticksSinceSlotSwitch = 0;
   }

   private int resolveHotbarSlot(int n) {
      if (n < 0 || n > mc.player.playerMenu.slots.size()) {
         return n;
      }

      if (n >= 36) {
         return n - 36;
      }

      for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack == null || stack.getItem() instanceof PotionItem) {
            return i - 36;
         }
      }

      return 6;
   }

   private TuplePair findBestPotionSlot(boolean flag) {
      for (int i = flag ? 36 : 9; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof PotionItem) {
            PotionItem item = (PotionItem)stack.getItem();
            List effects = item.getPotionEffects(stack);
            if (effects != null && !effects.isEmpty() && PotionItem.isSplashPotion(stack.getMetadata())) {
               StatusEffectInstance potionEffect = (StatusEffectInstance)item.getPotionEffects(stack).get(0);
               switch (potionEffect.getId()) {
                  case 6:
                     if (mc.player.getCurrentHealth() < this.healHearts.getValue()
                        && AutoPotPotionOption.HEALTH.isSelected()
                        && this.isBestPotionOfType(item, potionEffect, flag)) {
                        return new TuplePair(i, stack);
                     }
                     break;
                  case 10:
                     if (!AutoPotPotionOption.REGENERATION.isSelected()) {
                        break;
                     }
                  case 1:
                     if ((!(mc.player.getCurrentHealth() >= this.healHearts.getValue()) || potionEffect.getId() != 10)
                        && (AutoPotPotionOption.SPEED.isSelected() || potionEffect.getId() != 1)
                        && this.lacksPotionEffect(potionEffect.getId())
                        && this.isBestPotionOfType(item, potionEffect, flag)) {
                        this.needsAdditionalHeal = false;
                        return new TuplePair(i, stack);
                     }
                     break;
                  default:
                     if (!StatusEffect.BY_ID[potionEffect.getId()].isHarmful()
                        && AutoPotPotionOption.ALL_POSITIVE.isSelected()
                        && this.lacksPotionEffect(potionEffect.getId())
                        && this.isBestPotionOfType(item, potionEffect, flag)) {
                        this.needsAdditionalHeal = false;
                        return new TuplePair(i, stack);
                     }
               }
            }
         }
      }

      this.needsAdditionalHeal = false;
      return new TuplePair(-1, null);
   }

   private boolean lacksPotionEffect(int n) {
      for (StatusEffectInstance potionEffect : (Iterable<StatusEffectInstance>)(Iterable)mc.player.getStatusEffects()) {
         if (potionEffect.getId() == n) {
            return false;
         }
      }

      return true;
   }

   private boolean isBestPotionOfType(PotionItem itemPotion, StatusEffectInstance potionEffect, boolean flag) {
      for (int i = flag ? 36 : 9; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof PotionItem) {
            PotionItem item = (PotionItem)stack.getItem();
            if (item != itemPotion && !itemPotion.getPotionEffects(stack).isEmpty() && PotionItem.isSplashPotion(stack.getMetadata())) {
               StatusEffectInstance potionEffect2 = (StatusEffectInstance)item.getPotionEffects(stack).get(0);
               if (potionEffect2.getId() == potionEffect.getId()) {
                  if (potionEffect.getAmplifier() > potionEffect2.getAmplifier()) {
                     return false;
                  }

                  return potionEffect.getDuration() <= potionEffect2.getDuration() || potionEffect.getAmplifier() != potionEffect2.getAmplifier();
               }
            }
         }
      }

      return true;
   }

   private void swapToHotbar(int n, int n2) {
      mc.interactionManager.clickSlot(mc.player.playerMenu.networkId, n, n2, 2, mc.player);
   }

   private boolean canThrowPotion() {
      return !mc.player.isUsingItem()
         && (!mc.options.useKey.isPressed() || mc.interactionManager.hasAttackCooldown())
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && !mc.player.hasItemInUse()
         && (mc.isNotInGui() || this.inInv.getValue() && mc.screen instanceof SurvivalInventoryScreen);
   }

   public int getTargetHotbarSlot() {
      return this.resolveHotbarSlot(this.potionSlot);
   }

   private boolean hasValidPotionTarget() {
      return this.potionSlot > 0 && this.selectedPotion != null;
   }

   private boolean isSilentSlotSettingVisible() {
      return !this.instant.getValue();
   }

   private boolean isDelayBetweenClickVisible() {
      return !this.instant.getValue();
   }

   private boolean isDelayBeforeClickVisible() {
      return !this.instant.getValue();
   }
}
