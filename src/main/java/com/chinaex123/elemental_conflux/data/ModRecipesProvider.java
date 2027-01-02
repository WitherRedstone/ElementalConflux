//package com.chinaex123.elemental_conflux.data;
//
//import com.chinaex123.elemental_conflux.common.init.ECItems;
//import net.minecraft.core.HolderLookup;
//import net.minecraft.data.PackOutput;
//import net.minecraft.data.recipes.RecipeCategory;
//import net.minecraft.data.recipes.RecipeOutput;
//import net.minecraft.data.recipes.RecipeProvider;
//import net.minecraft.data.recipes.ShapedRecipeBuilder;
//import net.minecraft.world.item.Items;
//import net.neoforged.neoforge.common.Tags;
//
//import java.util.concurrent.CompletableFuture;
//
//public class ModRecipesProvider extends RecipeProvider {
//
//    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
//        super(output, registries);
//    }
//
//    @Override
//    protected void buildRecipes(RecipeOutput output) {
//        craftingRecipes(output);
//    }
//
//    private void craftingRecipes(RecipeOutput output) {
//        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ECItems.ELEMENT_STAFF.get())
//                .pattern("CDC")
//                .pattern("BAB")
//                .pattern("CDC")
//                .define('A', Tags.Items.NETHER_STARS)
//                .define('B', Tags.Items.ENDER_PEARLS)
//                .define('C', Tags.Items.GEMS_AMETHYST)
//                .define('D', Tags.Items.GEMS_DIAMOND)
//                .unlockedBy(getHasName(Items.NETHER_STAR), has(Tags.Items.NETHER_STARS))
//                .unlockedBy(getHasName(Items.ENDER_EYE), has(Tags.Items.ENDER_PEARLS))
//                .unlockedBy(getHasName(Items.DIAMOND), has(Tags.Items.GEMS_DIAMOND))
//                .save(output);
//    }
//}
