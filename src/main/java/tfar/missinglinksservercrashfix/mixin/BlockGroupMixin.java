package tfar.missinglinksservercrashfix.mixin;

import missinglinks.MissingLinksMod;
import missinglinks.repack.registrate.providers.RegistrateRecipeProvider;
import missinglinks.repack.registrate.util.entry.BlockEntry;
import missinglinks.server.block.BlockGroup;
import missinglinks.server.util.MissingLinksRegistrate;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;

import static missinglinks.server.block.BlockGroup.getRegistryName;

@Mixin(BlockGroup.class)
public class BlockGroupMixin {


	@Shadow(remap = false) @Final private static MissingLinksRegistrate REGISTRATE;

	/**
	 * @author
	 * @reason
	 */
	@Overwrite(remap = false)
	public static <T extends StringRepresentable,B extends Block> List<BlockGroup<B>> makeStairsSlabWallForEnumValues(String name, T[] enumValues) {
		ArrayList<BlockGroup<B>> items = new ArrayList<>();
		for (int i = 0; i < enumValues.length; i++) {
			Block base = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(enumValues[i].getSerializedName() + "_concrete"));
			items.add(new BlockGroup<>(new BlockEntry[] { REGISTRATE.block(enumValues[i].getSerializedName() + "_" + name + "_stairs", p -> new StairBlock(() -> base.defaultBlockState(), p)).properties(p -> BlockBehaviour.Properties.copy(base)).recipe((block, provider) -> {
				ShapedRecipeBuilder.shaped(block.get(), 4).pattern("#  ").pattern("## ").pattern("###").define('#', base).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider);
				SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), block.get()).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider, MissingLinksMod.rL(block.getName() + "_from_stonecutting"));
			}).blockstate((block, provider) -> provider.stairsBlock(block.get(), new ResourceLocation(getRegistryName(base).getNamespace(), "block/" + getRegistryName(base).getPath()))).tag(BlockTags.STAIRS, BlockTags.MINEABLE_WITH_PICKAXE).simpleItem().register(), REGISTRATE.block(enumValues[i].getSerializedName() + "_" + name + "_slab", SlabBlock::new).properties(p -> BlockBehaviour.Properties.copy(base)).recipe((block, provider) -> {
				ShapedRecipeBuilder.shaped(block.get(), 6).pattern("###").define('#', base).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider);
				SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), block.get(), 2).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider, MissingLinksMod.rL(block.getName() + "_from_stonecutting"));
			}).blockstate((block, provider) -> provider.slabBlock(block.get(), new ResourceLocation(getRegistryName(base).getNamespace(), "block/" + getRegistryName(base).getPath()), new ResourceLocation(getRegistryName(base).getNamespace(), "block/" + getRegistryName(base).getPath()))).tag(BlockTags.SLABS, BlockTags.MINEABLE_WITH_PICKAXE).simpleItem().register(), REGISTRATE.block(enumValues[i].getSerializedName() + "_" + name + "_wall", WallBlock::new).properties(p -> BlockBehaviour.Properties.copy(base)).recipe((block, provider) -> {
				ShapedRecipeBuilder.shaped(block.get(), 6).pattern("###").pattern("###").define('#', base).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider);
				SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), block.get()).unlockedBy("has_block", RegistrateRecipeProvider.has(base)).save(provider, MissingLinksMod.rL(block.getName() + "_from_stonecutting"));
			}).blockstate((block, provider) -> provider.wallBlock(block.get(), new ResourceLocation(getRegistryName(base).getNamespace(), "block/" + getRegistryName(base).getPath()))).tag(BlockTags.WALLS, BlockTags.MINEABLE_WITH_PICKAXE).item().model((item, provider) -> provider.withExistingParent(item.getName(), new ResourceLocation("block/wall_inventory")).texture("wall", new ResourceLocation(getRegistryName(base).getNamespace(), "block/" + getRegistryName(base).getPath()))).tab(() -> CreativeModeTab.TAB_DECORATIONS).build().register() }));
		}
		return items;
	}


}
