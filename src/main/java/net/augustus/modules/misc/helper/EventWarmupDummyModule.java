package net.augustus.modules.misc.helper;

import net.augustus.events.EventAIMoveSpeed;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventBlockChange;
import net.augustus.events.EventBlockOverlay;
import net.augustus.events.EventChat;
import net.augustus.events.EventChunkLoad;
import net.augustus.events.EventClick;
import net.augustus.events.EventEntityColor;
import net.augustus.events.EventEntityHurt;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventInventoryClick;
import net.augustus.events.EventInventoryClose;
import net.augustus.events.EventItemGlint;
import net.augustus.events.EventItemPos;
import net.augustus.events.EventKey;
import net.augustus.events.EventLadder;
import net.augustus.events.EventLeftClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventNightVision;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventPerspective;
import net.augustus.events.EventRenderBlock;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.EventRenderGuiBackground;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.EventSlowDown;
import net.augustus.events.EventSound;
import net.augustus.events.EventSprint;
import net.augustus.events.EventStep;
import net.augustus.events.EventSwim;
import net.augustus.events.EventSwing;
import net.augustus.events.EventTimer;
import net.augustus.events.EventTimerUpdate;
import net.augustus.events.EventUpdate;
import net.augustus.events.EventWebSlowDown;
import net.augustus.events.EventWorldColor;
import net.augustus.events.EventWorldTime;
import net.augustus.events.EventZoom;
import net.augustus.events.listeners.AIMoveSpeedListener;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.BlockChangeListener;
import net.augustus.events.listeners.BlockOverlayListener;
import net.augustus.events.listeners.ChatListener;
import net.augustus.events.listeners.ChunkLoadListener;
import net.augustus.events.listeners.ClickGuiListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.DownloadTerrainListener;
import net.augustus.events.listeners.DropItemListener;
import net.augustus.events.listeners.EntityColorListener;
import net.augustus.events.listeners.EntityHurtListener;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.GuiScaleListener;
import net.augustus.events.listeners.InventoryClickListener;
import net.augustus.events.listeners.InventoryCloseListener;
import net.augustus.events.listeners.ItemGlintListener;
import net.augustus.events.listeners.ItemPosListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.LadderListener;
import net.augustus.events.listeners.LeftClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.events.listeners.NoClipListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.PerspectiveListener;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.events.listeners.RenderBlockListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.SlowDownListener;
import net.augustus.events.listeners.SoundListener;
import net.augustus.events.listeners.SprintListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.events.listeners.SwimListener;
import net.augustus.events.listeners.SwingListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.TimerListener;
import net.augustus.events.listeners.TimerUpdateListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.events.listeners.WebSlowDownListener;
import net.augustus.events.listeners.WindowResizeListener;
import net.augustus.events.listeners.WorldColorListener;
import net.augustus.events.listeners.WorldTimeListener;
import net.augustus.events.listeners.ZoomListener;
import net.augustus.modules.misc.Dummy;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_43718703;

