package net.augustus.modules.render;

import com.google.common.collect.Sets;
import java.awt.Color;
import java.util.Set;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventRenderBlock;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.RenderBlockListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.render.blocktrace.BlockTraceNode;
import net.augustus.modules.render.blocktrace.BlockTracePathFinder;
import net.augustus.modules.render.blocktrace.TraceBlockPos;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_81592558;

public class BlockTraceESP extends Module implements RenderListener, TickListener, RenderBlockListener, LoadWorldListener {
   public final StringValue block = new StringValue(this, "Block", "Bed", new String[]{"Bed", "Cake", "Custom"});
   public final DoubleValue customID = new DoubleValue(this, "CustomID", 26.0, 0.0, 400.0, 0).visibleWhen(() -> this.isCustomBlockIdVisible());
   public final ColorSetting blockColor = new ColorSetting(this, "BlockColor", new Color(21, 121, 230, 65));
   public final DoubleValue blockLineWidth = new DoubleValue(this, "BlockLineWidth", 6.0, 0.0, 15.0, 0);
   public final DoubleValue blockDistance = new DoubleValue(this, "BlockDistance", 50.0, 1.0, 300.0, 0);
   public final BlurShadowSettings block2 = new BlurShadowSettings(this, "Block").disableBlurByDefault().withCustomShadowColor(Color.black);
   public final ColorSetting pathColor = new ColorSetting(this, "PathColor", new Color(21, 121, 230, 65));
   public final BlurShadowSettings path = new BlurShadowSettings(this, "Path").disableBlurByDefault().withCustomShadowColor(Color.black);
   public final DoubleValue pathSearchRange = new DoubleValue(this, "PathSearchRange", 10.0, 1.0, 10.0, 0);
   private BlockTraceNode blockTraceNode = null;
   private final java.util.ArrayList<C_32594356> pathBlockPositions = new java.util.ArrayList();
   private static final Set<C_32594356> TRACKED_BLOCK_POSITIONS = Sets.newConcurrentHashSet();
   private C_81592558 currentTargetBlock = null;

   public BlockTraceESP() {
      super("BlockTraceESP", "BlockSpurESP", new Color(50, 168, 82), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      TRACKED_BLOCK_POSITIONS.clear();
      mc.f_48619021.m_12518137();
   }

   @Override
   public void onDisable() {
      this.pathBlockPositions.clear();
      TRACKED_BLOCK_POSITIONS.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(30);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEarlyTick() {
      this.currentTargetBlock = C_81592558.m_64320102(this.getTargetBlockId());
      TRACKED_BLOCK_POSITIONS.removeIf(
         obj -> {
            if (obj != null && this.currentTargetBlock != null) {
               C_15815210 blockState2 = mc.f_26407825
                  .getBlockState2(((C_32594356)obj).m_32364273(), ((C_32594356)obj).m_62825721(), ((C_32594356)obj).m_23514936());
               return blockState2 != null && !blockState2.m_41958956().equals(this.currentTargetBlock);
            } else {
               return true;
            }
         }
      );
      this.findNearestTargetAndPath();
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
      if (event.getBlockState() != null && event.getBlockState().m_41958956().equals(C_81592558.m_64320102(this.getTargetBlockId()))) {
         C_32594356 immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos == null) {
            return;
         }

         TRACKED_BLOCK_POSITIONS.add(immutableBlockPos);
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      TRACKED_BLOCK_POSITIONS.clear();
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         RenderUtil.begin3DRender();
         C_37925375.m_65380947(516, 0.0F);
         boolean isBlurActive = this.block2.isBlurActive();
         BlurShadowManager.enableOneShotPass(isBlurActive, this.block2.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTrackedBlocksPass(shaderRenderPass));
         RenderUtil.end3DRender();
         if (this.blockTraceNode != null) {
            RenderUtil.begin3DRender();
            isBlurActive = this.path.isBlurActive();
            BlurShadowManager.enableOneShotPass(isBlurActive, this.path.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderPathBlocksPass(shaderRenderPass2));
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            RenderUtil.end3DRender();
         }
      }
   }

   private C_32594356 findNearestTargetAndPath() {
      int n = C_45510667.m_42950628((int)this.pathSearchRange.getValue(), 0, 10);
      C_32594356 pos = null;
      double d = 100000.0;

      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            for (int k = -n; k <= n; k++) {
               C_32594356 pos2 = new C_32594356(mc.f_28396371.f_78826675 + i, mc.f_28396371.f_31030949 + j, mc.f_28396371.f_97691941 + k);
               if (mc.f_26407825.m_77852500(pos2).m_41958956().equals(C_81592558.m_64320102(this.getTargetBlockId()))) {
                  double d2 = Math.sqrt(mc.f_28396371.m_02316382(pos2));
                  if (d2 < d) {
                     pos = pos2;
                     d = d2;
                  }
               }
            }
         }
      }

