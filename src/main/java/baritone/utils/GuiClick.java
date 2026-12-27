package baritone.utils;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import java.awt.Color;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Collections;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_63482794.C_03200280;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class GuiClick extends C_85740840 {
   private final FloatBuffer MODELVIEW = BufferUtils.createFloatBuffer(16);
   private final FloatBuffer PROJECTION = BufferUtils.createFloatBuffer(16);
   private final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
   private final FloatBuffer TO_WORLD_BUFFER = BufferUtils.createFloatBuffer(3);
   private C_32594356 clickStart;
   private C_32594356 currentMouseOver;

   public void onRender() {
      C_37925375.m_29750671(2982, (FloatBuffer)((Buffer)this.MODELVIEW).clear());
      C_37925375.m_29750671(2983, (FloatBuffer)((Buffer)this.PROJECTION).clear());
      GL11.glGetInteger(2978, (IntBuffer)((Buffer)this.VIEWPORT).clear());
      if (this.currentMouseOver != null) {
         PathRenderer.drawManySelectionBoxes(this.f_78495264.m_67314413(), Collections.singletonList(this.currentMouseOver), Color.CYAN);
         if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
            IRenderer.startLines(Color.RED, (Float)Baritone.settings().pathRenderLineWidthPixels.value, true);
            BetterBlockPos betterBlockPos = new BetterBlockPos(this.currentMouseOver);
            BetterBlockPos betterBlockPos2 = new BetterBlockPos(this.clickStart);
            IRenderer.emitAABB(
               new C_82690114(
                  Math.min(betterBlockPos.x2, betterBlockPos2.x2),
                  Math.min(betterBlockPos.y2, betterBlockPos2.y2),
                  Math.min(betterBlockPos.z2, betterBlockPos2.z2),
                  Math.max(betterBlockPos.x2, betterBlockPos2.x2) + 1,
                  Math.max(betterBlockPos.y2, betterBlockPos2.y2) + 1,
                  Math.max(betterBlockPos.z2, betterBlockPos2.z2) + 1
               )
            );
            IRenderer.endLines(true);
         }
      }
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (this.currentMouseOver != null) {
         if (state == 0) {
            if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
               BaritoneAPI.getProvider().getPrimaryBaritone().getSelectionManager().removeAllSelections();
               BaritoneAPI.getProvider()
                  .getPrimaryBaritone()
                  .getSelectionManager()
                  .addSelection(BetterBlockPos.from(this.clickStart), BetterBlockPos.from(this.currentMouseOver));
               C_69136080 chatComponentText = new C_69136080("Selection made! For usage: " + (String)Baritone.settings().prefix.value + "help sel");
               chatComponentText.m_07293437()
                  .m_28212849(C_49122968.f_39651411)
                  .m_77998104(new C_63482794(C_03200280.f_01872002, IBaritoneChatControl.FORCE_COMMAND_PREFIX + "help sel"));
               Helper.HELPER.logDirect(new C_95231345[]{chatComponentText});
               this.clickStart = null;
            } else {
               BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver));
            }
         } else if (state == 1) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver.m_61542932()));
         }
      }

      this.clickStart = null;
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      this.clickStart = this.currentMouseOver;
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      int x = Mouse.getX();
      int y = Mouse.getY();
      C_94584382 vec = this.toWorld(x, y, 0.0);
      C_94584382 vec2 = this.toWorld(x, y, 1.0);
      if (vec != null && vec2 != null) {
         C_94584382 vec3 = new C_94584382(
            this.f_78495264.m_64046137().f_38088493, this.f_78495264.m_64046137().f_85335818, this.f_78495264.m_64046137().f_51446732
         );
         C_94584382 vec4 = vec.m_88217972(vec3);
         C_94584382 vec5 = vec2.m_88217972(vec3);
         C_24654288 hit = this.f_78495264
            .f_26407825
            .rayTraceBlocks(vec4.f_96140729, vec4.f_95060918, vec4.f_88390642, vec5.f_96140729, vec5.f_95060918, vec5.f_88390642, false, false, true);
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
            this.currentMouseOver = hit.m_76126067();
         }
      }
   }

   public boolean m_94022149() {
      return false;
   }

   private C_94584382 toWorld(double d, double d2, double d3) {
      return GLU.gluUnProject(
            (float)d, (float)d2, (float)d3, this.MODELVIEW, this.PROJECTION, this.VIEWPORT, (FloatBuffer)((Buffer)this.TO_WORLD_BUFFER).clear()
         )
         ? new C_94584382(this.TO_WORLD_BUFFER.get(0), this.TO_WORLD_BUFFER.get(1), this.TO_WORLD_BUFFER.get(2))
         : null;
   }
}
