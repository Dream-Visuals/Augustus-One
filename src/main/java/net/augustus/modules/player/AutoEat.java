package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

public class AutoEat extends Module implements ClickListener, PacketListener, SilentSlotListener {
   private final TimeHelper timeHelper = new TimeHelper();
   private int foodHotbarSlot = -1;
   private int previousFoodHotbarSlot = -1;
   private final RandomizedRangeSettings hunger = new RandomizedRangeSettings(this, "Hunger", 20.0, 20.0, 0.0, 20.0, 0).withoutNotInARow();
   private final BooleanValue useGapple = new BooleanValue(this, "UseGapple", false);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final BooleanValue notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
   private final BooleanValue notWhileScaffold = new BooleanValue(this, "NotWhileScaffold", true);

   public AutoEat() {
      super("AutoEat", "AutomatischEssen", new Color(252, 186, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.hunger.nextValue();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721 || packet instanceof C_24866764) {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_28396371.f_29439708.f_13682807 == this.foodHotbarSlot || this.foodHotbarSlot <= -1) {
         if (this.foodHotbarSlot >= 0 && mc.isNotInGui() && mc.getTicksWithoutScreen() > 3) {
            event.setRightMouseDown(true);
         } else if (this.previousFoodHotbarSlot >= 0) {
            this.hunger.nextValue();
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.previousFoodHotbarSlot = this.foodHotbarSlot;
      this.foodHotbarSlot = -1;
      if (this.shouldEat()) {
         double d = -100.0;
         double d2 = -100.0;
         int n = -1;
         int n2 = -1;

         for (int i = 0; i < 9; i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510();
            if (stack != null && stack.m_23235460() instanceof C_16776552) {
               C_16776552 item = (C_16776552)stack.m_23235460();
               double itemScore = InventoryUtil.getItemScore(stack);
               if (item.equals(C_97448347.f_75193511)) {
                  if (itemScore > d2) {
                     d2 = itemScore;
                     n2 = i;
                  }
               } else if (itemScore > d) {
                  d = itemScore;
                  n = i;
               }
            }
         }

         this.foodHotbarSlot = n == -1 && this.useGapple.getValue() ? n2 : n;
         if (!this.timeHelper.reached(250L)) {
            this.foodHotbarSlot = -1;
         }

         if (this.foodHotbarSlot != -1) {
            SilentSlotManager.requestSlot(this, 3, this.foodHotbarSlot, this.silentSlotSwitching.getValue());
         }
      }
   }

   private boolean shouldEat() {
      return mc.f_28396371.m_78327552().m_29515665() < this.hunger.getLastIntValue()
         && mc.f_28396371.f_41909716 > 20
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() > 3
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null || !this.notWhileKillAura.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue());
   }
}
