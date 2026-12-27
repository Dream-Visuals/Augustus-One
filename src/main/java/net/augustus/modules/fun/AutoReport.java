package net.augustus.modules.fun;

import java.awt.Color;
import java.util.HashSet;
import java.util.Iterator;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TextFormatUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_97147141;

public class AutoReport extends Module implements PacketListener, TickListener {
   private final RandomizedRangeSettings delay = new RandomizedRangeSettings(this, "Delay", 11000.0, 13000.0, 0.0, 15000.0, 0).withoutNotInARow();
   private final BooleanValue hideMessages = new BooleanValue(this, "HideMessages", true);
   private int reportedCount = 0;
   private final TimeHelper timeHelper = new TimeHelper();
   private final HashSet reportedPlayers = new HashSet();
   private final HashSet pendingPlayers = new HashSet();

   public AutoReport() {
      super("AutoReport", "AutomatischeMeldung", new Color(167, 245, 66), Categorys.FUN);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.pendingPlayers.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onTick() {
      this.setSuffix("" + this.reportedCount);
      if (mc.f_28396371.f_41909716 > 50) {
         for (C_97147141 networkPlayerInfo : mc.m_55181026().m_14477822()) {
            String playerName = networkPlayerInfo.getPlayerName();
            if (!playerName.equals(mc.f_69329575.m_46001946())
               && !this.reportedPlayers.contains(playerName)
               && !ClientManagers.moduleManager.midClick.isFriend(playerName)) {
               this.pendingPlayers.add(playerName);
            }
         }

         if (this.timeHelper.reached((long)this.delay.getLastIntValue())) {
            this.delay.nextValue();
            Iterator it = this.pendingPlayers.iterator();

            while (it.hasNext()) {
               String str2 = (String)it.next();
               if (str2.equals(mc.f_69329575.m_46001946()) || this.reportedPlayers.contains(str2) || ClientManagers.moduleManager.midClick.isFriend(str2)) {
                  return;
               }

               if (!TextFormatUtil.isValidMinecraftUsername(str2)) {
                  this.reportedPlayers.add(str2);
                  it.remove();
               } else {
                  boolean flag = false;

                  for (C_97147141 networkPlayerInfo2 : mc.m_55181026().m_14477822()) {
                     if (networkPlayerInfo2.getPlayerName().equals(str2)) {
                        flag = true;
                        break;
                     }
                  }

                  if (!flag) {
                     mc.f_28396371.m_83442988("/report " + str2 + " hacking confirm");
                     this.timeHelper.reset();
                     this.reportedPlayers.add(str2);
                     it.remove();
                     this.reportedCount++;
                     break;
                  }
               }
            }

            return;
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.hideMessages.getValue()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_47185453 && ((C_47185453)packet).m_02570234().m_30058393().contains("[Guardian]")) {
            event.cancel();
         }
      }
   }
}
