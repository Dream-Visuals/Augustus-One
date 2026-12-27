package net.augustus.commands.impl;

import net.augustus.commands.Command;
import net.minecraft.unmapped.C_85740840;

public class IgnCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + " §7(Copies in-game name to clipboard)");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (mc.f_28396371 != null) {
         String name = mc.f_28396371.m_98997855();
         C_85740840.m_80874759(name);
         this.sendChat("Your name: §c" + name);
      }
   }

   public IgnCommand() {
      super("ign");
   }
}
