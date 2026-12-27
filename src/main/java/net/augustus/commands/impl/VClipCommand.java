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
         if (mc.f_26407825 != null && mc.f_28396371 != null) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + d, mc.f_28396371.f_97691941);
         }

         this.sendChat("vclipped");
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Distance§7]");
      }
   }
}
