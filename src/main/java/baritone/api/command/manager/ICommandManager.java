package baritone.api.command.manager;

import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import baritone.api.command.registry.Registry;
import java.util.stream.Stream;
import net.minecraft.util.Pair;

public interface ICommandManager {
   ICommand getCommand(String var1);

   IBaritone getBaritone();

   Registry getRegistry();

   Stream tabComplete2(String var1);

   boolean execute(String var1);

   boolean execute2(Pair var1);

   Stream tabComplete(Pair var1);
}
