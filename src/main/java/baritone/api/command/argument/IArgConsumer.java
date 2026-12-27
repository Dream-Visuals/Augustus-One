package baritone.api.command.argument;

import baritone.api.command.datatypes.IDatatype;
import baritone.api.command.datatypes.IDatatypeFor;
import baritone.api.command.datatypes.IDatatypePost;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.exception.CommandNotEnoughArgumentsException;
import baritone.api.command.exception.CommandTooManyArgumentsException;
import java.util.Deque;
import java.util.LinkedList;
import java.util.stream.Stream;

public interface IArgConsumer {
   LinkedList getArgs();

   Object peekDatatypeOrNull2(IDatatypePost var1);

   Object peekAsOrNull(Class var1, int var2) throws CommandNotEnoughArgumentsException;

   void requireMin(int var1) throws CommandNotEnoughArgumentsException;

   Object peekAsOrNull(Class var1) throws CommandNotEnoughArgumentsException;

   ICommandArgument peek(int var1) throws CommandNotEnoughArgumentsException;

   Object getDatatypeFor(IDatatypeFor var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   boolean hasAny();

   String peekString() throws CommandNotEnoughArgumentsException;

   Enum peekEnumOrNull(Class var1) throws CommandNotEnoughArgumentsException;

   boolean hasExactly(int var1);

   Object peekDatatypeForOrDefault(Class var1, Object var2);

   Object peekDatatypePostOrDefault(IDatatypePost var1, Object var2, Object var3);

   String consumedString();

   boolean is(Class var1, int var2) throws CommandNotEnoughArgumentsException;

   Object getDatatypePost(IDatatypePost var1, Object var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   boolean is(Class var1) throws CommandNotEnoughArgumentsException;

   Object peekDatatypePostOrNull(IDatatypePost var1, Object var2);

   Enum getEnum(Class var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   ICommandArgument consumed();

   boolean hasConsumed();

   Object getAs(Class var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   Object peekDatatypeForOrNull(Class var1);

   boolean hasAtMost(int var1);

   String rawRest();

   boolean hasExactlyOne();

   Object peekDatatype2(IDatatypeFor var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   Object peekDatatypeOrNull(IDatatypeFor var1);

   Object getAsOrDefault(Class var1, Object var2) throws CommandNotEnoughArgumentsException;

   boolean hasAtMostOne();

   Enum peekEnum(Class var1, int var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   ICommandArgument get() throws CommandNotEnoughArgumentsException;

   Stream tabCompleteDatatype(IDatatype var1);

   Object getDatatypeForOrNull(IDatatypeFor var1);

   Object getDatatypePostOrNull(IDatatypePost var1, Object var2);

   void requireExactly(int var1) throws CommandException;

   Object peekDatatypePost(IDatatypePost var1, Object var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   void requireMax(int var1) throws CommandTooManyArgumentsException;

   Enum peekEnum(Class var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   ICommandArgument peek() throws CommandNotEnoughArgumentsException;

   Object peekAsOrDefault(Class var1, Object var2) throws CommandNotEnoughArgumentsException;

   Enum getEnumOrDefault(Class var1, Enum var2) throws CommandNotEnoughArgumentsException;

   String getString() throws CommandNotEnoughArgumentsException;

   Object peekDatatypeFor(Class var1);

   String peekString(int var1) throws CommandNotEnoughArgumentsException;

   Object peekAs(Class var1, int var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   Object peekDatatype(IDatatypePost var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   Enum peekEnumOrNull(Class var1, int var2) throws CommandNotEnoughArgumentsException;

   Object peekAsOrDefault(Class var1, Object var2, int var3) throws CommandNotEnoughArgumentsException;

   Enum getEnumOrNull(Class var1) throws CommandNotEnoughArgumentsException;

   IArgConsumer copy();

   boolean has(int var1);

   Object getDatatypePostOrDefault(IDatatypePost var1, Object var2, Object var3);

   Object getDatatypeForOrDefault(IDatatypeFor var1, Object var2);

   Object peekDatatype(IDatatypePost var1, Object var2) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;

   Deque getConsumed();

   Object getAsOrNull(Class var1) throws CommandNotEnoughArgumentsException;

   Object peekAs(Class var1) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException;
}
