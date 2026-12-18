package backport.metamodule.block.screen;

import backport.metamodule.block.entity.FilterSignEntity;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TranslatableComponent;

public class FilterSignScreen extends Screen {
  public FilterSignScreen(FilterSignEntity sign) {
    super(new TranslatableComponent("sign.edit"));
  }
}
