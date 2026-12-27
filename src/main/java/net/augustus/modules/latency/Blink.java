package net.augustus.modules.latency;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.Vec3d;

public class Blink extends Module implements PacketDelayListener, PacketListener, RenderListener, RenderEntityListener, TickListener {
   public final StringValue packetDirection = new StringValue(this, "PacketDirection", "OnlyOutgoing", new String[]{"OnlyIncoming", "OnlyOutgoing", "Both"});
   public final DoubleValue autoDisable = new DoubleValue(this, "AutoDisable", 0.0, 0.0, 100.0, 0);
   public final BooleanValue disableOnAttack = new BooleanValue(this, "DisableOnAttack", false);
   public final BooleanValue disableKillAura = new BooleanValue(this, "DisableKillAura", false);
   private final BooleanValue disableAtSetback = new BooleanValue(this, "DisableAtSetback", false);
   public SettingGroup targetESPs = new SettingGroup(this, "TargetESPs");
   public final StringValue targetESP = new StringValue(
      this, "TargetESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.targetESPs
   );
   private final ColorSetting classicColor;
   private final DoubleValue lineWidthTarget;
   private final BooleanValue smoothRendering;
   public final BlurShadowSettings target;
   public final TargetSelectionSettings targetSelection;
   public SettingGroup playerESPs;
   public final StringValue playerESP;
   private final ColorSetting classicColor2;
   private final DoubleValue lineWidthMe;
   public final BlurShadowSettings player;
   private final ArrayList renderedTargets;
   private int queuedMovePackets;
   public long enableTimestampMs;

