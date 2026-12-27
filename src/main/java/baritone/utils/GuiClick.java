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
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class GuiClick extends Screen {
   private final FloatBuffer MODELVIEW = BufferUtils.createFloatBuffer(16);
   private final FloatBuffer PROJECTION = BufferUtils.createFloatBuffer(16);
   private final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
   private final FloatBuffer TO_WORLD_BUFFER = BufferUtils.createFloatBuffer(3);
   private BlockPos clickStart;
   private BlockPos currentMouseOver;

   public void onRender() {
      GlStateManager.getFloat(2982, (FloatBuffer)((Buffer)this.MODELVIEW).clear());
      GlStateManager.getFloat(2983, (FloatBuffer)((Buffer)this.PROJECTION).clear());
      GL11.glGetInteger(2978, (IntBuffer)((Buffer)this.VIEWPORT).clear());
      if (this.currentMouseOver != null) {
         PathRenderer.drawManySelectionBoxes(this.minecraft.getCamera(), Collections.singletonList(this.currentMouseOver), Color.CYAN);
         if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
            IRenderer.startLines(Color.RED, (Float)Baritone.settings().pathRenderLineWidthPixels.value, true);
            BetterBlockPos betterBlockPos = new BetterBlockPos(this.currentMouseOver);
            BetterBlockPos betterBlockPos2 = new BetterBlockPos(this.clickStart);
            IRenderer.emitAABB(
               new Box(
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

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (this.currentMouseOver != null) {
         if (state == 0) {
            if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
               BaritoneAPI.getProvider().getPrimaryBaritone().getSelectionManager().removeAllSelections();
               BaritoneAPI.getProvider()
                  .getPrimaryBaritone()
                  .getSelectionManager()
                  .addSelection(BetterBlockPos.from(this.clickStart), BetterBlockPos.from(this.currentMouseOver));
               LiteralText chatComponentText = new LiteralText("Selection made! For usage: " + (String)Baritone.settings().prefix.value + "help sel");
               chatComponentText.getStyle()
                  .setColor(Formatting.WHITE)
                  .setClickEvent(new ClickEvent(Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + "help sel"));
               Helper.HELPER.logDirect(new Text[]{chatComponentText});
               this.clickStart = null;
            } else {
               BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver));
            }
         } else if (state == 1) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver.up()));
         }
      }

      this.clickStart = null;
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      this.clickStart = this.currentMouseOver;
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      int x = Mouse.getX();
      int y = Mouse.getY();
      Vec3d vec = this.toWorld(x, y, 0.0);
      Vec3d vec2 = this.toWorld(x, y, 1.0);
      if (vec != null && vec2 != null) {
         Vec3d vec3 = new Vec3d(
            this.minecraft.getEntityRenderDispatcher().cameraX,
            this.minecraft.getEntityRenderDispatcher().cameraY,
            this.minecraft.getEntityRenderDispatcher().cameraZ
         );
         Vec3d vec4 = vec.add(vec3);
         Vec3d vec5 = vec2.add(vec3);
         HitResult hit = this.minecraft.world.rayTraceBlocks(vec4.x, vec4.y, vec4.z, vec5.x, vec5.y, vec5.z, false, false, true);
         if (hit != null && hit.type == Type.BLOCK) {
            this.currentMouseOver = hit.getPos();
         }
      }
   }

   @Override
   public boolean shouldPauseGame() {
      return false;
   }

   private Vec3d toWorld(double d, double d2, double d3) {
      return GLU.gluUnProject(
            (float)d, (float)d2, (float)d3, this.MODELVIEW, this.PROJECTION, this.VIEWPORT, (FloatBuffer)((Buffer)this.TO_WORLD_BUFFER).clear()
         )
         ? new Vec3d(this.TO_WORLD_BUFFER.get(0), this.TO_WORLD_BUFFER.get(1), this.TO_WORLD_BUFFER.get(2))
         : null;
   }
}
