package wdl;

import net.minecraft.unmapped.C_42232651;
import wdl.api.IEntityEditor;
import wdl.api.IWDLModDescripted;

public class EntityRealigner implements IWDLModDescripted, IEntityEditor {
   @Override
   public void editEntity(C_42232651 entity) {
      System.out.println("Realigning " + entity);
      entity.f_78826675 = convertServerPos(entity.f_16319839);
      entity.f_31030949 = convertServerPos(entity.f_59722398);
      entity.f_97691941 = convertServerPos(entity.f_79826809);
      System.out.println("Realigned " + entity);
   }

   private static double convertServerPos(int n) {
      return n / 32.0;
   }

   @Override
   public boolean shouldEdit(C_42232651 entity) {
      return entity.f_16319839 != 0 || entity.f_59722398 != 0 || entity.f_79826809 != 0;
   }

   @Override
   public String getDescription() {
      return "Realigns entities to their serverside position to deal with entities that drift clientside (for example, boats).";
   }

   @Override
   public String[] getAuthors() {
      return null;
   }

   @Override
   public boolean isValidEnvironment(String str) {
      return true;
   }

   @Override
   public String getEnvironmentErrorMessage(String str) {
      return null;
   }

   @Override
   public String getURL() {
      return null;
   }

   @Override
   public String getDisplayName() {
      return "Entity realigner";
   }

   @Override
   public String getMainAuthor() {
      return "Pokechu22";
   }
}