   public Blink() {
      super("Blink", "Laag", new Color(75, 5, 161), Categorys.LATENCY);
      Color color2 = new Color(0, 255, 0, 255);
      SettingGroup targetESPs2 = this.targetESPs;
      Color color3 = color2;
      String str = "ClassicColorTarget";
      this.classicColor = (ColorSetting)((ColorSetting)new ColorSetting(this, str, color3, targetESPs2).withDisplayName("ClassicColor"))
         .withVisibility(() -> this.isTargetClassicColorVisible());
      this.lineWidthTarget = new DoubleValue(this, "LineWidthTarget", 3.0, 0.0, 10.0, 0, this.targetESPs)
         .named("LineWidth")
         .visibleWhen(() -> this.isTargetLineWidthVisible());
      BooleanValue booleanValue = new BooleanValue(this, "SmoothRendering", false, this.targetESPs);
      SettingVisibilityCondition condition3 = () -> !this.targetESP.getSelectedValue().equals("None");
      this.smoothRendering = (BooleanValue)booleanValue.withVisibility(condition3);
      BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this, "Target", this.targetESPs);
      SettingVisibilityCondition condition4 = () -> !this.targetESP.getSelectedValue().equals("None");
      this.target = ((BlurShadowSettings)blurShadowSettings.withVisibility(condition4)).disableBlurByDefault();
      this.targetSelection = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilter(), this.targetESPs)
         .withVisibility(() -> this.isTargetSelectionVisible());
      this.playerESPs = new SettingGroup(this, "PlayerESPs");
      this.playerESP = new StringValue(this, "PlayerESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.playerESPs);
      color2 = new Color(0, 255, 0, 255);
      targetESPs2 = this.playerESPs;
      color3 = color2;
      str = "ClassicColorMe";
      this.classicColor2 = (ColorSetting)((ColorSetting)new ColorSetting(this, str, color3, targetESPs2).withDisplayName("ClassicColor"))
         .withVisibility(() -> this.isPlayerClassicColorVisible());
      this.lineWidthMe = new DoubleValue(this, "LineWidthMe", 3.0, 0.0, 10.0, 0, this.playerESPs)
         .named("LineWidth")
         .visibleWhen(() -> this.isPlayerLineWidthVisible());
      this.player = ((BlurShadowSettings)new BlurShadowSettings(this, "Player", this.playerESPs).withVisibility(() -> this.isPlayerBlurShadowVisible()))
         .disableBlurByDefault();
      this.renderedTargets = new ArrayList();
      this.queuedMovePackets = 0;
      this.enableTimestampMs = 0L;
   }

   @Override
   public void onEnable() {
      this.queuedMovePackets = 0;
      this.enableTimestampMs = System.currentTimeMillis();
   }

   @Override
   public void onDisable() {
      this.queuedMovePackets = 0;
      if (Augustus.getInstance().getModuleManager() != null
         && ClientManagers.moduleManager.debug.isToggled()
         && ClientManagers.moduleManager.debug.blink.getValue()) {
         ClientManagers.moduleManager.debug.sendChatMessage(System.currentTimeMillis() - this.enableTimestampMs + " ");
      }

      this.renderedTargets.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(31);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.renderedTargets.clear();
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter());
      entityTargetSelector.forEach(obj -> this.renderedTargets.add((LivingEntity)obj));
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (mc.world == null || mc.player == null) {
         this.setToggled(false);
      }

      if (this.disableAtSetback.getValue() && event.getPacket() instanceof PlayerMoveS2CPacket) {
         PacketUtils.runOnMainThreadImmediate(() -> this.disableOnSetback());
      }

      if (this.packetDirection.getSelectedValue().equals("OnlyIncoming") || this.packetDirection.getSelectedValue().equals("Both")) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.packetDirection.getSelectedValue().equals("OnlyOutgoing") || this.packetDirection.getSelectedValue().equals("Both")) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      this.setSuffix("" + this.queuedMovePackets);
      if (this.autoDisable.getValue() > 0.0 && this.queuedMovePackets > this.autoDisable.getValue()) {
         this.queuedMovePackets = 0;
         this.toggle();
      }

      if (packet instanceof PlayerMoveC2SPacket) {
         this.queuedMovePackets++;
      }

      if (this.disableOnAttack.getValue()
         && packet instanceof PlayerInteractEntityC2SPacket
         && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK) {
         this.setToggled(false);
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() || ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()) {
         if (this.targetESP.getSelectedValue().equals("Classic") && ClientManagers.moduleManager.packetHandler.isDelayingIncoming()) {
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderClassicTargetBoxes(shaderRenderPass));
         }

         if (ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets() && this.playerESP.getSelectedValue().equals("Classic") && mc.player != null) {
            BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderClassicPlayerBox(shaderRenderPass2));
         }
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      LivingEntity entity = event.getEntity();
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() && this.isValidEspTarget(entity) && this.isPlayerModelEspMode(this.targetESP)) {
         this.renderTargetModel(event, entity, this.targetESP.getSelectedValue().equals("PlayerModelArmor"));
      }

      if (mc.player != null
         && ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
         && mc.player.equals(event.getEntity())
         && this.isPlayerModelEspMode(this.playerESP)) {
         this.renderPlayerModel(event, mc.player.getServerPos(), this.playerESP.getSelectedValue().equals("PlayerModelArmor"));
      }
   }

   private boolean isValidEspTarget(Entity entity) {
      return entity instanceof LivingEntity && this.targetSelection.getTargetFilter().matches(entity);
   }

   private boolean isPlayerModelEspMode(StringValue booleansSetting) {
      return booleansSetting.getSelectedValue().equals("PlayerModel") || booleansSetting.getSelectedValue().equals("PlayerModelArmor");
   }

   public void renderTargetModel(EventRenderEntity event, LivingEntity entity, boolean flag) {
      double d = entity.prevInterpolatedServerPos.x + (entity.interpolatedServerPos.x - entity.prevInterpolatedServerPos.x) * mc.getTimer().partialTick;
      double d2 = entity.prevInterpolatedServerPos.y + (entity.interpolatedServerPos.y - entity.prevInterpolatedServerPos.y) * mc.getTimer().partialTick;
      double d3 = entity.prevInterpolatedServerPos.z + (entity.interpolatedServerPos.z - entity.prevInterpolatedServerPos.z) * mc.getTimer().partialTick;
      BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderTargetModelPass(event, entity, renderer, d, d2, d3, flag, shaderRenderPass));
   }

   public void renderPlayerModel(EventRenderEntity event, Vec3d vec, boolean flag) {
      BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderPlayerModelPass(event, renderer, vec, flag, shaderRenderPass));
   }

   private static void renderPlayerModelPass(
      EventRenderEntity event, LivingEntityRenderer rendererLivingEntity, Vec3d vec, boolean flag, ShaderRenderPass shaderRenderPass
   ) {
      double zCoord = vec.z;
      double yCoord = vec.y;
      double xCoord = vec.x;
      event.renderEntityModel(mc.player, rendererLivingEntity, xCoord, yCoord, zCoord, flag);
   }

   private static void renderTargetModelPass(
      EventRenderEntity event,
      LivingEntity entity,
      LivingEntityRenderer rendererLivingEntity,
      double d,
      double d2,
      double d3,
      boolean flag,
      ShaderRenderPass shaderRenderPass
   ) {
      event.renderEntityModel(entity, rendererLivingEntity, d, d2, d3, flag);
   }

   private void renderClassicPlayerBox(ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawEntityEspBox(mc.player, this.classicColor2, (float)this.lineWidthMe.getValue(), 255, false);
   }

   private void renderClassicTargetBoxes(ShaderRenderPass shaderRenderPass) {
      for (LivingEntity entity : (Iterable<LivingEntity>)(Iterable)this.renderedTargets) {
         if (!(entity instanceof LocalClientPlayerEntity)) {
            RenderUtil.drawEntityEspBox(entity, this.classicColor, (float)this.lineWidthTarget.getValue(), 255, this.smoothRendering.getValue());
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
         }
      }
   }

   private void disableOnSetback() {
      this.setToggled(false);
   }

   private boolean isPlayerBlurShadowVisible() {
      return !this.playerESP.getSelectedValue().equals("None");
   }

   private boolean isPlayerLineWidthVisible() {
      return this.playerESP.getSelectedValue().equals("Classic");
   }

   private boolean isPlayerClassicColorVisible() {
      return this.playerESP.getSelectedValue().equals("Classic");
   }

   private boolean isTargetSelectionVisible() {
      return !this.targetESP.getSelectedValue().equals("None");
   }

   private boolean isTargetLineWidthVisible() {
      return this.targetESP.getSelectedValue().equals("Classic");
   }

   private boolean isTargetClassicColorVisible() {
      return this.targetESP.getSelectedValue().equals("Classic");
   }
}
