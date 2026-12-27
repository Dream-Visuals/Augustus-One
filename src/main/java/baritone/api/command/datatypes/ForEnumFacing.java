package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_28786548;

public enum ForEnumFacing implements IDatatypeFor {
   INSTANCE;

   public C_28786548 get2(IDatatypeContext datatypeContext) throws CommandException {
      return C_28786548.valueOf(datatypeContext.getConsumer().getString().toUpperCase(Locale.US));
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(Stream.of(C_28786548.values()).<String>map(C_28786548::m_50212521).map(str -> str.toLowerCase()))
         .filterPrefix(datatypeContext.getConsumer().getString())
         .getStream();
   }

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }
}
