package net.augustus.commands.impl;

import net.augustus.commands.Command;

public class VClipCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (clip up and down through walls)");
   }

   public VClipCommand() {
      super("vclip");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length == 2) {
         double d = Double.parseDouble(args[1]);
         if (mc.world != null && mc.player != null) {
            mc.player.setPosition(mc.player.x, mc.player.y + d, mc.player.z);
         }

         this.sendChat("vclipped");
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Distance§7]");
      }
   }
}
