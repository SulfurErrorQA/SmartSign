package backport.metamodule.block.entity;

import org.jetbrains.annotations.Nullable;

import backport.metamodule.ModInitialize;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FilterSignEntity extends SignBlockEntity {
  public int i = 0;
  public int RGB = 0xFF000000;
  public int ARGB = 0x80000000;

  private Component text5 = TextComponent.EMPTY;

  public FilterSignEntity() {
    super();
  }

  @Override
  public BlockEntityType<?> getType() {
    return ModInitialize.FILTER_SIGN_ENTITY;
  }

  @Override
  public CompoundTag save(CompoundTag compoundTag) {
    super.save(compoundTag);
    compoundTag.putString("Text5", Component.Serializer.toJson(text5));
    return compoundTag;
  }

  @Override
  public void load(BlockState blockState, CompoundTag compoundTag) {
    super.load(blockState, compoundTag);
    if (compoundTag.contains("Text5")) {
      Component text = Component.Serializer.fromJson(compoundTag.getString("Text5"));
      this.text5 = text != null ? text : TextComponent.EMPTY;
    }
  }

  @Override
  public Component getMessage(int i) {
    if (i == 4) return this.text5;
    return super.getMessage(i);
  }

  @Override
  public void setMessage(int i, Component component) {
    if (i == 4) {
      this.text5 = component;
    } else {
      super.setMessage(i, component);
    }

    if (this.level != null && !this.level.isClientSide) {
      this.setChanged();
      this.level.blockEntityChanged(this.worldPosition, this);
      this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }
  }

  @Nullable
  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return new ClientboundBlockEntityDataPacket(this.worldPosition, 9, this.getUpdateTag());
  }

  @Override
  public CompoundTag getUpdateTag() {
    return this.save(new CompoundTag());
  }
}