      if (pos == null) {
         this.blockTraceNode = null;
         return null;
      } else {
         BlockTraceNode blockTraceNode2 = BlockTracePathFinder.findPath(
            new TraceBlockPos(pos), new TraceBlockPos(new C_32594356(mc.f_28396371.m_53162711(1.0F))), pos.m_62825721()
         );
         if (blockTraceNode2 != null) {
            this.blockTraceNode = blockTraceNode2;
         }

         if (this.blockTraceNode == null) {
            return pos;
         } else {
            BlockTraceNode blockTraceNode3 = this.blockTraceNode;
            this.pathBlockPositions.clear();

            for (int m = 0; blockTraceNode3 != null && blockTraceNode3.getBlockTraceNode() != null; m++) {
               C_32594356 blockPos = blockTraceNode3.getTraceBlockPos().getBlockPos();
               if (mc.f_26407825.m_77852500(blockPos).m_41958956().m_80741346() && !this.pathBlockPositions.contains(blockPos)) {
                  this.pathBlockPositions.add(blockTraceNode3.getTraceBlockPos().getBlockPos());
               }

               blockTraceNode3 = blockTraceNode3.getBlockTraceNode();
               if (m > 300) {
                  break;
               }
            }

            return this.pathBlockPositions.isEmpty() ? pos : (C_32594356)this.pathBlockPositions.get(this.pathBlockPositions.size() - 1);
         }
      }
   }

   private int getTargetBlockId() {
      String str = this.block.getSelectedValue();
      switch (str) {
         case "Bed":
            return 26;
         case "Cake":
            return 92;
         default:
            return (int)this.customID.getValue();
      }
   }

   private void renderPathBlocksPass(ShaderRenderPass shaderRenderPass) {
      for (C_32594356 pos : this.pathBlockPositions) {
         if (pos != null) {
            int colorInt = this.pathColor.getColorInt(0);
            double d = pos.m_32364273() - mc.m_64046137().getRenderPosX();
            double d2 = pos.m_62825721() - mc.m_64046137().getRenderPosY();
            double d3 = pos.m_23514936() - mc.m_64046137().getRenderPosZ();
            if (shaderRenderPass == ShaderRenderPass.SHADOW) {
               colorInt = this.path.resolvePassColor(shaderRenderPass, colorInt);
               RenderUtil.setGlColorWithAlpha(colorInt, 1.0F);
            } else {
               RenderUtil.setGlColor(colorInt);
            }

            RenderUtil.drawFilledBox(d, d2, d3, d + 1.0, d2 + 1.0, d3 + 1.0);
         }
      }
   }

   private void renderTrackedBlocksPass(ShaderRenderPass shaderRenderPass) {
      int n = 0;

      for (C_32594356 pos : TRACKED_BLOCK_POSITIONS) {
         if (pos != null) {
            float f = (float)(this.blockLineWidth.getValue() / 2.0);
            int n2 = n++;
            int colorInt = this.blockColor.getColorInt(n2);
            if (mc.f_28396371.m_65039111(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) > 1.0) {
               double d = 1.0 - mc.f_28396371.m_65039111(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) / 20.0;
               if (d < 0.3) {
                  d = 0.3;
               }

               f = (float)(f * d);
            }

            RenderUtil.drawBlockEspBox(pos, this.block2.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, colorInt), n), 1.0F, f);
         }
      }
   }

   private boolean isCustomBlockIdVisible() {
      return this.block.getSelectedValue().equals("Custom");
   }
}
