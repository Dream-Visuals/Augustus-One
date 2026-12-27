package wdl;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import wdl.api.ISpecialEntityHandler;
import wdl.api.IWDLModDescripted;

public class HologramHandler implements IWDLModDescripted, ISpecialEntityHandler {
   @Override
   public String getEnvironmentErrorMessage(String str) {
      return null;
   }

   @Override
   public String getMainAuthor() {
      return "Pokechu22";
   }

   @Override
   public int getSpecialEntityTrackDistance(String str) {
      return -1;
   }

   @Override
   public Multimap getSpecialEntities() {
      HashMultimap hashMultimap = HashMultimap.create();
      hashMultimap.put("ArmorStand", "Hologram");
      return hashMultimap;
   }

   @Override
   public String getURL() {
      return null;
   }

   @Override
   public String getDescription() {
      return "Provides basic support for disabling holograms.";
   }

   @Override
   public String[] getAuthors() {
      return null;
   }

   @Override
   public String getSpecialEntityName(C_42232651 entity) {
      return entity instanceof C_32974152 && entity.m_69151229() && entity.m_48744697() ? "Hologram" : null;
   }

   @Override
   public boolean isValidEnvironment(String str) {
      return true;
   }

   @Override
   public String getDisplayName() {
      return "Hologram support";
   }

   @Override
   public String getSpecialEntityCategory(String str) {
      return str.equals("Hologram") ? "Other" : null;
   }
}
