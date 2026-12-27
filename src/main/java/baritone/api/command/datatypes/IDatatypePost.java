package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;

public interface IDatatypePost extends IDatatype {
   Object apply(IDatatypeContext var1, Object var2) throws CommandException;
}
