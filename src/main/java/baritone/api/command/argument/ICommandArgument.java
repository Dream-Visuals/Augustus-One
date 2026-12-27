package baritone.api.command.argument;

import baritone.api.command.exception.CommandInvalidTypeException;

public interface ICommandArgument {
   boolean is(Class var1);

   int getIndex();

   String getValue();

   String getRawRest();

   Object getAs(Class var1) throws CommandInvalidTypeException;

   Object getAs(Class var1, Class var2, Object var3) throws CommandInvalidTypeException;

   boolean is(Class var1, Class var2, Object var3);

   Enum getEnum(Class var1) throws CommandInvalidTypeException;
}
