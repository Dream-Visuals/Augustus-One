package net.augustus.render;

import java.util.List;
import net.minecraft.client.render.model.Box;
import net.minecraft.client.render.model.ModelPart;

public interface SkeletonBoxConsumer {
   void accept(ModelPart var1, Box var2, List var3);
}
