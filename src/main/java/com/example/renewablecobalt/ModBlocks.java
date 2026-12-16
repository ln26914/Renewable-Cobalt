package com.example.renewablecobalt;

import com.example.renewablecobalt.block.BuddingCobaltBlock;
import com.example.renewablecobalt.block.CobaltBudBlock;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The fully grown cluster is tconstruct:cobalt_cluster (see BuddingCobaltBlock).
 * Mirrors vanilla amethyst: same hardness (1.5), same sounds, same bud sizes/light levels.
 * The two full blocks are piston-pushable; the buds are not (CobaltBudBlock).
 * The Cobalt Cluster is Tinkers' Construct's own tconstruct:cobalt_cluster.
 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, RenewableCobalt.MODID);

    public static final RegistryObject<Block> COBALT_CRYSTAL_BLOCK = withItem("cobalt_crystal_block",
            () -> new AmethystBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE).strength(1.5F)
                    .sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> BUDDING_COBALT_CRYSTAL_BLOCK = withItem("budding_cobalt_crystal_block",
            () -> new BuddingCobaltBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE).randomTicks().strength(1.5F)
                    .sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> SMALL_COBALT_BUD = withItem("small_cobalt_bud",
            () -> new CobaltBudBlock(3, 4, bud(SoundType.SMALL_AMETHYST_BUD, 1)));
    public static final RegistryObject<Block> MEDIUM_COBALT_BUD = withItem("medium_cobalt_bud",
            () -> new CobaltBudBlock(4, 3, bud(SoundType.MEDIUM_AMETHYST_BUD, 2)));
    public static final RegistryObject<Block> LARGE_COBALT_BUD = withItem("large_cobalt_bud",
            () -> new CobaltBudBlock(5, 3, bud(SoundType.LARGE_AMETHYST_BUD, 4)));

    private static BlockBehaviour.Properties bud(SoundType sound, int light) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                .forceSolidOn().noOcclusion().sound(sound).strength(1.5F)
                .lightLevel(state -> light);
    }

    private static RegistryObject<Block> withItem(String name, Supplier<Block> block) {
        RegistryObject<Block> reg = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(reg.get(), new Item.Properties()));
        return reg;
    }
}
