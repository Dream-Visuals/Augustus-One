package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_72103717;

public enum EntityClassById implements IDatatypeFor {
   INSTANCE;

   @Override
   public Object get(IDatatypeContext datatypeContext) throws CommandException {
      return this.get2(datatypeContext);
   }

   @Override
   public Stream tabComplete(IDatatypeContext datatypeContext) throws CommandException {
      return new TabCompleteHelper()
         .append(C_72103717.m_50514969().stream().map(Object::toString))
         .filterPrefixNamespaced(datatypeContext.getConsumer().getString())
         .sortAlphabetically()
         .getStream();
   }

   public Class get2(IDatatypeContext datatypeContext) throws CommandException {
      C_22168528 location = new C_22168528(datatypeContext.getConsumer().getString());

      Class clazz;
      try {
         clazz = (Class)C_72103717.f_72281505.get(location);
      } catch (NoSuchFieldError e) {
         try {
            Class[] clazzs = new Class[]{C_22168528.class};
            clazz = (Class)C_72103717.class.getMethod("getClass", clazzs).invoke(null, location);
         } catch (Exception e2) {
            throw new RuntimeException("EntityList.REGISTRY does not exist and failed to call the Forge-replacement method", e2);
         }
      }

      if (clazz == null) {
         throw new IllegalArgumentException("no entity found by that id");
      } else {
         return clazz;
      }
   }
}
