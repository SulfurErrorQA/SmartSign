package backport.metamodule;

import backport.metamodule.block.FilterSignBlock;
import backport.metamodule.block.entity.FilterSignEntity;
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
  public static final Block FILTER_SIGN_BLOCK = new FilterSignBlock();
  public static BlockEntityType<FilterSignEntity> FILTER_SIGN_ENTITY;

  @Override
  public void onInitialize() {
    ResourceLocation id = new ResourceLocation(MOD_ID, "filter_sign");
    Registry.register(Registry.BLOCK, id, FILTER_SIGN_BLOCK);
    Registry.register(Registry.ITEM, id,
        new BlockItem(FILTER_SIGN_BLOCK, new Item.Properties().tab(CreativeModeTab.TAB_REDSTONE)));
    FILTER_SIGN_ENTITY = Registry.register(Registry.BLOCK_ENTITY_TYPE, id,
        BlockEntityType.Builder.of(FilterSignEntity::new).build(null));
  }
}
