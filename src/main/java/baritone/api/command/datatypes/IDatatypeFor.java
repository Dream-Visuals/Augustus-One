package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;

public interface IDatatypeFor extends IDatatype {
   Object get(IDatatypeContext var1) throws CommandException;
}
