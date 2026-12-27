package net.augustus.modules.fun;

import java.awt.Color;
import java.util.HashMap;
import net.augustus.Augustus;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DynamicSettingList;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TextInputSetting;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_57778754;

public class KillMessage extends Module implements PacketListener, TickListener {
   private final StringValue sequence = new StringValue(this, "Sequence", "YourFirst", new String[]{"Irrelevant", "YourFirst", "OpponentFirst"});
   private final StringValue killMessageMode = new StringValue(
      this, "KillMessageMode", "Augustus", new String[]{"Augustus", "L", "GG", "GG AC", "Hahaha", "Spectate", "Random", "Custom"}
   );
   private final RandomizedRangeSettings delay = new RandomizedRangeSettings(this, "Delay", 500.0, 2000.0, 0.0, 4000.0, 0).withoutNotInARow();
   private final BooleanValue inInv = new BooleanValue(this, "InInv", false);
   public final DynamicSettingList customKillmessages;
   private int randomMessageIndex;
   private final HashMap<String, Object> pendingKillMessages;
   private final TimeHelper timeHelper;

   public KillMessage() {
      super("KillMessage", "Tötungsnachricht", new Color(46, 77, 66), Categorys.FUN);
      DynamicSettingList dynamicSettingList2 = new DynamicSettingList(this, "CustomKillmessages", n -> this.createCustomMessageSetting(n), 1, 50)
         .withInitialCount(1);
      SettingVisibilityCondition condition = () -> this.killMessageMode.getSelectedValue().equals("Custom");
      this.customKillmessages = (DynamicSettingList)dynamicSettingList2.withVisibility(condition);
      this.randomMessageIndex = 1;
      this.pendingKillMessages = new HashMap();
      this.timeHelper = new TimeHelper();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.pendingKillMessages.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_47185453 && mc.f_28396371 != null && mc.f_26407825 != null) {
         String unformattedText = ((C_47185453)packet).m_02570234().m_30058393();
         String name2 = mc.f_28396371.m_98997855();
         if (unformattedText.contains(name2)) {
            String[] parts = unformattedText.split(" ");

            for (C_42232651 entity : mc.f_26407825.f_97717459) {
               String name3 = entity.m_98997855();
               if (!(entity instanceof C_57778754) && unformattedText.contains(name3)) {
                  for (String str : parts) {
                     if (this.sequence.getSelectedValue().equals("YourFirst")) {
                        if (str.contains(name2)) {
                           break;
                        }

                        if (str.contains(name3)) {
                           return;
                        }
                     } else {
                        if (str.contains(name2)) {
                           return;
                        }

                        if (str.contains(name3)) {
                           break;
                        }
                     }
                  }

                  this.pendingKillMessages.put(name3, (long)(System.currentTimeMillis() + this.delay.nextValue()));
               }
            }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (!this.inInv.getValue() || mc.f_70816363 == null) {
         for (String str : this.pendingKillMessages.keySet()) {
            if ((Long)this.pendingKillMessages.get(str) > System.currentTimeMillis() && this.timeHelper.reached((long)this.delay.getLastIntValue())) {
               this.sendKillMessage(str);
               this.timeHelper.reset();
               break;
            }
         }
      }
   }

   private void sendKillMessage(String str) {
      String str2 = this.killMessageMode.getSelectedValue();
      switch (str2) {
         case "Augustus":
            mc.f_28396371.m_83442988(str + " killed by " + Augustus.getInstance().getName() + "! Learn to cheat Autoclicker User");
            break;
         case "L":
            mc.f_28396371.m_83442988("L " + str);
            break;
         case "GG":
            mc.f_28396371.m_83442988("gg " + str);
            break;
         case "GG AC":
            mc.f_28396371.m_83442988("gg ac user " + str);
            break;
         case "Hahaha":
            mc.f_28396371.m_83442988("hahahahahaha " + str);
            break;
         case "Spectate":
            mc.f_28396371.m_83442988("Wie ist es so zu spectaten " + str + "?");
            break;
         case "Random":
            switch (this.randomMessageIndex) {
               case 1:
                  mc.f_28396371.m_83442988("L " + str);
                  this.randomMessageIndex++;
                  return;
               case 2:
                  mc.f_28396371.m_83442988("gg " + str);
                  this.randomMessageIndex++;
                  return;
               case 3:
                  mc.f_28396371.m_83442988("gg ac user " + str);
                  this.randomMessageIndex++;
                  return;
               case 4:
                  mc.f_28396371.m_83442988("HAHAHAHAHHAHA " + str);
                  this.randomMessageIndex = 1;
                  return;
               default:
                  return;
            }
         case "Custom":
            TextInputSetting textInputSetting = (TextInputSetting)this.customKillmessages.nextEntry();
            if (textInputSetting != null) {
               mc.f_28396371.m_83442988(textInputSetting.getValue() + " " + str);
            }
      }
   }

   private TextInputSetting createCustomMessageSetting(int n) {
      return new TextInputSetting(this, "Message_" + n, "killed by Augustus" + Augustus.getInstance().getVersion() + "!");
   }
}
