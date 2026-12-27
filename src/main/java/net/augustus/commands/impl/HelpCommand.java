package net.augustus.commands.impl;

import net.augustus.Augustus;
import net.augustus.commands.Command;
import net.minecraft.text.LiteralText;

public class HelpCommand extends Command {
   public HelpCommand() {
      super("help");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      String str2 = "§6[§9" + Augustus.getInstance().getName() + "§6] ";
      mc.ingameGUI.getChat().addMessage(new LiteralText("\n\n" + str2 + "§7Help commands:"));

      for (Command command2 : (Iterable<Command>)(Iterable)Augustus.getInstance().getCommandManager().getCommands()) {
         command2.helpMessage();
      }
   }

   @Override
   public void helpMessage() {
   }
}
