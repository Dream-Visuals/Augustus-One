package net.augustus.modules.fun;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.EventKey;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.fun.helper.LagReportStage;
import net.augustus.settings.KeybindSetting;
import net.augustus.utils.TextFormatUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97147141;

public class Lag extends Module implements TickListener, PacketListener, KeyListener, RenderListener {
   private final KeybindSetting lagToggleKey = new KeybindSetting(this, "LagToggleKey");
   private LagReportStage lagReportStage;
   private boolean lagging = false;
   private final ArrayList<String> discoveredPlayers = new ArrayList();
   private final ArrayList reportedPlayers = new ArrayList();

   public Lag() {
      super("Lag", "Verzögerung", new Color(201, 240, 153), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      this.lagReportStage = LagReportStage.SEND_MESSAGE;
      this.lagging = false;
      this.discoveredPlayers.clear();
      this.reportedPlayers.clear();
      if (mc.f_28396371 != null) {
         mc.f_28396371.m_83442988("/language german");
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(14);
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.lagging) {
         mc.f_70816363 = (C_85740840)null;
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.lagging) {
         switch (this.lagReportStage) {
            case SEND_MESSAGE:
               for (String str : this.discoveredPlayers) {
                  if (!this.reportedPlayers.contains(str)) {
                     mc.f_28396371.m_83442988("/report " + str);
                     this.lagReportStage = LagReportStage.CLICK;
                     this.reportedPlayers.add(str);
                     break;
                  }
               }
               break;
            case CLICK:
               if (mc.lastDisplayedScreen instanceof C_80147496) {
                  C_80147496 lastDisplayedScreen = (C_80147496)mc.lastDisplayedScreen;

                  for (int i = 0; i < lastDisplayedScreen.f_76651046.f_84566804.size(); i++) {
                     C_88708284 stack = lastDisplayedScreen.f_76651046.m_89372629(i).m_96527510();
                     if (stack != null && stack.m_23235460() instanceof C_64104387) {
                        mc.f_17639899.m_01117962(lastDisplayedScreen.f_76651046.f_66294390, -999, 0, 4, mc.f_28396371);
                        mc.f_17639899.m_01117962(lastDisplayedScreen.f_76651046.f_66294390, i, 0, 0, mc.f_28396371);
                        this.lagReportStage = LagReportStage.CLOSE;
                        break;
                     }
                  }
               }
               break;
            case CLOSE:
               if (mc.lastDisplayedScreen instanceof C_80147496) {
                  mc.f_28396371.m_13107648();
                  this.lagReportStage = LagReportStage.SEND_MESSAGE;
               }
         }
      } else {
         if (mc.lastDisplayedScreen instanceof C_80147496 && (this.lagReportStage == LagReportStage.CLOSE || this.lagReportStage == LagReportStage.CLICK)) {
            mc.f_28396371.m_13107648();
            this.lagReportStage = LagReportStage.SEND_MESSAGE;
         }

         for (C_97147141 networkPlayerInfo : mc.m_55181026().m_14477822()) {
            String playerName = networkPlayerInfo.getPlayerName();
            if (TextFormatUtil.isCleanPlayerName(playerName) && !this.discoveredPlayers.contains(playerName) && !playerName.equals(mc.f_69329575.m_46001946())) {
               this.discoveredPlayers.add(playerName);
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         this.reportedPlayers.clear();
      }

      if (packet instanceof C_47185453 && ((C_47185453)packet).m_02570234().m_30058393().contains("Spieler konnte nicht gefunden werden")) {
         this.lagReportStage = LagReportStage.SEND_MESSAGE;
         event.cancel();
      }
   }

   @Override
   public void onToggleKey(EventKey event) {
      if (event.getKeyCode() == this.lagToggleKey.getKeyCode()) {
         this.lagging = !this.lagging;
         if (this.lagging) {
            this.lagReportStage = LagReportStage.SEND_MESSAGE;
            this.sendChatMessage("Start lagging");
         } else {
            this.sendChatMessage("Stop lagging");
         }
      }
   }
}
