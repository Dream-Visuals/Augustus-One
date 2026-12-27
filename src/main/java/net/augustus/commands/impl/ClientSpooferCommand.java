package net.augustus.commands.impl;

import net.augustus.ClientManagers;
import net.augustus.commands.Command;

public class ClientSpooferCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (set a custom string for clientspoofing)");
   }

   public ClientSpooferCommand() {
      super("clientSpoofer");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length > 1) {
         ClientManagers.moduleManager.clientSpoofer.customSpoofString.setValue(rawMessage.substring(this.getCommand().length() + 1));
         this.sendChat("Set spoofer string to: §c§l\"" + ClientManagers.moduleManager.clientSpoofer.customSpoofString.getValue() + "\"");
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Custom string§7]");
      }
   }
}
