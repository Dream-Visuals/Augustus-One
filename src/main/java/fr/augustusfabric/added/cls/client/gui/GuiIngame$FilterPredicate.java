package fr.augustusfabric.added.cls.client.gui;

import com.google.common.base.Predicate;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_97866173;

public class GuiIngame$FilterPredicate implements Predicate {
   public final C_97866173 guiIngame;

   public boolean apply(Object obj) {
      return this.apply((C_25287165)obj);
   }

   public boolean apply(C_25287165 score) {
      return score.m_94164059() != null && !score.m_94164059().startsWith("#");
   }

   public GuiIngame$FilterPredicate(C_97866173 guiIngame2) {
      this.guiIngame = guiIngame2;
   }
}
