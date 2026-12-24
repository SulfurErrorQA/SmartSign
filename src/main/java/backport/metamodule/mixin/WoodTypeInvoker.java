package backport.metamodule.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.level.block.state.properties.WoodType;

@Mixin(WoodType.class)
public interface WoodTypeInvoker {
  @Invoker("<init>")
  static WoodType create(String name) {
    throw new AssertionError();
  }

  @Invoker("register")
  static WoodType register(WoodType type) {
    throw new AssertionError();
  }
}
