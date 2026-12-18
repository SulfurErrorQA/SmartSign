package backport.metamodule.block.entity;

import backport.metamodule.SmartSignMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class SignFilterEntity extends SignBlockEntity {
  private SignLineCount lineCount = SignLineCount.FOUR;
  private Component[] texts = lineCount.textBox.clone();

  public SignFilterEntity() {
    super();
  }

  @Override
  public BlockEntityType<?> getType() {
    return SmartSignMod.SIGN_FILTER_ENTITY;
  }
}
