package baritone.api.command.argparser;

import baritone.api.command.argument.ICommandArgument;

public interface IStatedArgParser extends IArgParser {
   Class getStateType();

   Object parseArg(ICommandArgument var1, Object var2) throws Exception;
}
