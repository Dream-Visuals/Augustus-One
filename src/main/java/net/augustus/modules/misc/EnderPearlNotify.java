package net.augustus.modules.misc;

import java.awt.Color;
import java.util.HashMap;
import net.augustus.Augustus;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.options.NotificationCategoryOption;
import net.augustus.ui.notifications.NotificationLevel;
import net.augustus.ui.notifications.NotificationManager;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_75579916;

public class EnderPearlNotify extends Module implements TickListener, LoadWorldListener {
   private final BooleanValue deadPlayers = (BooleanValue)new BooleanValue(this, "DeadPlayers", true).markVisualOnly();
   private final DoubleValue notifyDelay = (DoubleValue)new DoubleValue(this, "NotifyDelay", 4000.0, 0.0, 10000.0, 0).markVisualOnly();
   private final HashMap notifiedCooldowns = new HashMap();

   public EnderPearlNotify() {
      super("EnderPearlNotify", "PerlenWarnung", new Color(66, 224, 245), Categorys.MISC);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.notifiedCooldowns.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.notifiedCooldowns.clear();
   }

   @Override
   public void onEarlyTick() {
      mc.f_26407825.f_51003174.stream().filter(obj -> this.shouldNotifyEnderPearl(obj)).forEach(obj2 -> this.notifyPlayerHoldingPearl(obj2));
   }

   private boolean shouldNotifyEnderPearl(C_40996800 player) {
      boolean flag = (!player.f_42219270 || this.deadPlayers.getValue())
         && !(player instanceof C_57778754)
         && player.m_01577449() != null
         && player.m_01577449().m_23235460() instanceof C_75579916;
      if (flag) {
         Long val = (Long)this.notifiedCooldowns.get(player.m_98997855());
         if (val != null) {
            if (val > System.currentTimeMillis()) {
               return false;
            }

            this.notifiedCooldowns.remove(player.m_98997855());
         }
      }

      return flag;
   }

   private void notifyPlayerHoldingPearl(C_40996800 player) {
      String str = "§e" + player.m_98997855() + "§r has an Ender Pearl in their hand!";
      this.sendChatMessage(str);
      if (Augustus.getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.ENDER_PEARL_NOTIFICATION.isSelected()) {
         NotificationLevel info = NotificationLevel.INFO;
         NotificationManager.pushNotification("EnderPearlNotify", str, info);
      }

      this.notifiedCooldowns.put(player.m_98997855(), (long)(System.currentTimeMillis() + this.notifyDelay.getValue()));
   }
}
