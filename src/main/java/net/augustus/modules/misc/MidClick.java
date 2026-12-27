package net.augustus.modules.misc;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.ActionSetting;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringSetSetting;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class MidClick extends Module implements ClickListener, TickListener {
   public HashSet friends = new HashSet();
   private final HashSet<String> partyFriends = new HashSet();
   private final DoubleValue midClickDistance;
   private final BooleanValue ignoreWalls;
   public final BooleanValue autoUnfriend;
   private final BooleanValue partyFriend;
   private final BooleanValue partyFriendGomme;
   public final BooleanValue reverse;
   public final BooleanValue simple;
   private final ActionSetting deleteAllFriends;
   private final StringSetSetting savedFriendsSetting;
   public final Set<String> savedFriendsCache = new HashSet();
   public boolean autoUnfriendTriggered = false;
   public boolean friendsLoaded = false;

   public MidClick() {
      super("MidClick", "Mittelklick", new Color(76, 78, 76), Categorys.MISC);
      this.midClickDistance = (DoubleValue)new DoubleValue(this, "MidClickDistance", 4.5, 3.0, 10.0, 2).markVisualOnly();
      this.ignoreWalls = new BooleanValue(this, "IgnoreWalls", true);
      this.autoUnfriend = (BooleanValue)new BooleanValue(this, "AutoUnfriend", true).markVisualOnly();
      this.partyFriend = (BooleanValue)new BooleanValue(this, "PartyFriend", true).markVisualOnly();
      this.partyFriendGomme = (BooleanValue)((BooleanValue)new BooleanValue(this, "PartyFriendGomme", true).withVisibility(this.partyFriend::getValue))
         .markVisualOnly();
      this.reverse = (BooleanValue)new BooleanValue(this, "Reverse", false).markVisualOnly();
      this.simple = (BooleanValue)new BooleanValue(this, "Simple", false).markVisualOnly();
      this.deleteAllFriends = (ActionSetting)new ActionSetting(this, "DeleteAllFriends", this::clearAllFriends).markVisualOnly();
      this.savedFriendsSetting = (StringSetSetting)((StringSetSetting)new StringSetSetting(this, "Friends").withChangeListener(this::reloadFriendsFromSetting))
         .markVisualOnly();
   }

   @Override
   public void onEnable() {
      this.partyFriends.clear();
      this.reloadFriendsFromSetting();
   }

   @Override
   public void onDisable() {
      this.partyFriends.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
   }

   public void clearAllFriends() {
      this.friends.clear();
      this.savedFriendsSetting.clear();
      this.savedFriendsCache.clear();
   }

   public boolean isFriend(C_42232651 entity) {
      return this.isFriend(entity.m_98997855());
   }

   public boolean isFriend(String name, boolean ignoreOnline) {
      return this.isToggled() ? this.reverse.getValue() != this.friends.contains(name) : false;
   }

   public boolean isFriend(String name) {
      return this.isFriend(name, false);
   }

   @Override
   public void onTick() {
      if (!this.friendsLoaded) {
         this.friends.addAll(this.savedFriendsSetting.getSet());
         this.savedFriendsCache.clear();
         this.savedFriendsCache.addAll(this.savedFriendsSetting.getSet());
         this.friendsLoaded = true;
      }

      if (this.partyFriend.getValue()) {
         for (C_97147141 info : mc.f_28396371.f_92520382.m_14477822()) {
            String playerName = info.m_15269411().getName();
            if (!playerName.equals(mc.f_28396371.m_37763343().getName())) {
               String display = info.m_93267006() != null ? info.m_93267006().m_30058393() : C_97595263.m_12027240(info.m_04726704(), playerName);
               if (this.partyFriendGomme.getValue() ? display.contains("§5Party§7") : display.contains("Party") || display.contains("party")) {
                  if (!this.partyFriends.contains(playerName)) {
                     this.friends.add(playerName);
                     this.partyFriends.add(playerName);
                  }
               } else if (this.partyFriends.contains(playerName)) {
                  this.partyFriends.remove(playerName);
                  this.friends.remove(playerName);
               }
            }
         }
      } else {
         for (String name : this.partyFriends) {
            this.friends.remove(name);
         }

         this.partyFriends.clear();
      }

      this.updateAutoUnfriendState();
   }

   private void updateAutoUnfriendState() {
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         boolean active = this.isToggled() && this.autoUnfriend.getValue();
         if (!active) {
            this.autoUnfriendTriggered = false;
         } else {
            boolean hasNonFriendOpponent = false;
            C_88014908 sendQueue = mc.f_28396371.f_92520382;

            for (C_97147141 info : sendQueue.m_14477822()) {
               String playerName = info.m_15269411().getName();
               if (!mc.f_28396371.m_98997855().equals(playerName)
                  && !this.friends.contains(playerName)
                  && (!ClientManagers.moduleManager.teams.isToggled() || !ClientManagers.moduleManager.teams.isTeammateName(playerName))) {
                  hasNonFriendOpponent = true;
                  break;
               }
            }

            this.autoUnfriendTriggered = !hasNonFriendOpponent;
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_58088711.f_77334082.getPressTime() > 0) {
         C_24654288 hit = RayTraceUtil.rayTrace(
            1.0F,
            ClientManagers.rotationController.getPreviousRotation().yaw,
            ClientManagers.rotationController.getPreviousRotation().pitch,
            this.midClickDistance.getValue(),
            this.midClickDistance.getValue(),
            0.0,
            this.ignoreWalls.getValue()
         );
         if (hit != null && hit.f_92820457 == C_25850426.f_19478796 && hit.f_38514196 instanceof C_40996800) {
            String playerName = hit.f_38514196.m_98997855();
            if (this.friends.contains(playerName)) {
               this.friends.remove(playerName);
               this.removeSavedFriend(playerName);
            } else {
               if (KeyboardInputUtil.isKeyDown(mc.f_58088711.f_89071996.m_31350030())) {
                  this.saveFriend(playerName);
               }

               this.friends.add(playerName);
            }
         }
      }
   }

   public void saveFriend(String name) {
      this.savedFriendsSetting.updateDisplayName(name);
      this.savedFriendsCache.add(name);
   }

   public void removeSavedFriend(String name) {
      this.savedFriendsSetting.remove(name);
      this.savedFriendsCache.remove(name);
   }

   private void reloadFriendsFromSetting() {
      for (String name : this.savedFriendsCache) {
         this.friends.remove(name);
      }

      this.friendsLoaded = false;
   }
}
