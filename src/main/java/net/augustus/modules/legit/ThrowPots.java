package net.augustus.modules.legit;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.augustus.events.EventClick;
import net.augustus.events.EventKey;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.KeybindSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TuplePair;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92086655;

public class ThrowPots extends Module implements SilentSlotListener, ClickListener, KeyListener {
   private final RandomizedRangeSettings delayBetweenSwitchAndClick = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this, "DelayBetweenSwitchAndClick", 1.0, 2.0, 0.0, 5.0, 0
      )
      .withoutNotInARow()
      .markAllVisualOnly();
   private final RandomizedRangeSettings delayToSwitchToOriginalSlot = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this, "DelayToSwitchToOriginalSlot", 1.0, 2.0, 0.0, 5.0, 0
      )
      .withoutNotInARow()
      .markAllVisualOnly();
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final ArrayList queuedPotions = new ArrayList();
   private final ArrayList<TuplePair> potionKeybinds = new ArrayList();
   private int ticksSinceSlotSwitch = 0;
   private int ticksSinceThrow = 0;
   private boolean potionThrown = false;

   public ThrowPots() {
      super("ThrowPots", "SchmeißeTränke", new Color(70, 139, 166), Categorys.LEGIT);
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "RegenerationPotionKey").markVisualOnly(), 10));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "SpeedPotionKey").markVisualOnly(), 1));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "PoisonPotionKey").markVisualOnly(), 19));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "FireResistancePotionKey").markVisualOnly(), 12));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "InstantHealthPotionKey").markVisualOnly(), 6));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "NightVisionPotionKey").markVisualOnly(), 16));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "WeaknessPotionKey").markVisualOnly(), 18));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "StrengthPotionKey").markVisualOnly(), 5));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "SlownessPotionKey").markVisualOnly(), 2));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "JumpBoostPotionKey").markVisualOnly(), 8));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "InstantDamagePotionKey").markVisualOnly(), 7));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "WaterBreathingPotionKey").markVisualOnly(), 13));
      this.potionKeybinds.add(new TuplePair(new KeybindSetting(this, "InvisibilityPotionKey").markVisualOnly(), 14));
   }

   @Override
   public void onEnable() {
      this.resetThrowState();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(14);
   }

   @Override
   public void onClick(EventClick event) {
      this.ticksSinceSlotSwitch++;
      this.ticksSinceThrow++;
      if (!this.queuedPotions.isEmpty() && this.canThrowPotion()) {
         TuplePair tuplePair = (TuplePair)this.queuedPotions.get(0);
         if (this.ticksSinceSlotSwitch > this.delayBetweenSwitchAndClick.getLastIntValue()
            && mc.f_28396371.f_29439708.f_13682807 == (Integer)tuplePair.getSecond()
            && !this.potionThrown) {
            event.addRightClicks(1);
            this.potionThrown = true;
            this.ticksSinceThrow = 0;
            this.delayBetweenSwitchAndClick.nextValue();
            this.delayToSwitchToOriginalSlot.nextValue();
         }

         if (this.potionThrown && this.ticksSinceThrow >= this.delayToSwitchToOriginalSlot.getLastIntValue()) {
            this.queuedPotions.remove(0);
            this.resetThrowState();
         }
      } else {
         this.queuedPotions.clear();
         this.resetThrowState();
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (!this.queuedPotions.isEmpty() && this.canThrowPotion()) {
         TuplePair tuplePair = (TuplePair)this.queuedPotions.get(0);
         if (mc.f_28396371.f_29439708.f_13682807 != (Integer)tuplePair.getSecond()) {
            this.resetThrowState();
         }

         int second = (Integer)tuplePair.getSecond();
         SilentSlotManager.requestSlot(this, 0, second, this.silentSlotSwitching.getValue());
      }
   }

   @Override
   public void onToggleKey(EventKey event) {
      int keyCode = event.getKeyCode();

      for (TuplePair tuplePair : this.potionKeybinds) {
         if (((KeybindSetting)tuplePair.getFirst()).getKeyCode() == keyCode) {
            int second = (Integer)tuplePair.getSecond();
            TuplePair tuplePair2 = this.findSplashPotionInHotbar(second);
            if (tuplePair2 != null) {
               this.queuedPotions.add(tuplePair2);
            }

            return;
         }
      }
   }

   private void resetThrowState() {
      this.ticksSinceThrow = 0;
      this.ticksSinceSlotSwitch = 0;
      this.potionThrown = false;
   }

   private boolean canThrowPotion() {
      return mc.isNotInGui();
   }

   private TuplePair findSplashPotionInHotbar(int n) {
      for (int i = 0; i < 9; i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_92086655 && C_92086655.m_30601251(stack.m_21098843())) {
            List effects = ((C_92086655)stack.m_23235460()).m_91904504(stack);
            if (!effects.isEmpty() && ((C_30281404)effects.get(0)).m_18765928() == n) {
               return new TuplePair(stack, i);
            }
         }
      }

      return null;
   }
}
