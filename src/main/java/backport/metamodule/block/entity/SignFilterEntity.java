package backport.metamodule.block.entity;

import backport.metamodule.SmartSignMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SignFilterEntity extends BlockEntity {
  private SignLineCount lineCount = SignLineCount.ZERO;
  private Component[] texts = lineCount.textBox.clone();

  public SignFilterEntity() {
    super(SmartSignMod.SIGN_FILTER_ENTITY);
  }
}
