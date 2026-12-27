package net.augustus.modules.fun;

import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_97147141;

public class PartySpammer extends Module implements PacketListener, TickListener {
   private final DoubleValue inviteDelay = new DoubleValue(this, "InviteDelay", 1000.0, 0.0, 4000.0, 0);
   private final BooleanValue hidePartyMessage = new BooleanValue(this, "HidePartyMessage", true);
   private Collection pendingPlayerInfos = new LinkedList();

   public PartySpammer() {
      super("PartySpammer", "FeierNachrichtenÜberschütter", new Color(204, 230, 122), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         this.pendingPlayerInfos = mc.m_55181026().getPlayerInfoMap2().values();
      }
   }

   @Override
   public void onDisable() {
      this.pendingPlayerInfos.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (mc.m_55181026().getPlayerInfoMap2().values().size() > 1) {
         if (mc.f_28396371.f_41909716 % (int)Math.max(1.0, this.inviteDelay.getValue() / 50.0 * 2.0) == 0) {
            if (this.pendingPlayerInfos.isEmpty()) {
               this.pendingPlayerInfos = mc.m_55181026().getPlayerInfoMap2().values();
            }

            Iterator it = this.pendingPlayerInfos.iterator();

            while (it.hasNext()) {
               C_97147141 networkPlayerInfo = (C_97147141)it.next();
               if (networkPlayerInfo != null && networkPlayerInfo.m_15269411() != null) {
                  String name2 = networkPlayerInfo.m_15269411().getName();
                  if (name2 != null && name2.length() >= 3 && !name2.contains("§") && !name2.contains("#") && !name2.contains(" ") && name2.length() < 17) {
                     if (!name2.equals(mc.f_28396371.m_98997855()) && !ClientManagers.moduleManager.midClick.isFriend(name2)) {
                        mc.f_28396371.m_83442988("/party invite " + name2);
                        it.remove();
                        break;
                     }

                     it.remove();
                  }
               }
            }
         } else if (mc.f_28396371.f_41909716 % (int)Math.max(1.0, this.inviteDelay.getValue() / 50.0) == 0) {
            mc.f_28396371.m_83442988("/party leave");
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.hidePartyMessage.getValue()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_47185453) {
            C_47185453 packet2 = (C_47185453)packet;
            if (packet2.m_02570234().m_30058393().contains("Party") || packet2.m_02570234().m_30058393().contains("party")) {
               event.cancel();
            }
         }
      }
   }
}
