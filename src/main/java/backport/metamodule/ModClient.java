package backport.metamodule;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Vector3f;
import com.mojang.realmsclient.util.task.SwitchSlotTask;

import backport.metamodule.block.SignFilterBlock;
import backport.metamodule.block.entity.SignFilterEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.MeshBuilder;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class ModClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ModelLoadingRegistry.INSTANCE.registerVariantProvider(rm -> (modelId, context) -> {
      ResourceLocation blockId = Registry.BLOCK.getKey(SmartSignMod.SIGN_FILTER_BLOCK);
      if (modelId.getNamespace().equals(blockId.getNamespace()) && modelId.getPath().equals(blockId.getPath())) {
        return new UnbakedModel() {

          @Override
          public Collection<Material> getMaterials(Function<ResourceLocation, UnbakedModel> function,
              Set<Pair<String, String>> set) {
            return Collections.emptyList();
          }

          @Override
          public Collection<ResourceLocation> getDependencies() {
            return Collections.emptyList();
          }

          @Override
          public BakedModel bake(ModelBakery modelBakery, Function<Material, TextureAtlasSprite> function,
              ModelState modelState, ResourceLocation resourceLocation) {
            return new SignBakedModel();
          }
        };
      }
      return null;
    });
    BlockEntityRendererRegistry.INSTANCE.register(SmartSignMod.SIGN_FILTER_ENTITY,
        dispatcher -> new BlockEntityRenderer<SignFilterEntity>(dispatcher) {

          @Override
          public void render(SignFilterEntity entity, float deltaTick, PoseStack poseStack,
              MultiBufferSource bufferSource, int light, int overlay) {
            poseStack.pushPose();
            Direction facing = entity.getBlockState().getValue(SignFilterBlock.FACING);
            poseStack.translate(0.5, 0.5, 0.5);
            if (facing == Direction.NORTH) {
              poseStack.mulPose(Vector3f.XP.rotationDegrees(-90f));
            } else if (facing == Direction.SOUTH) {
              poseStack.mulPose(Vector3f.XP.rotationDegrees(90f));
            } else if (facing == Direction.WEST) {
              poseStack.mulPose(Vector3f.ZP.rotationDegrees(90f));
            } else if (facing == Direction.EAST) {
              poseStack.mulPose(Vector3f.ZP.rotationDegrees(-90f));
            }
            poseStack.translate(-0.5, -0.5, -0.5);
            poseStack.popPose();
          }
        });
  }

  private static class SignBakedModel implements BakedModel, FabricBakedModel {
    private TextureAtlasSprite sprite;
    private Mesh mesh;
    private static final int BLACK_ARGB = 0xFF000000;

    private void build() {
      if (this.mesh != null)
        return;
      this.sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
          .apply(MissingTextureAtlasSprite.getLocation());
      MeshBuilder builder = RendererAccess.INSTANCE.getRenderer().meshBuilder();
      QuadEmitter emitter = builder.getEmitter();
      BlockState baseState = SmartSignMod.SIGN_FILTER_BLOCK.defaultBlockState().setValue(SignFilterBlock.FACING,
          Direction.UP);
      for (AABB box : baseState.getShape(null, BlockPos.ZERO).toAabbs()) {
        final float minX = (float) box.minX, minY = (float) box.minY, minZ = (float) box.minZ;
        final float maxX = (float) box.maxX, maxY = (float) box.maxY, maxZ = (float) box.maxZ;
        for (Direction dir : Direction.values()) {
          switch (dir) {
            case NORTH:
              emitter.square(dir, 1.0f - maxX, minY, 1.0f - minX, maxY, minZ);
              break;
            case SOUTH:
              emitter.square(dir, minX, minY, maxX, maxY, 1.0f - maxZ);
              break;
            case WEST:
              emitter.square(dir, minZ, minY, maxZ, maxY, minX);
              break;
            case EAST:
              emitter.square(dir, 1.0f - maxZ, minY, 1.0f - minZ, maxY, 1.0f - maxX);
              break;
            case UP:
              emitter.square(dir, minX, minZ, maxX, maxZ, 1.0f - maxY);
              break;
            case DOWN:
              emitter.square(dir, minX, 1.0f - maxZ, maxX, 1.0f - minZ, minY);
              break;
          }
          emitter.cullFace(null);
          emitter.spriteBake(0, this.sprite, MutableQuadView.BAKE_LOCK_UV);
          emitter.spriteColor(0, BLACK_ARGB, BLACK_ARGB, BLACK_ARGB, BLACK_ARGB);
          emitter.emit();
        }
      }
      this.mesh = builder.build();
    }

    @Override
    public boolean isVanillaAdapter() {
      return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos,
        Supplier<Random> randomSupplier, RenderContext context) {
      build();
      final Direction facing = state.getValue(SignFilterBlock.FACING);
      if (facing != Direction.DOWN) {
        context.pushTransform(quad -> {
          for (int i = 0; i < 4; i++) {
            final float x = quad.x(i) - 0.5f, y = quad.y(i) - 0.5f, z = quad.z(i) - 0.5f;
            float rx = x, ry = y, rz = z;
            if (facing == Direction.NORTH) {
              ry = z;
              rz = -y;
            } else if (facing == Direction.SOUTH) {
              ry = -z;
              rz = y;
            } else if (facing == Direction.WEST) {
              rx = -y;
              ry = x;
            } else if (facing == Direction.EAST) {
              rx = y;
              ry = -x;
            }
            quad.pos(i, rx + 0.5f, ry + 0.5f, rz + 0.5f);
          }
          return true;
        });
        context.meshConsumer().accept(mesh);
        context.popTransform();
      }
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<Random> randomSupplier, RenderContext context) {
      build();
      context.meshConsumer().accept(mesh);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState blockState, Direction direction, Random random) {
      return Collections.emptyList();
    }

    @Override
    public boolean useAmbientOcclusion() {
      return false;
    }

    @Override
    public boolean isGui3d() {
      return true;
    }

    @Override
    public boolean usesBlockLight() {
      return true;
    }

    @Override
    public boolean isCustomRenderer() {
      return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
      build();
      return this.sprite;
    }

    @Override
    public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
    }
  }
}
