package net.augustus.commands.impl;

import net.augustus.commands.Command;
import net.minecraft.client.gui.screen.Screen;

public class IgnCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + " §7(Copies in-game name to clipboard)");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (mc.player != null) {
         String name = mc.player.getName();
         Screen.setClipboard(name);
         this.sendChat("Your name: §c" + name);
      }
   }

   public IgnCommand() {
      super("ign");
   }
}
