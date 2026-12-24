package backport.metamodule.block.screen;

import com.mojang.blaze3d.vertex.PoseStack;

import org.lwjgl.glfw.GLFW;

import backport.metamodule.block.entity.FilterSignEntity;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public class FilterSignScreen extends Screen {
  public FilterLineCount lineCount;
  private final EditBox[] lineBoxes = new EditBox[5];
  private final FilterSignEntity sign;

  public FilterSignScreen(FilterSignEntity sign) {
    this(sign, FilterLineCount.FIVE);
  }

  public FilterSignScreen(FilterSignEntity sign, FilterLineCount lineCount) {
    super(new TranslatableComponent("sign.edit"));
    this.sign = sign;
    this.lineCount = lineCount;

    for (int i = 0; i < lineCount.getCount(); ++i) this.lineCount.textBox[i] = sign.getMessage(i);
  }

  private void focusLine(int targetLine) {
    int count = Math.min(this.lineCount.getCount(), this.lineBoxes.length);
    for (int i = 0; i < count; ++i) this.lineBoxes[i].setFocus(i == targetLine);
    this.setFocused(this.lineBoxes[targetLine]);
  }

  @Override
  protected void init() {
    if (this.minecraft != null) this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
    this.sign.setEditable(false);

    final int contentWidth = Math.min(240, this.width - 40);
    final int startY = (this.height - this.lineCount.getCount() * 12) / 2;

    for (int i = 0; i < this.lineCount.getCount(); ++i) {
      final int lineIndex = i;
      this.lineBoxes[i] = new EditBox(this.font, (this.width - contentWidth) / 2, startY + i * 12, contentWidth, 12, TextComponent.EMPTY) {
        @Override
        public boolean keyPressed(int i, int j, int k) {
          if (this.isFocused()) {
            int count = FilterSignScreen.this.lineCount.getCount();
            if ((i == GLFW.GLFW_KEY_ENTER || i == GLFW.GLFW_KEY_KP_ENTER) && Screen.hasShiftDown()) {
              if (lineIndex - 1 >= 0) FilterSignScreen.this.focusLine(lineIndex - 1);
              return true;
            }
            if (i == GLFW.GLFW_KEY_ENTER || i == GLFW.GLFW_KEY_KP_ENTER) {
              if (lineIndex + 1 < count) FilterSignScreen.this.focusLine(lineIndex + 1);
              return true;
            }
          }
          if (i == GLFW.GLFW_KEY_ESCAPE) {
            FilterSignScreen.this.onClose();
            return true;
          }
          return super.keyPressed(i, j, k);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
          if (i == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            final int[] RGB = { 0xFF000000, 0xFFFFFFFF, 0xFF808080 };
            final int[] ARGB = { 0x80000000, 0x80FFFFFF, 0x80808080 };

            FilterSignScreen.this.sign.i = (FilterSignScreen.this.sign.i + 1) % Math.min(RGB.length, ARGB.length);
            FilterSignScreen.this.sign.RGB = RGB[FilterSignScreen.this.sign.i];
            FilterSignScreen.this.sign.ARGB = ARGB[FilterSignScreen.this.sign.i];
          }
          return false;
        }
      };
      this.lineBoxes[i].setBordered(false);
      this.lineBoxes[i].setTextColor(0xFFFFFF);
      this.lineBoxes[i].setMaxLength(40);
      this.lineBoxes[i].setValue(this.sign.getMessage(i).getString());
      this.addButton(this.lineBoxes[i]);
    }
    if (this.lineBoxes.length > 0) this.focusLine(0);
  }

  @Override
  public void removed() {
    if (this.minecraft != null) this.minecraft.keyboardHandler.setSendRepeatsToGui(false);

    int limit = Math.min(this.lineCount.getCount(), this.lineBoxes.length);
    String[] lines = new String[5];
    for (int i = 0; i < lines.length; ++i) {
      lines[i] = (i < limit && this.lineBoxes[i] != null) ? this.lineBoxes[i].getValue() : "";
      this.sign.setMessage(i, new TextComponent(lines[i]));
    }

    this.sign.setEditable(true);
    super.removed();
  }

  @Override
  public void render(PoseStack poseStack, int i, int j, float f) {
    final int contentWidth = Math.min(240, this.width - 40);
    final int contentHeight = this.lineCount.getCount() * 12;
    final int startX = (this.width - contentWidth) / 2;
    final int startY = (this.height - contentHeight) / 2;
    
    fill(poseStack, startX - 2, startY - 2, startX + contentWidth + 2, startY + contentHeight, FilterSignScreen.this.sign.ARGB);
    fill(poseStack, startX, startY, startX + contentWidth, startY + contentHeight - 2, FilterSignScreen.this.sign.RGB);
    super.render(poseStack, i, j, f);
  }
}
