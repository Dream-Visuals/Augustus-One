package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_97595263;

public class Teams extends Module implements TickListener {
   private final StringValue modes = (StringValue)new StringValue(this, "Modes", "Color", new String[]{"Name", "Color", "Clan"}).markVisualOnly();
   private final BooleanValue autoTeams = (BooleanValue)new BooleanValue(this, "AutoTeams", false).markVisualOnly();
   private final ArrayList teammates = new ArrayList();
   private boolean hasMultipleTeams = false;
   private String localClanTag = "";

   public Teams() {
      super("Teams", "Verbündete", Color.red, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      this.hasMultipleTeams = false;
      this.localClanTag = "";
   }

   @Override
   public void onDisable() {
      this.teammates.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.teammates.clear();
      this.hasMultipleTeams = false;

      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (this.matchesTeamCheck(entity)) {
            this.teammates.add((C_40996800)entity);
         }
      }
   }

   private boolean matchesTeamCheck(C_42232651 entity) {
      if (entity instanceof C_74425583 && entity instanceof C_40996800) {
         C_97595263 playersTeam = mc.f_26407825.m_63054104().m_42132668(entity.m_98997855());
         C_97595263 playersTeam2 = mc.f_26407825.m_63054104().m_42132668(mc.f_28396371.m_98997855());
         if (playersTeam != null && playersTeam2 != null) {
            if (playersTeam.m_92719207().equals(playersTeam2.m_92719207()) && this.modes.getSelectedValue().equals("Color")) {
               return true;
            }

            if (playersTeam.m_68253775().equals(playersTeam2.m_68253775()) && this.modes.getSelectedValue().equals("Name")) {
               return true;
            }

            this.hasMultipleTeams = true;
         }

         if (this.modes.getSelectedValue().equals("Clan") && entity.m_33641726() != null) {
            String formattedText = entity.m_33641726().m_42269114();
            if (formattedText != null) {
               String[] parts = formattedText.split("§7 \\[§e");
               if (parts.length > 1) {
                  String str = parts[1];
                  if (this.localClanTag.equals("")) {
                     if (mc.f_28396371.m_33641726() == null || mc.f_28396371.m_33641726().m_42269114() == null) {
                        this.localClanTag = "IAmInNoClanBastard";
                        return false;
                     }

                     String[] strings2 = mc.f_28396371.m_33641726().m_42269114().split("§7 \\[§e");
                     if (strings2.length > 1) {
                        this.localClanTag = strings2[1];
                     } else {
                        this.localClanTag = "IAmInNoClanBastard";
                     }
                  }

                  if (str.equals(this.localClanTag)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean isTeammate(C_42232651 entity) {
      return (this.hasMultipleTeams || !this.autoTeams.getValue()) && this.isToggled() && entity instanceof C_40996800 && !this.getTeammates().isEmpty()
         ? this.getTeammates().contains(entity)
         : false;
   }

   public boolean isTeammateName(String str) {
      if ((this.hasMultipleTeams || !this.autoTeams.getValue()) && this.isToggled() && !this.getTeammates().isEmpty()) {
         for (C_40996800 player : this.getTeammates()) {
            if (player.m_98997855().equals(str)) {
               return true;
            }
         }
      }

      return false;
   }

   public ArrayList<C_40996800> getTeammates() {
      return this.teammates;
   }
}
