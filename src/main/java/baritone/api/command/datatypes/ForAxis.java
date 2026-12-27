package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.math.Direction.Axis;

public enum ForAxis implements IDatatypeFor {
   INSTANCE;

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(Axis.values()).map(Axis::getSerializedName).map(String::toLowerCase))
         .filterPrefix(datatypeContext.getConsumer().getString())
         .getStream();
   }

   public Axis get2(IDatatypeContext datatypeContext) throws CommandException {
      return Axis.valueOf(datatypeContext.getConsumer().getString().toUpperCase(Locale.US));
   }
}