public class EventWarmupDummyModule
   extends Dummy
   implements AIMoveSpeedListener,
   AttackEntityListener,
   AttackSlowdownListener,
   BlockBoundingBoxListener,
   BlockOverlayListener,
   BlockChangeListener,
   ChatListener,
   ChunkLoadListener,
   ClickGuiListener,
   ClickListener,
   DownloadTerrainListener,
   DropItemListener,
   EntityColorListener,
   GuiScaleListener,
   EntityHurtListener,
   InventoryClickListener,
   InventoryCloseListener,
   ItemGlintListener,
   ItemPosListener,
   KeyListener,
   LadderListener,
   GameLoopListener,
   LeftClickListener,
   LoadWorldListener,
   MotionListener,
   MouseMoveListener,
   MoveEntityListener,
   MoveInputListener,
   NightVisionListener,
   SlowDownListener,
   WebSlowDownListener,
   OrientCameraListener,
   PacketDelayListener,
   PacketListener,
   PerspectiveListener,
   NoClipListener,
   MoveListener,
   RayCastListener,
   RenderBlockListener,
   RenderEntityListener,
   RenderGuiBackgroundListener,
   RenderListener,
   SafeWalkListener,
   SilentSlotListener,
   SoundListener,
   SprintListener,
   StepListener,
   SwimListener,
   SwingListener,
   TickListener,
   TimerListener,
   TimerUpdateListener,
   UpdateListener,
   WindowResizeListener,
   WorldColorListener,
   WorldTimeListener,
   ZoomListener {
   private boolean warmupActive = false;
   private final TimeHelper timeHelper = new TimeHelper();

   public void setWarmupActive(boolean flag) {
      this.timeHelper.reset();
      this.updateEventSubscriptions();
      this.warmupActive = flag;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(0);
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(2);
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(4);
      this.toggleEventSubscription(55);
      this.toggleEventSubscription(5);
      this.toggleEventSubscription(56);
      this.toggleEventSubscription(6);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(8);
      this.toggleEventSubscription(9);
      this.toggleEventSubscription(10);
      this.toggleEventSubscription(11);
      this.toggleEventSubscription(50);
      this.toggleEventSubscription(51);
      this.toggleEventSubscription(52);
      this.toggleEventSubscription(12);
      this.toggleEventSubscription(13);
      this.toggleEventSubscription(14);
      this.toggleEventSubscription(15);
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(53);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(19);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(22);
      this.toggleEventSubscription(23);
      this.toggleEventSubscription(49);
      this.toggleEventSubscription(24);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(48);
      this.toggleEventSubscription(27);
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(29);
      this.toggleEventSubscription(30);
      this.toggleEventSubscription(31);
      this.toggleEventSubscription(54);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(33);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(35);
      this.toggleEventSubscription(36);
      this.toggleEventSubscription(37);
      this.toggleEventSubscription(38);
      this.toggleEventSubscription(39);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(41);
      this.toggleEventSubscription(42);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(47);
      this.toggleEventSubscription(44);
      this.toggleEventSubscription(45);
      this.toggleEventSubscription(46);
   }

   @Override
   public boolean isToggled() {
      return this.warmupActive;
   }

   @Override
   public void onAIMoveSpeed(EventAIMoveSpeed event) {
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
   }

   @Override
   public void onPostAttackEntity() {
      AttackEntityListener.super.onPostAttackEntity();
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
   }

   @Override
   public void onBlockOverlay(EventBlockOverlay event) {
   }

   @Override
   public void onBlockChange(EventBlockChange event) {
   }

   @Override
   public void onChat(EventChat event) {
   }

   @Override
   public void onChunkLoad(EventChunkLoad event) {
   }

   @Override
   public void onClickGuiUpdate() {
   }

   @Override
   public void onClickGuiRender() {
      ClickGuiListener.super.onClickGuiRender();
   }

   @Override
   public void onClick(EventClick event) {
   }

   @Override
   public void onMiddleClick() {
      ClickListener.super.onMiddleClick();
   }

   @Override
   public void onDownloadTerrain() {
   }

   @Override
   public void onDropItem() {
   }

   @Override
   public void onEntityColor(EventEntityColor event) {
   }

   @Override
   public void onGuiScale() {
   }

   @Override
   public void onEntityHurt(EventEntityHurt event) {
   }

   @Override
   public void onInventoryClick(EventInventoryClick event) {
   }

   @Override
   public boolean onPreInventoryClose() {
      return false;
   }

   @Override
   public void onPostInventoryClose(EventInventoryClose event) {
   }

   @Override
   public void onItemGlint(EventItemGlint event) {
   }

   @Override
   public void onItemPos(EventItemPos event) {
   }

   @Override
   public void onToggleKey(EventKey event) {
   }

   @Override
   public void onLadder(EventLadder event) {
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
   }

   @Override
   public void onLeftClick(EventLeftClick event) {
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
   }

   @Override
   public void onPreMotion(EventMotion event) {
   }

   @Override
   public void onPostMotion() {
      MotionListener.super.onPostMotion();
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
   }

   @Override
   public void onPostMouseMove() {
      MouseMoveListener.super.onPostMouseMove();
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onPostMoveInput(EventMoveInput event) {
   }

   @Override
   public void onNightVision(EventNightVision event) {
   }

   @Override
   public void onFogNightVision(EventNightVision event) {
   }

   @Override
   public void onSlowDown(EventSlowDown event) {
   }

   @Override
   public void onWebSlowDown(EventWebSlowDown event) {
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
   }

   @Override
   public void onPerspective(EventPerspective event) {
   }

   @Override
   public void onNoClip() {
   }

   @Override
   public void onMoveFlying(EventMove event) {
   }

   @Override
   public void onJumpMove(EventMove event) {
   }

   @Override
   public void onRayCast() {
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
   }

   @Override
   public void onRenderGuiBackground(EventRenderGuiBackground event) {
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
   }

   @Override
   public void onPostSafeWalk(EventSafeWalk event) {
      SafeWalkListener.super.onPostSafeWalk(event);
   }

   @Override
   public void onPostSilentSlot() {
   }

   @Override
   public void onSound(EventSound event) {
   }

   @Override
   public void onPreStep(EventStep event) {
   }

   @Override
   public void onPostStep() {
   }

   @Override
   public void onSwim(EventSwim event) {
   }

   @Override
   public void onSwing(EventSwing event) {
   }

   @Override
   public void onTimerSpeed(EventTimer event) {
   }

   @Override
   public void onTimerTick(EventTimer event) {
   }

   @Override
   public void onTimerUpdate(EventTimerUpdate event) {
   }

   @Override
   public void onWindowResize(int width, int height) {
   }

   @Override
   public void onWorldTime(EventWorldTime event) {
   }

   @Override
   public void onZoom(EventZoom event) {
   }

   @Override
   public void onAttackSlowdownFirst(EventAttackSlowdown event) {
      AttackSlowdownListener.super.onAttackSlowdownFirst(event);
   }

   @Override
   public void onAttackSlowdownSecond(EventAttackSlowdown event) {
      AttackSlowdownListener.super.onAttackSlowdownSecond(event);
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      MoveEntityListener.super.onPreMoveEntity(event);
   }

   @Override
   public void onPostMoveEntity(EventMoveEntity event) {
      MoveEntityListener.super.onPostMoveEntity(event);
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      PacketDelayListener.super.onIncomingPacketDelay(event);
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      PacketDelayListener.super.onOutgoingPacketDelay(event);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      PacketListener.super.onPacketSend(event);
   }

   @Override
   public void onPacketSendNetty(EventPacket event) {
      PacketListener.super.onPacketSendNetty(event);
   }

   @Override
   public void onPacketSendNettyDelay(EventPacket event) {
      PacketListener.super.onPacketSendNettyDelay(event);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      PacketListener.super.onPacketReceive(event);
   }

   @Override
   public void onPacketReceiveNetty(EventPacket event) {
      PacketListener.super.onPacketReceiveNetty(event);
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderListener.super.onRender3D(partialTicks);
   }

   @Override
   public void onRender2DPre(float partialTicks, C_43718703 sr) {
      RenderListener.super.onRender2DPre(partialTicks, sr);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      RenderListener.super.onRender2DPost(partialTicks, sr);
   }

   @Override
   public void onMotionSprint(EventSprint event) {
      SprintListener.super.onMotionSprint(event);
   }

   @Override
   public void onJumpSprint(EventSprint event) {
      SprintListener.super.onJumpSprint(event);
   }

   @Override
   public void onSprint(EventSprint event) {
      SprintListener.super.onSprint(event);
   }

   @Override
   public void onEarlyTick() {
      TickListener.super.onEarlyTick();
   }

   @Override
   public void onTick() {
      TickListener.super.onTick();
      if (this.timeHelper.reached(10000L)) {
         this.setWarmupActive(false);
      }
   }

   @Override
   public void onLateTick() {
      TickListener.super.onLateTick();
   }

   @Override
   public void onPreTick() {
      TickListener.super.onPreTick();
   }

   @Override
   public void onPostTick() {
      TickListener.super.onPostTick();
   }

   @Override
   public void onPreUpdate() {
      UpdateListener.super.onPreUpdate();
   }

   @Override
   public void onPreUpdate(EventUpdate event) {
      UpdateListener.super.onPreUpdate(event);
   }

   @Override
   public void onPostUpdate() {
      UpdateListener.super.onPostUpdate();
   }

   @Override
   public void onWorldColor(EventWorldColor event) {
      WorldColorListener.super.onWorldColor(event);
   }

   @Override
   public void onFogColor(EventWorldColor event) {
      WorldColorListener.super.onFogColor(event);
   }
}
