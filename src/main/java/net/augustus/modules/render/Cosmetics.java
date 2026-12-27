package net.augustus.modules.render;

import java.awt.Color;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.augustus.cosmetics.CosmeticSettingEntry;
import net.augustus.cosmetics.MoreCosmeticsCore;
import net.augustus.cosmetics.model.CosmeticModel;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TupleTriple;
import net.labymod.ModelData;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class Cosmetics extends Module implements TickListener {
   private final HashMap remotePlayerCosmetics = new HashMap();
   private final java.util.ArrayList localCosmeticEntries = new java.util.ArrayList();
   private final TimeHelper timeHelper = new TimeHelper();
   private boolean pendingSyncOnEnable = false;
   private boolean pendingSyncOnDisable = false;
   private int lastSyncHash;
   public final BooleanValue hideCosmeticsOfOtherUsers;
   public final BooleanValue hintMessageThatRenderingOfCosmeticsCanBeDisabled;

   public Cosmetics() {
      super("Cosmetics", "Kosmetische Gegenstände", new Color(0, 244, 231, 255), Categorys.RENDER);
      MoreCosmeticsCore.getInstance()
         .getModelLoader()
         .getModelsByName()
         .forEach((obj, obj2) -> this.registerLocalCosmeticSetting((String)obj, (CosmeticModel)obj2));
      this.hideCosmeticsOfOtherUsers = new BooleanValue(this, "Hide cosmetics of other users", false);
      this.hintMessageThatRenderingOfCosmeticsCanBeDisabled = (BooleanValue)new BooleanValue(
            this, "Hint message that rendering of cosmetics can be disabled", true
         )
         .withVisibility(() -> this.isCosmeticsHintVisible());
   }

   @Override
   public void onEnable() {
      this.pendingSyncOnEnable = true;
   }

   @Override
   public void onDisable() {
      this.pendingSyncOnDisable = true;
      this.clearLocalPlayerCosmetics();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onLateTick() {
   }

   public void applyPlayerCosmetics(ClientPlayerEntity clientPlayer) {
      if (clientPlayer instanceof LocalClientPlayerEntity) {
         this.applyLocalPlayerCosmetics(clientPlayer);
      }
   }

   public void applyLocalPlayerCosmetics(ClientPlayerEntity clientPlayer) {
      if (this.isToggled()) {
         this.applyCosmeticEntries(this.localCosmeticEntries, clientPlayer);
      }
   }

   public void updateRemotePlayerCosmetics(
      String str, int n, String str2, int n2, Map map, Map map2, Map map3, Map map4, Map map5, Map map6, Map map7, Map map8
   ) {
      TupleTriple tupleTriple = (TupleTriple)this.remotePlayerCosmetics.get(str);
      HashMap map9 = tupleTriple != null ? (HashMap)tupleTriple.getThird() : new HashMap();
      if (tupleTriple == null) {
         this.initRemoteCosmeticEntries(map9);
      }

      AtomicInteger atomicInteger = new AtomicInteger();
      atomicInteger.set(0);
      map9.forEach((k, v) -> applyRemoteCosmeticEntryData(n2, map, map2, map3, map4, map5, map6, map7, map8, atomicInteger, (String)k, (CosmeticSettingEntry)v));
      this.remotePlayerCosmetics.put(str, new TupleTriple(n, str2, map9));
   }

   private void initRemoteCosmeticEntries(HashMap map) {
      MoreCosmeticsCore.getInstance()
         .getModelLoader()
         .getModelsByName()
         .forEach((obj, obj2) -> createRemoteCosmeticEntry(map, (String)obj, (CosmeticModel)obj2));
   }

   public void removeRemotePlayerCosmetics(String str) {
      TupleTriple tupleTriple = (TupleTriple)this.remotePlayerCosmetics.get(str);
      if (tupleTriple != null) {
         HashMap third = (HashMap)tupleTriple.getThird();
         PlayerEntity player = this.findWorldPlayerByName(str);
         if (player instanceof ClientPlayerEntity) {
            this.updateCosmeticEntries(third.values(), (ClientPlayerEntity)player, true);
            this.remotePlayerCosmetics.remove(str);
         }
      }
   }

   public void clearAllRemoteCosmetics() {
      this.remotePlayerCosmetics.forEach((obj, obj2) -> this.disableRemotePlayerEntry((String)obj, (TupleTriple)obj2));
      this.remotePlayerCosmetics.clear();
   }

   private void applyCosmeticEntries(Collection items, ClientPlayerEntity clientPlayer) {
      this.updateCosmeticEntries(items, clientPlayer, false);
   }

   private void updateCosmeticEntries(Collection items, ClientPlayerEntity clientPlayer, boolean flag) {
      if (clientPlayer != null && items != null) {
         for (CosmeticSettingEntry cosmeticSettingEntry : (Iterable<CosmeticSettingEntry>)(Iterable)items) {
            MoreCosmeticsCore.getInstance()
               .getCosmeticDataManager()
               .applyCosmeticToPlayer(
                  !flag && cosmeticSettingEntry.getEnabledSetting().getValue(),
                  cosmeticSettingEntry.getModel(),
                  clientPlayer,
                  (float)cosmeticSettingEntry.getScale(),
                  (float)cosmeticSettingEntry.getHeight(),
                  cosmeticSettingEntry.getColorSettings()
               );
         }
      }
   }

   private PlayerEntity findWorldPlayerByName(String str) {
      return mc.world != null && !mc.world.players.isEmpty()
         ? ((java.util.List<net.minecraft.entity.living.player.PlayerEntity>)(java.util.List)mc.world.players).stream().filter(obj -> obj.getGameProfile() != null && obj.getGameProfile().getName().equals(str)).findFirst().orElse(null)
         : null;
   }

   public boolean isPendingSyncOnDisable() {
      return this.pendingSyncOnDisable;
   }

   public void setPendingSyncOnDisable(boolean flag) {
      this.pendingSyncOnDisable = flag;
   }

   public void initLocalPlayerModelData() {
      for (CosmeticSettingEntry cosmeticSettingEntry : (Iterable<CosmeticSettingEntry>)(Iterable)this.localCosmeticEntries) {
         CosmeticModel model = cosmeticSettingEntry.getModel();
         ModelData orCreateModelData = MoreCosmeticsCore.getInstance().getCosmeticDataManager().getOrCreateModelData(cosmeticSettingEntry.getModel(), true);
         mc.player.getCosmetics().putIfAbsent(model.getId(), orCreateModelData.clone_m1());
      }
   }

   public void clearLocalPlayerCosmetics() {
      LocalClientPlayerEntity thePlayer = mc.player;
      this.updateCosmeticEntries(this.localCosmeticEntries, thePlayer, true);
   }

   private static boolean matchesPlayerName(String str, PlayerEntity player) {
      return player.getGameProfile() != null && player.getGameProfile().getName().equals(str);
   }

   private void disableRemotePlayerEntry(String str, TupleTriple tupleTriple) {
      if (tupleTriple != null && str != null) {
         HashMap third = (HashMap)tupleTriple.getThird();
         PlayerEntity player = this.findWorldPlayerByName(str);
         if (player instanceof ClientPlayerEntity) {
            this.updateCosmeticEntries(third.values(), (ClientPlayerEntity)player, true);
         }
      }
   }

   private static void createRemoteCosmeticEntry(HashMap map, String str, CosmeticModel cosmeticModel) {
      if (map.size() <= 40) {
         BooleanValue booleanValue = new BooleanValue(null, str, false);
         DoubleValue doubleSetting = new DoubleValue(null, str + "Scale", 1.0, 0.5, 2.0, 2);
         DoubleValue doubleSetting2 = new DoubleValue(null, str + "Height", 0.0, -2.0, 2.0, 2);
         ModelData orCreateModelData = MoreCosmeticsCore.getInstance().getCosmeticDataManager().getOrCreateModelData(cosmeticModel, true);
         int length = orCreateModelData.model.length;
         ColorSetting[] colorSettings = new ColorSetting[length];

         for (int i = 0; i < length; i++) {
            colorSettings[i] = new ColorSetting((Module)null, str + "Color" + i, new Color(orCreateModelData.model[i].color));
         }

         map.put(str, new CosmeticSettingEntry(cosmeticModel, booleanValue, doubleSetting, doubleSetting2, colorSettings, null));
      }
   }

   private static void applyRemoteCosmeticEntryData(
      int maxCount,
      Map enabledMap,
      Map f1Map,
      Map f2Map,
      Map cMap,
      Map b1Map,
      Map b2Map,
      Map d1Map,
      Map d2Map,
      AtomicInteger atomicInteger,
      String str,
      CosmeticSettingEntry cosmeticSettingEntry
   ) {
      Boolean bool = (Boolean)enabledMap.get(str);
      if (bool != null) {
         int n = 0;
         if (bool) {
            n = atomicInteger.incrementAndGet();
         }

         cosmeticSettingEntry.getEnabledSetting().setValue(bool && n <= maxCount);
         if (bool) {
            Float f = (Float)f1Map.get(str);
            if (f != null && !Float.isNaN(f)) {
               cosmeticSettingEntry.setScale(f.floatValue());
            }

            Float f2 = (Float)f2Map.get(str);
            if (f2 != null && !Float.isNaN(f2)) {
               cosmeticSettingEntry.setHeight(f2.floatValue());
            }

            int[] ints = (int[])cMap.get(str);
            boolean[] flags = (boolean[])b1Map.get(str);
            boolean[] flags2 = (boolean[])b2Map.get(str);
            double[] doubles = (double[])d1Map.get(str);
            double[] doubles2 = (double[])d2Map.get(str);

            for (int i = 0; i < cosmeticSettingEntry.getColorSettings().length; i++) {
               ColorSetting colorSetting = cosmeticSettingEntry.getColorSettings()[i];
               colorSetting.setPrimaryColor(new Color(ints[i], true));
               colorSetting.setRainbowSpeed(doubles[i]);
               colorSetting.setAstolfoSpeed(doubles2[i]);
               colorSetting.setRainbowEnabled(flags[i]);
               colorSetting.setAstolfoEnabled(flags2[i]);
            }
         }
      }
   }

   private boolean isCosmeticsHintVisible() {
      return !this.hideCosmeticsOfOtherUsers.getValue();
   }

   private void registerLocalCosmeticSetting(String str, CosmeticModel cosmeticModel) {
      SettingGroup settingGroup = (SettingGroup)new SettingGroup(this, "Group" + str, true).withDisplayName(str);
      BooleanValue booleanValue = new BooleanValue(this, str, false, settingGroup);
      DoubleValue doubleSetting = new DoubleValue(this, str + "Scale", 1.0, 0.5, 2.0, 2, settingGroup);
      DoubleValue doubleSetting2 = doubleSetting.visibleWhen(() -> booleanValue.getValue());
      doubleSetting = new DoubleValue(this, str + "Height", 0.0, -2.0, 2.0, 2, settingGroup);
      DoubleValue doubleSetting3 = doubleSetting.visibleWhen(() -> booleanValue.getValue());
      ModelData orCreateModelData = MoreCosmeticsCore.getInstance().getCosmeticDataManager().getOrCreateModelData(cosmeticModel, true);
      int length = orCreateModelData.model.length;
      ColorSetting[] colorSettings = new ColorSetting[length];

      for (int i = 0; i < length; i++) {
         String str2 = str + "Color" + i;
         Color color2 = new Color(orCreateModelData.model[i].color);
         colorSettings[i] = (ColorSetting)new ColorSetting(this, str2, color2, settingGroup).withVisibility(() -> booleanValue.getValue());
      }

      this.localCosmeticEntries.add(new CosmeticSettingEntry(cosmeticModel, booleanValue, doubleSetting2, doubleSetting3, colorSettings, null));
   }
}
