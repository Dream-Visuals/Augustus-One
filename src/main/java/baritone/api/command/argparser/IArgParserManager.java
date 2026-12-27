package baritone.api.command.argparser;

import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.registry.Registry;

public interface IArgParserManager {
   Object parseStateless(Class var1, ICommandArgument var2) throws CommandInvalidTypeException;

   Registry getRegistry();

   IStatelessArgParser getParserStateless(Class var1);

   IStatedArgParser getParserStated(Class var1, Class var2);

   Object parseStated(Class var1, Class var2, ICommandArgument var3, Object var4) throws CommandInvalidTypeException;
}
