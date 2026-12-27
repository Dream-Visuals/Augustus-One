package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.Team;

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

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (this.matchesTeamCheck(entity)) {
            this.teammates.add((PlayerEntity)entity);
         }
      }
   }

   private boolean matchesTeamCheck(Entity entity) {
      if (entity instanceof LivingEntity && entity instanceof PlayerEntity) {
         Team playersTeam = mc.world.getScoreboard().getTeamOfMember(entity.getName());
         Team playersTeam2 = mc.world.getScoreboard().getTeamOfMember(mc.player.getName());
         if (playersTeam != null && playersTeam2 != null) {
            if (playersTeam.getPrefix().equals(playersTeam2.getPrefix()) && this.modes.getSelectedValue().equals("Color")) {
               return true;
            }

            if (playersTeam.getDisplayName().equals(playersTeam2.getDisplayName()) && this.modes.getSelectedValue().equals("Name")) {
               return true;
            }

            this.hasMultipleTeams = true;
         }

         if (this.modes.getSelectedValue().equals("Clan") && entity.getDisplayName() != null) {
            String formattedText = entity.getDisplayName().getFormattedString();
            if (formattedText != null) {
               String[] parts = formattedText.split("§7 \\[§e");
               if (parts.length > 1) {
                  String str = parts[1];
                  if (this.localClanTag.equals("")) {
                     if (mc.player.getDisplayName() == null || mc.player.getDisplayName().getFormattedString() == null) {
                        this.localClanTag = "IAmInNoClanBastard";
                        return false;
                     }

                     String[] strings2 = mc.player.getDisplayName().getFormattedString().split("§7 \\[§e");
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

   public boolean isTeammate(Entity entity) {
      return (this.hasMultipleTeams || !this.autoTeams.getValue()) && this.isToggled() && entity instanceof PlayerEntity && !this.getTeammates().isEmpty()
         ? this.getTeammates().contains(entity)
         : false;
   }

   public boolean isTeammateName(String str) {
      if ((this.hasMultipleTeams || !this.autoTeams.getValue()) && this.isToggled() && !this.getTeammates().isEmpty()) {
         for (PlayerEntity player : (Iterable<PlayerEntity>)(Iterable)this.getTeammates()) {
            if (player.getName().equals(str)) {
               return true;
            }
         }
      }

      return false;
   }

   public ArrayList getTeammates() {
      return this.teammates;
   }
}
