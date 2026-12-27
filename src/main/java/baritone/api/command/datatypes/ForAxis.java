package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_28786548.C_08529626;

public enum ForAxis implements IDatatypeFor {
   INSTANCE;

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(C_08529626.values()).<String>map(C_08529626::m_50212521).map(str -> str.toLowerCase()))
         .filterPrefix(datatypeContext.getConsumer().getString())
         .getStream();
   }

   public C_08529626 get2(IDatatypeContext datatypeContext) throws CommandException {
      return C_08529626.valueOf(datatypeContext.getConsumer().getString().toUpperCase(Locale.US));
   }
}
