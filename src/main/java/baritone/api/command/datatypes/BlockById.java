package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

public enum BlockById implements IDatatypeFor {
   INSTANCE;

   private static Pattern PATTERN = Pattern.compile("(?:[a-z0-9_.-]+:)?[a-z0-9/_.-]*");

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      String string = datatypeContext.getConsumer().getString();
      return !PATTERN.matcher(string).matches()
         ? Stream.empty()
         : new TabCompleteHelper()
            .append(C_81592558.f_83036452.m_71903807().stream().map(Object::toString))
            .filterPrefixNamespaced(string)
            .sortAlphabetically()
            .getStream();
   }

   public C_81592558 get2(IDatatypeContext datatypeContext) throws CommandException {
      C_22168528 location = new C_22168528(datatypeContext.getConsumer().getString());
      C_81592558 block;
      if ((block = (C_81592558)C_81592558.f_83036452.m_65457132(location)) == C_53524147.f_11276734) {
         throw new IllegalArgumentException("no block found by that id");
      } else {
         return block;
      }
   }
}
