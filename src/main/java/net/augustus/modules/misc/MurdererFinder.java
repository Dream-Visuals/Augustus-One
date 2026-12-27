package net.augustus.modules.misc;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.audio.ClientSounds;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class MurdererFinder extends Module implements TickListener, LoadWorldListener {
   private final BooleanValue acousticWarning = (BooleanValue)new BooleanValue(this, "AcousticWarning", true).markVisualOnly();
   private final DoubleValue volume;
   public final HashSet detectedMurderers;
   private boolean shouldPlayWarningSound;
   public static final ArrayList MURDERER_WEAPONS = new ArrayList<>(
      Arrays.asList(
         Items.IRON_SWORD,
         Item.byId(130),
         Items.COOKED_CHICKEN,
         Items.BONE,
         Items.BLAZE_ROD,
         Items.NETHERBRICK,
         Items.CARROT_ON_A_STICK,
         Items.STONE_SWORD,
         Item.byId(19),
         Item.byId(32),
         Items.BOAT,
         Item.byId(382),
         Items.GOLDEN_PICKAXE,
         Items.COOKED_BEEF,
         Items.BOOK,
         Items.APPLE,
         Items.PRISMARINE_SHARD,
         Items.QUARTZ,
         Items.DIAMOND_SWORD,
         Items.NAME_TAG,
         Items.DIAMOND_SHOVEL,
         Item.byKey("double_plant"),
         Items.PUMPKIN_PIE,
         Items.DIAMOND_HOE,
         Items.CARROT,
         Item.byId(351),
         Items.FISH,
         Items.COOKED_FISH,
         Items.SHEARS,
         Items.IRON_SHOVEL,
         Items.GOLDEN_CARROT,
         Items.WOODEN_SWORD,
         Items.STICK,
         Items.STONE_SHOVEL,
         Items.COOKIE,
         Items.DIAMOND_AXE,
         Items.GOLDEN_SWORD,
         Items.WOODEN_AXE
      )
   );

   public MurdererFinder() {
      super("MurdererFinder", "MörderFinder", new Color(252, 186, 3), Categorys.MISC);
      DoubleValue volumeSetting = new DoubleValue(this, "Volume", 93.0, 0.0, 100.0, 0);
      BooleanValue acousticWarning2 = this.acousticWarning;
      this.volume = (DoubleValue)volumeSetting.visibleWhen(() -> acousticWarning2.getValue()).markVisualOnly();
      this.detectedMurderers = new HashSet();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void onEnable() {
      this.detectedMurderers.clear();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void onDisable() {
      this.detectedMurderers.clear();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onTick() {
      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entity;
            if (player.getDisplayItemInHand() != null
               && !this.detectedMurderers.contains(player.getName())
               && player.getDisplayItemInHand() != null
               && !this.detectedMurderers.contains(player.getName())) {
               Item item = player.getDisplayItemInHand().getItem();
               if (MURDERER_WEAPONS.contains(item) || item instanceof DyeItem) {
                  this.detectedMurderers.add(player.getName());
               }
            }
         }
      }

      if (!this.detectedMurderers.isEmpty() && this.shouldPlayWarningSound && this.acousticWarning.getValue()) {
         mc.getSoundManager().play(SimpleSoundInstance.createWithVolume(ClientSounds.AUGUSTUS_TEXTURE7, (float)(this.volume.getValue() / 100.0)));
      }

      this.shouldPlayWarningSound = this.detectedMurderers.isEmpty();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.detectedMurderers.clear();
   }

   public boolean isMurderer(String str) {
      return this.isToggled() && this.detectedMurderers.contains(str);
   }
}
