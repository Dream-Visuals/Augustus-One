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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_65195890;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_20099658.C_04602016;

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
   private C_92086655 selectedPotion;
   private C_88708284 selectedPotionStack;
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
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_65195890) {
         C_65195890 packet2 = (C_65195890)packet;
         if (packet2.m_42302586() < this.lastServerHealth) {
            this.predictedHealth = packet2.m_42302586();
         }

         this.lastServerHealth = packet2.m_42302586();
      }
   }

   @Override
   public void onEarlyTick() {
      if ((this.timeHelper.reached(1000L) || this.needsAdditionalHeal) && this.canThrowPotion()) {
         TuplePair tuplePair = this.findBestPotionSlot(this.hotbarOnly.getValue());
         this.potionSlot = (Integer)tuplePair.getFirst();
         this.selectedPotionStack = (C_88708284)tuplePair.getSecond();
         this.selectedPotion = this.selectedPotionStack != null ? (C_92086655)this.selectedPotionStack.m_23235460() : null;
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

         C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
         if (currentEquippedItem != null
            && currentEquippedItem.m_23235460() instanceof C_92086655
            && n == mc.f_28396371.f_29439708.f_13682807
            && ((C_92086655)currentEquippedItem.m_23235460()).equals(this.selectedPotion)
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
         int currentItem = mc.f_28396371.f_29439708.f_13682807;
         if (currentItem != this.potionSlot - 36) {
            int n = this.resolveHotbarSlot(this.potionSlot);
            if (n != this.potionSlot - 36) {
               this.swapToHotbar(this.potionSlot, n);
            }

            mc.f_28396371.f_92520382.m_43500316(new C_21412062(n));
            mc.f_28396371.f_92520382.m_43500316(new C_04602016(mc.f_28396371.f_80130373, 90.0F, mc.f_28396371.f_47825615));
            mc.f_28396371.f_92520382.m_43500316(new C_18902094(mc.f_28396371.f_29439708.m_87969967(n)));
            this.updateChainHealState();
            mc.f_28396371.f_92520382.m_43500316(new C_21412062(currentItem));
         } else {
            mc.f_28396371.f_92520382.m_43500316(new C_04602016(mc.f_28396371.f_80130373, 90.0F, mc.f_28396371.f_47825615));
            mc.f_28396371.f_92520382.m_43500316(new C_18902094(mc.f_28396371.f_29439708.m_87969967(this.potionSlot - 36)));
         }

         this.timeHelper.reset();
         this.potionSlot = -1;
      }
   }

   private void updateChainHealState() {
      if (this.selectedPotion != null && this.selectedPotionStack != null && this.selectedPotion.m_36762243(this.selectedPotionStack)) {
         C_30281404 potionEffect = (C_30281404)this.selectedPotion.m_91904504(this.selectedPotionStack).get(0);
         if (potionEffect.m_18765928() != 6) {
            this.needsAdditionalHeal = false;
         } else {
            int n = (int)(1.0 * (4 << potionEffect.m_93377630()) + 0.5);
            this.needsAdditionalHeal = (int)((mc.f_28396371.m_42484344() - this.predictedHealth) / n) > 0.85;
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
      if (n < 0 || n > mc.f_28396371.f_67740326.f_84566804.size()) {
         return n;
      } else if (n >= 36) {
         return n - 36;
      } else {
         for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack == null || stack.m_23235460() instanceof C_92086655) {
               return i - 36;
            }
         }

         return 6;
      }
   }

   private TuplePair findBestPotionSlot(boolean flag) {
      for (int i = flag ? 36 : 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_92086655) {
            C_92086655 item = (C_92086655)stack.m_23235460();
            List effects = item.m_91904504(stack);
            if (effects != null && !effects.isEmpty() && C_92086655.m_30601251(stack.m_21098843())) {
               C_30281404 potionEffect = (C_30281404)item.m_91904504(stack).get(0);
               switch (potionEffect.m_18765928()) {
                  case 6:
                     if (mc.f_28396371.getCurrentHealth() < this.healHearts.getValue()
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
                     if ((!(mc.f_28396371.getCurrentHealth() >= this.healHearts.getValue()) || potionEffect.m_18765928() != 10)
                        && (AutoPotPotionOption.SPEED.isSelected() || potionEffect.m_18765928() != 1)
                        && this.lacksPotionEffect(potionEffect.m_18765928())
                        && this.isBestPotionOfType(item, potionEffect, flag)) {
                        this.needsAdditionalHeal = false;
                        return new TuplePair(i, stack);
                     }
                     break;
                  default:
                     if (!C_26934808.f_21633586[potionEffect.m_18765928()].m_95943216()
                        && AutoPotPotionOption.ALL_POSITIVE.isSelected()
                        && this.lacksPotionEffect(potionEffect.m_18765928())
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
      for (C_30281404 potionEffect : mc.f_28396371.m_90679760()) {
         if (potionEffect.m_18765928() == n) {
            return false;
         }
      }

      return true;
   }

   private boolean isBestPotionOfType(C_92086655 itemPotion, C_30281404 potionEffect, boolean flag) {
      for (int i = flag ? 36 : 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_92086655) {
            C_92086655 item = (C_92086655)stack.m_23235460();
            if (item != itemPotion && !itemPotion.m_91904504(stack).isEmpty() && C_92086655.m_30601251(stack.m_21098843())) {
               C_30281404 potionEffect2 = (C_30281404)item.m_91904504(stack).get(0);
               if (potionEffect2.m_18765928() == potionEffect.m_18765928()) {
                  if (potionEffect.m_93377630() > potionEffect2.m_93377630()) {
                     return false;
                  }

                  return potionEffect.m_58936292() <= potionEffect2.m_58936292() || potionEffect.m_93377630() != potionEffect2.m_93377630();
               }
            }
         }
      }

      return true;
   }

   private void swapToHotbar(int n, int n2) {
      mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, n2, 2, mc.f_28396371);
   }

   private boolean canThrowPotion() {
      return !mc.f_28396371.m_96360515()
         && (!mc.f_58088711.f_49149367.m_70603120() || mc.f_17639899.m_55852432())
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && !mc.f_28396371.m_14571956()
         && (mc.isNotInGui() || this.inInv.getValue() && mc.f_70816363 instanceof C_85589673);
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
