package backport.metamodule;

import backport.metamodule.block.SignFilterBlock;
import backport.metamodule.block.entity.SignFilterEntity;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class SmartSignMod implements ModInitializer {
  public static final String MOD_ID = "smartsign";
  public static final Block SIGN_FILTER_BLOCK = new SignFilterBlock();
  public static BlockEntityType<SignFilterEntity> SIGN_FILTER_ENTITY;

  @Override
  public void onInitialize() {
    ResourceLocation id = new ResourceLocation(MOD_ID, "sign_filter");
    Registry.register(Registry.BLOCK, id, SIGN_FILTER_BLOCK);
    Registry.register(Registry.ITEM, id,
        new BlockItem(SIGN_FILTER_BLOCK, new Item.Properties().tab(CreativeModeTab.TAB_REDSTONE)));
    SIGN_FILTER_ENTITY = Registry.register(Registry.BLOCK_ENTITY_TYPE, id,
        BlockEntityType.Builder.of(SignFilterEntity::new).build(null));
  }
}
