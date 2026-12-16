package backport.metamodule;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;

import backport.metamodule.block.SignFilterBlock;
import backport.metamodule.block.entity.SignFilterEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;

@Environment(EnvType.CLIENT)
public class ModClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    BlockEntityRendererRegistry.INSTANCE.register(SmartSignMod.SIGN_FILTER_ENTITY,
        dispatcher -> new BlockEntityRenderer<SignFilterEntity>(dispatcher) {
          @Override
          public void render(SignFilterEntity entity, float deltaTick, PoseStack poseStack, MultiBufferSource buffer,
              int light, int overlay) {
            poseStack.pushPose();
            Direction facing = entity.getBlockState().getValue(SignFilterBlock.FACING);
            poseStack.translate(0.5, 0.5, 0.5);
            if (facing == Direction.NORTH) {
              poseStack.mulPose(Vector3f.XP.rotation(-90f));
            } else if (facing == Direction.SOUTH) {
              poseStack.mulPose(Vector3f.XP.rotation(90f));
            } else if (facing == Direction.WEST) {
              poseStack.mulPose(Vector3f.ZP.rotation(90f));
            } else if (facing == Direction.EAST) {
              poseStack.mulPose(Vector3f.ZP.rotation(-90f));
            }
            poseStack.translate(-0.5, -0.5, -0.5);
            poseStack.popPose();

          }
        });
  }
}
