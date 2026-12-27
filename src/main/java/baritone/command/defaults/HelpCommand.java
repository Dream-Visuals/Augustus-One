package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.ICommand;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandNotFoundException;
import baritone.api.command.helpers.Paginator;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;

public class HelpCommand extends Command {
   @Override
   public void execute(String str, IArgConsumer argConsumer) throws CommandException {
      argConsumer.requireMax(1);
      if (argConsumer.hasAny() && !argConsumer.is(Integer.class)) {
         String str2 = argConsumer.getString().toLowerCase();
         ICommand command = this.baritone.getCommandManager().getCommand(str2);
         if (command == null) {
            throw new CommandNotFoundException(str2);
         }

         this.logDirect2(String.format("%s - %s", String.join(" / ", command.getNames()), command.getShortDesc()));
         this.logDirect2("");
         command.getLongDesc().forEach(obj -> this.logDirect2((String)obj));
         this.logDirect2("");
         C_69136080 chatComponentText = new C_69136080("Click to return to the help menu");
         chatComponentText.m_07293437().m_77998104(new C_63482794(C_03200280.f_01872002, IBaritoneChatControl.FORCE_COMMAND_PREFIX + str));
         this.logDirect(new C_95231345[]{chatComponentText});
      } else {
         Paginator.paginate3(
            argConsumer,
            new Paginator(
               this.baritone
                  .getCommandManager()
                  .getRegistry()
                  .descendingStream()
                  .filter(obj2 -> !((ICommand)obj2).hiddenFromHelp())
                  .collect(Collectors.toList())
            ),
            () -> this.logDirect2("All Baritone commands (clickable):"),
            obj3 -> {
               ICommand var1c = (ICommand)obj3;
               String str3 = String.join("/", var1c.getNames());
               String str4 = (String)var1c.getNames().get(0);
               C_69136080 chatComponentText2 = new C_69136080(" - " + var1c.getShortDesc());
               chatComponentText2.m_07293437().m_28212849(C_49122968.f_66329312);
               C_69136080 chatComponentText3 = new C_69136080(str3);
               chatComponentText3.m_07293437().m_28212849(C_49122968.f_39651411);
               C_69136080 chatComponentText4 = new C_69136080("");
               chatComponentText4.m_07293437().m_28212849(C_49122968.f_63112394);
               chatComponentText4.m_17670681(chatComponentText3);
               chatComponentText4.m_37287536("\n" + var1c.getShortDesc());
               chatComponentText4.m_37287536("\n\nClick to view full help");
               String str5 = IBaritoneChatControl.FORCE_COMMAND_PREFIX + String.format("%s %s", str, var1c.getNames().get(0));
               C_69136080 chatComponentText5 = new C_69136080(str4);
               chatComponentText5.m_07293437().m_28212849(C_49122968.f_63112394);
               chatComponentText5.m_17670681(chatComponentText2);
               chatComponentText5.m_07293437()
                  .m_34059425(new C_47749898(C_56863378.f_02587035, chatComponentText4))
                  .m_77998104(new C_63482794(C_03200280.f_01872002, str5));
               return chatComponentText5;
            },
            IBaritoneChatControl.FORCE_COMMAND_PREFIX + str
         );
      }
   }

   @Override
   public List getLongDesc() {
      return Arrays.asList(
         "Using this command, you can view detailed help information on how to use certain commands of Baritone.",
         "",
         "Usage:",
         "> help - Lists all commands and their short descriptions.",
         "> help <command> - Displays help information on a specific command."
      );
   }

   public HelpCommand(IBaritone baritone2) {
      super(baritone2, new String[]{"help", "?"});
   }

   @Override
   public String getShortDesc() {
      return "View all commands or help on specific ones";
   }

   @Override
   public Stream tabComplete(String str, IArgConsumer argConsumer) throws CommandException {
      return argConsumer.hasExactlyOne()
         ? new TabCompleteHelper().addCommands(this.baritone.getCommandManager()).filterPrefix(argConsumer.getString()).getStream()
         : Stream.empty();
   }
}
