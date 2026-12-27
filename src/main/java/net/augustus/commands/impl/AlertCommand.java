package net.augustus.commands.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import net.augustus.Augustus;
import net.augustus.commands.Command;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.settings.DoubleListSetting;
import net.augustus.settings.StringListSetting;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.NumberFormatUtil;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_97147141;

public class AlertCommand extends Command implements TickListener {
   private final StringListSetting alertNames = new StringListSetting(Augustus.getInstance().getModuleManager().clientSettings, "AlertNames", new ArrayList());
   private boolean needsInit;
   private final HashSet alertedPlayers;
   private final DoubleListSetting alertDistances;
   private final HashMap<String, Object> alertMap;

   private void removeAlert(String str) {
      Double d = (Double)this.alertMap.get(str);
      if (d != null) {
         this.alertMap.remove(str);
         this.alertNames.remove(str);
         this.alertDistances.remove(d);
      }
   }

   public boolean hasAlert(String str) {
      return this.alertMap.containsKey(str);
   }

   public AlertCommand() {
      super("alert");
      ClientSettings augustusServer = Augustus.getInstance().getModuleManager().clientSettings;
      ArrayList list = new ArrayList();
      String str = "AlertNumbers";
      this.alertDistances = new DoubleListSetting(augustusServer, str, list);
      this.alertMap = new HashMap();
      this.alertedPlayers = new HashSet();
      this.needsInit = true;
      EventManager.getEventBus().subscribe(40, this);
   }

   public void sendUsageMessage() {
      this.sendChat("§7" + this.getCommand() + " [§cadd/remove/clear/list§7]");
   }

   public void sendRemoveUsageMessage() {
      this.sendChat("§7" + this.getCommand() + " [§cremove§7] [§2Name§7]");
   }

   private void loadAlertsFromSettings() {
      for (int n = 0; n < this.alertNames.size() && n < this.alertDistances.size(); n++) {
         String str = (String)this.alertNames.get(n);
         Double d = (Double)this.alertDistances.get(n);
         if (str != null && d != null) {
            this.alertMap.put(str, d);
         }
      }

      this.needsInit = false;
   }

   private void clearAlerts() {
      this.alertMap.clear();
      this.alertNames.clear();
      this.alertDistances.clear();
   }

   @Override
   public void onEarlyTick() {
      if (this.needsInit) {
         this.loadAlertsFromSettings();
      }

      if (!this.alertMap.isEmpty()) {
         HashSet set = new HashSet();

         for (C_40996800 player : mc.f_26407825.f_51003174) {
            if (!(player instanceof C_57778754) && player.m_37763343() != null) {
               String name = player.m_37763343().getName();
               Double d = (Double)this.alertMap.get(name);
               if (d != null) {
                  if (d < 0.0) {
                     if (!this.alertedPlayers.contains(name)) {
                        ChatUtil.sendChat("§cALERT: Player " + name + " is nearby!");
                        this.alertedPlayers.add(name);
                     }

                     set.add(name);
                  } else if (mc.f_28396371.m_22973163(player) < d) {
                     if (!this.alertedPlayers.contains(name)) {
                        ChatUtil.sendChat("§cALERT: Player " + name + " is nearby!");
                        this.alertedPlayers.add(name);
                     }

                     set.add(name);
                  }
               }
            }
         }

         for (C_97147141 networkPlayerInfo : mc.m_55181026().m_14477822()) {
            String name2 = networkPlayerInfo.m_15269411().getName();
            if (!name2.equals(mc.f_69329575.m_46001946())) {
               Double d2 = (Double)this.alertMap.get(name2);
               if (d2 != null && !(d2 >= 0.0)) {
                  if (!this.alertedPlayers.contains(name2)) {
                     ChatUtil.sendChat("§cALERT: Player " + name2 + " is nearby!");
                     this.alertedPlayers.add(name2);
                  }

                  set.add(name2);
               }
            }
         }

         this.alertedPlayers.removeIf(obj -> {
            boolean flag = set.contains(obj);
            if (!flag) {
               ChatUtil.sendChat("§aAll-clear: " + obj + " is no longer nearby");
            }

            return !flag;
         });
      }
   }

   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (Alerts players nearby)");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length < 2) {
         this.sendUsageMessage();
      } else if (args[1].equalsIgnoreCase("add")) {
         if (args.length == 3) {
            this.addAlert(args[2], -1.0);
            ChatUtil.sendChat("Added " + args[2] + " successfully");
         } else if (args.length == 4) {
            double d2 = -1.0;

            try {
               d2 = Double.parseDouble(args[3]);
            } catch (Exception e) {
            }

            this.addAlert(args[2], d2);
            ChatUtil.sendChat("Added " + args[2] + " successfully");
         } else {
            this.sendAddUsageMessage();
         }
      } else if (args[1].equalsIgnoreCase("remove")) {
         if (args.length != 3) {
            this.sendRemoveUsageMessage();
            return;
         }

         if ((Double)this.alertMap.get(args[2]) == null) {
            ChatUtil.sendChat("Unable to find: " + args[2]);
            return;
         }

         ChatUtil.sendChat("Removed " + args[2] + " successfully");
         this.removeAlert(args[2]);
      } else if (args[1].equalsIgnoreCase("clear")) {
         if (args.length != 2) {
            this.sendUsageMessage();
            return;
         }

         ChatUtil.sendChat("Cleared " + this.alertMap.size() + " alerts");
         this.clearAlerts();
      } else if (args[1].equalsIgnoreCase("list")) {
         if (args.length != 2) {
            this.sendUsageMessage();
            return;
         }

         if (this.alertMap.isEmpty()) {
            ChatUtil.sendChat("No names to alert found");
            return;
         }

         ChatUtil.sendChat("Alerting names: ");

         for (String str6 : this.alertMap.keySet()) {
            Double d4 = (Double)this.alertMap.get(str6);
            ChatUtil.sendChat(str6 + (d4 > 0.0 ? "; " + NumberFormatUtil.formatDecimal(d4, 1) : ""));
         }
      } else {
         this.sendUsageMessage();
      }
   }

   public void sendAddUsageMessage() {
      this.sendChat("§7" + this.getCommand() + " [§cadd§7] [§2Name§7] ([§2Distance§7])");
   }

   private void addAlert(String str, double d) {
      if (!this.alertMap.containsKey(str)) {
         this.alertMap.put(str, d);
         this.alertNames.add(str);
         DoubleListSetting alertDistances2 = this.alertDistances;
         Double d2 = d;
         alertDistances2.add(d2);
      }
   }
}
