package net.augustus.commands.impl;

import net.augustus.commands.Command;
import net.augustus.utils.MoveUtil;

public class HClipCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (clip forwards and sidewards through walls)");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length == 3) {
         double d = Double.parseDouble(args[1]);
         double d2 = Double.parseDouble(args[2]);
         if (mc.f_26407825 != null && mc.f_28396371 != null) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675 + d, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941 + d2);
         }

         this.sendChat("hclipped");
      } else if (args.length == 2) {
         double d3 = Double.parseDouble(args[1]);
         double d4 = Math.toRadians(MoveUtil.getDirectionDegrees(false));
         double d5 = -(Math.sin(d4) * d3);
         double d6 = Math.cos(d4) * d3;
         if (mc.f_26407825 != null && mc.f_28396371 != null) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675 + d5, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941 + d6);
         }
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2DistanceX§7] [§2DistanceZ§7] or");
         this.sendChat("§7" + this.getCommand() + " [§2DistanceXZ§7]");
      }
   }

   public HClipCommand() {
      super("hclip");
   }
}
