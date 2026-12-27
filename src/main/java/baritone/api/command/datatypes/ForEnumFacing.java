package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.math.Direction;

public enum ForEnumFacing implements IDatatypeFor {
   INSTANCE;

   public Direction get2(IDatatypeContext datatypeContext) throws CommandException {
      return Direction.valueOf(datatypeContext.getConsumer().getString().toUpperCase(Locale.US));
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(Direction.values()).map(Direction::getSerializedName).map(String::toLowerCase))
         .filterPrefix(datatypeContext.getConsumer().getString())
         .getStream();
   }

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }
}
