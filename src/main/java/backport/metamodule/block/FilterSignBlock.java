package backport.metamodule.block;

import backport.metamodule.block.entity.FilterSignEntity;
import backport.metamodule.block.screen.FilterSignScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FilterSignBlock extends SignBlock {
  public static final DirectionProperty FACING = BlockStateProperties.FACING;

  private static final VoxelShape UP_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
  private static final VoxelShape SOUTH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 1.0);
  private static final VoxelShape NORTH_SHAPE = Block.box(0.0, 0.0, 15.0, 16.0, 15.0, 16.0);
  private static final VoxelShape EAST_SHAPE = Block.box(0.0, 0.0, 0.0, 1.0, 15.0, 16.0);
  private static final VoxelShape WEST_SHAPE = Block.box(15.0, 0.0, 0.0, 16.0, 15.0, 16.0);

  public FilterSignBlock() {
    super(BlockBehaviour.Properties.of(Material.WOOL), WoodType.DARK_OAK);
    this.registerDefaultState(
        this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, Boolean.FALSE));
  }

  @Override
  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    builder.add(FACING, WATERLOGGED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
    Direction facing = blockPlaceContext.getClickedFace();
    if (facing == Direction.DOWN)
      facing = Direction.UP;
    return this.defaultBlockState().setValue(FACING, facing);
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    switch (state.getValue(FACING)) {
      case NORTH:
        return NORTH_SHAPE;
      case SOUTH:
        return SOUTH_SHAPE;
      case WEST:
        return WEST_SHAPE;
      case EAST:
        return EAST_SHAPE;
      case UP:
      default:
        return UP_SHAPE;
    }
  }

  @Override
  public BlockEntity newBlockEntity(BlockGetter world) {
    return new FilterSignEntity();
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }

  @Override
  public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player,
      InteractionHand interactionHand, BlockHitResult blockHitResult) {
    if (level.isClientSide) {
      BlockEntity be = level.getBlockEntity(blockPos);
      if (be instanceof FilterSignEntity) {
        Minecraft.getInstance().setScreen(new FilterSignScreen((FilterSignEntity)be));
      }
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
}
