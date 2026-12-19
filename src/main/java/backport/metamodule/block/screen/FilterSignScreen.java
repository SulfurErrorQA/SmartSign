package backport.metamodule.block.screen;

import backport.metamodule.block.entity.FilterSignEntity;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TranslatableComponent;

public class FilterSignScreen extends Screen {
  public SignLineCount lineCount;
  private final EditBox[] lineBoxes = new EditBox[5];
  private final FilterSignEntity sign;

  public FilterSignScreen(FilterSignEntity sign) {
    this(sign, SignLineCount.FIVE);
  }

  public FilterSignScreen(FilterSignEntity sign, SignLineCount lineCount) {
    super(new TranslatableComponent("sign.edit"));
    this.sign = sign;
    this.lineCount = lineCount;

    for (int i = 0; i < lineCount.getCount(); ++i) {
      if (i < 4) this.lineCount.textBox[i] = sign.getMessage(i);
    }
  }
  @Override
  protected void init() {
    this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
    this.sign.setEditable(false);

    int count = this.lineCount.getCount();
    int contentWidth = Math.min(240, this.width - 40);
    int startY = (this.width - contentWidth) / 2;


  }
}
