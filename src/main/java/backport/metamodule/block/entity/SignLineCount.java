package backport.metamodule.block.entity;

import java.util.Arrays;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.StringRepresentable;

enum SignLineCount implements StringRepresentable {
  ZERO, ONE(1), TWO(2), THREE(3), FOUR(4), FIVE(5);

  private final int count;
  public final Component[] textBox;

  SignLineCount() {
    this(0);
  }

  SignLineCount(int count) {
    this.count = count;
    this.textBox = new Component[count];
    Arrays.fill(this.textBox, TextComponent.EMPTY);
  }

  public int getCount() {
    return this.count;
  }

  @Override
  public String getSerializedName() {
    return this.count == 0 ? "" : String.valueOf(this.count);
  }
}
