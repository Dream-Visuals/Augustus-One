package net.augustus.commands.impl;

import net.augustus.Augustus;
import net.augustus.commands.Command;
import net.minecraft.unmapped.C_69136080;

public class HelpCommand extends Command {
   public HelpCommand() {
      super("help");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      String str2 = "§6[§9" + Augustus.getInstance().getName() + "§6] ";
      mc.ingameGUI.m_20387035().m_01836522(new C_69136080("\n\n" + str2 + "§7Help commands:"));

      for (Command command2 : Augustus.getInstance().getCommandManager().getCommands()) {
         command2.helpMessage();
      }
   }

   @Override
   public void helpMessage() {
   }
}
