package backport.metamodule.block.entity;

import backport.metamodule.SmartSignMod;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class FilterSignEntity extends SignBlockEntity {
  public FilterSignEntity() {
    super();
  }

  @Override
  public BlockEntityType<?> getType() {
    return SmartSignMod.FILTER_SIGN_ENTITY;
  }
}
