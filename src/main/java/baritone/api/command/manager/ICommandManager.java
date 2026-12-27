package baritone.api.command.manager;

import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import baritone.api.command.registry.Registry;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_22977370;

public interface ICommandManager {
   ICommand getCommand(String str);

   IBaritone getBaritone();

   Registry<ICommand> getRegistry();

   Stream tabComplete2(String str);

   boolean execute(String str);

   boolean execute2(C_22977370 value);

   Stream tabComplete(C_22977370 value);
}
