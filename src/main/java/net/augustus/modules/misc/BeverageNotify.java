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
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.PotionItem;

public class BeverageNotify extends Module implements TickListener, LoadWorldListener {
   private final BooleanValue deadPlayers = (BooleanValue)new BooleanValue(this, "DeadPlayers", true).markVisualOnly();
   private final DoubleValue notifyDelay = (DoubleValue)new DoubleValue(this, "NotifyDelay", 4000.0, 0.0, 10000.0, 0).markVisualOnly();
   private final HashMap notifiedCooldowns = new HashMap();

   public BeverageNotify() {
      super("BeverageNotify", "GetränkeWarnung", new Color(245, 200, 66), Categorys.MISC);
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
   public void onEarlyTick() {
      ((java.util.List<net.minecraft.entity.living.player.PlayerEntity>)(java.util.List)mc.world.players).stream().filter(obj -> this.shouldNotifyDrinking((PlayerEntity)obj)).forEach(obj2 -> this.notifyPlayerDrinking((PlayerEntity)obj2));
   }

   private boolean shouldNotifyDrinking(PlayerEntity player) {
      boolean flag = (!player.removed || this.deadPlayers.getValue())
         && !(player instanceof LocalClientPlayerEntity)
         && player.hasItemInUse()
         && player.getItemInHand() != null
         && player.getItemInHand().getItem() instanceof PotionItem;
      if (flag) {
         Long val = (Long)this.notifiedCooldowns.get(player.getName());
         if (val != null) {
            if (val > System.currentTimeMillis()) {
               return false;
            }

            this.notifiedCooldowns.remove(player.getName());
         }
      }

      return flag;
   }

   private void notifyPlayerDrinking(PlayerEntity player) {
      String str = "§e"
         + player.getName()
         + "§r is drinking "
         + (player.getItemInHand() != null ? "\"" + player.getItemInHand().getHoverName() + "\"" : "")
         + "!";
      this.sendChatMessage(str);
      if (Augustus.getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.BEVERAGE_NOTIFICATION.isSelected()) {
         NotificationLevel info = NotificationLevel.INFO;
         NotificationManager.pushNotification("BeverageNotify", str, info);
      }

      this.notifiedCooldowns.put(player.getName(), (long)(System.currentTimeMillis() + this.notifyDelay.getValue()));
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.notifiedCooldowns.clear();
   }
}
