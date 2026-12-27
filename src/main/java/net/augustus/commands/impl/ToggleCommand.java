package net.augustus.commands.impl;

import net.augustus.Augustus;
import net.augustus.commands.Command;
import net.augustus.modules.Module;

public class ToggleCommand extends Command {
   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (Toggles a module)");
   }

   public ToggleCommand() {
      super("t");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length > 1) {
         for (Module module : (Iterable<Module>)(Iterable)Augustus.getInstance().getModuleManager().getModules()) {
            if (args[1].equalsIgnoreCase(module.getName()) && !module.isHiddenInGui()) {
               module.toggle();
               StringBuilder sb2 = new StringBuilder().append("§c").append(module.getName()).append(" §7toggled ");
               String str2;
               if (module.isToggled()) {
                  str2 = "§2on";
               } else {
                  str2 = "§4off";
               }

               this.sendChat(sb2.append(str2).toString());
               return;
            }
         }
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Module§7]");
      }
   }
}
