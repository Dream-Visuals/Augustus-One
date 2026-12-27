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
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.Action;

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
         LiteralText chatComponentText = new LiteralText("Click to return to the help menu");
         chatComponentText.getStyle().setClickEvent(new ClickEvent(Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + str));
         this.logDirect(new Text[]{chatComponentText});
      } else {
         Paginator.paginate3(
            argConsumer,
            new Paginator(
               (List)this.baritone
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
               LiteralText chatComponentText2 = new LiteralText(" - " + var1c.getShortDesc());
               chatComponentText2.getStyle().setColor(Formatting.DARK_GRAY);
               LiteralText chatComponentText3 = new LiteralText(str3);
               chatComponentText3.getStyle().setColor(Formatting.WHITE);
               LiteralText chatComponentText4 = new LiteralText("");
               chatComponentText4.getStyle().setColor(Formatting.GRAY);
               chatComponentText4.append(chatComponentText3);
               chatComponentText4.append("\n" + var1c.getShortDesc());
               chatComponentText4.append("\n\nClick to view full help");
               String str5 = IBaritoneChatControl.FORCE_COMMAND_PREFIX + String.format("%s %s", str, var1c.getNames().get(0));
               LiteralText chatComponentText5 = new LiteralText(str4);
               chatComponentText5.getStyle().setColor(Formatting.GRAY);
               chatComponentText5.append(chatComponentText2);
               chatComponentText5.getStyle()
                  .setHoverEvent(new HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, chatComponentText4))
                  .setClickEvent(new ClickEvent(Action.RUN_COMMAND, str5));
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
