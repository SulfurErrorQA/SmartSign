package backport.metamodule.block.screen;

import java.util.Arrays;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.StringRepresentable;

enum FilterLineCount implements StringRepresentable {
  ZERO, ONE(1), TWO(2), THREE(3), FOUR(4), FIVE(5);

  private final int count;
  public final Component[] textBox;

  FilterLineCount() {
    this(0);
  }

  FilterLineCount(int count) {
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
