package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_40996800;

public enum NearbyPlayer implements IDatatypeFor {
   INSTANCE;

   public C_40996800 get2(IDatatypeContext datatypeContext) throws CommandException {
      String string = datatypeContext.getConsumer().getString();
      return getPlayers(datatypeContext).stream().filter(obj -> obj.m_98997855().equalsIgnoreCase(string)).findFirst().orElse(null);
   }

   private static List<C_40996800> getPlayers(IDatatypeContext datatypeContext) {
      return datatypeContext.getBaritone().getPlayerContext().world().f_51003174;
   }

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(getPlayers(datatypeContext).stream().map(obj -> ((C_40996800)obj).m_98997855()))
         .filterPrefix(datatypeContext.getConsumer().getString())
         .sortAlphabetically()
         .getStream();
   }
}
