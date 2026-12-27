package net.augustus.modules.player;

import java.awt.Color;
import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_43232316.C_83211847;

public class ReverseAutoArmor extends Module implements TickListener {
   private final DoubleValue startDelay = new DoubleValue(this, "StartDelay", 200.0, 0.0, 400.0, 0);
   public final RangeSetting delay = new RangeSetting(this, "Delay", 70.0, 120.0, 0.0, 400.0, 0);
   public final BooleanValue drop = new BooleanValue(this, "Drop", false);
   public final BooleanValue bot = new BooleanValue(this, "Bot", false);
   private final TimeHelper actionTimer = new TimeHelper();
   private final TimeHelper inventoryOpenTimer = new TimeHelper();
   private long nextActionDelayMs;
   private boolean openedByBot = false;

   public ReverseAutoArmor() {
      super("ReverseAutoArmor", "RüstungAusziehen", new Color(252, 186, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null
         && mc.f_26407825 != null
         && Augustus.getInstance().getModuleManager() != null
         && Augustus.getInstance().getModuleManager().invManager.isToggled()) {
         this.sendChatMessage("ReverseAutoArmor only works when InvManager is disabled!");
      }

      this.nextActionDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      if (mc.f_70816363 instanceof C_85589673 && !ClientManagers.moduleManager.invManager.isToggled()) {
         if (this.inventoryOpenTimer.reached(this.startDelay.getValue())) {
            boolean flag = true;

            for (int i = 5; i < 9; i++) {
               if (((C_12356698)mc.f_28396371.f_67740326.f_84566804.get(i)).m_96527510() != null) {
                  flag = false;
                  long nextActionDelayMs2 = this.nextActionDelayMs;
                  if (this.actionTimer.reached(nextActionDelayMs2)) {
                     this.nextActionDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
                     if (this.drop.getValue()) {
                        mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, i, 1, 4, mc.f_28396371);
                        if (this.nextActionDelayMs != 0L) {
                           return;
                        }
                     } else {
                        C_85589673 currentScreen = (C_85589673)mc.f_70816363;
                        C_12356698 slot = currentScreen.f_76651046.m_89372629(i);

                        try {
                           currentScreen.forceShiftClick = true;
                           currentScreen.m_23755539(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664, 0);
                        } catch (Exception e) {
                           throw new RuntimeException(e);
                        }

                        if (this.nextActionDelayMs != 0L) {
                           return;
                        }
                     }

                     this.actionTimer.reset();
                  }
               }
            }

            if (this.bot.getValue() && flag && this.openedByBot) {
               mc.m_52715402((C_85740840)null);
               this.openedByBot = false;
            }
         }
      } else {
         this.inventoryOpenTimer.reset();
         if (mc.f_70816363 instanceof C_85589673 && this.openedByBot) {
            mc.m_52715402((C_85740840)null);
            this.openedByBot = false;
         }
      }

      if (this.bot.getValue() && mc.f_28396371.f_41909716 == 10 && mc.isNotInGui()) {
         for (int j = 5; j < 9; j++) {
            if (((C_12356698)mc.f_28396371.f_67740326.f_84566804.get(j)).m_96527510() != null) {
               mc.m_55181026().m_43500316(new C_43232316(C_83211847.f_80764515));
               mc.m_52715402(new C_85589673(mc.f_28396371));
               this.openedByBot = true;
               break;
            }
         }
      }
   }
}
