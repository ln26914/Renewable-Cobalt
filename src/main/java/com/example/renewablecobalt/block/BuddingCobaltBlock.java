package com.example.renewablecobalt.block;

import com.example.renewablecobalt.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.Util;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Port of vanilla BuddingAmethystBlock growth (1-in-5 random-tick chance). The final growth stage is
 * Tinkers' Construct's own tconstruct:cobalt_cluster, looked up by id at runtime.
 */
public class BuddingCobaltBlock extends AmethystBlock {
    public static final int GROWTH_CHANCE = 5;
    private static final ResourceLocation TCON_CLUSTER = new ResourceLocation("tconstruct", "cobalt_cluster");
    private static final Direction[] DIRECTIONS = Direction.values();

    public BuddingCobaltBlock(Properties props) {
        super(props);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(GROWTH_CHANCE) != 0) return;

        Direction dir = Util.getRandom(DIRECTIONS, random);
        BlockPos target = pos.relative(dir);
        BlockState existing = level.getBlockState(target);
        Block next = null;

        if (canClusterGrowAtState(existing)) {
            next = ModBlocks.SMALL_COBALT_BUD.get();
        } else if (facing(existing, ModBlocks.SMALL_COBALT_BUD.get(), dir)) {
            next = ModBlocks.MEDIUM_COBALT_BUD.get();
        } else if (facing(existing, ModBlocks.MEDIUM_COBALT_BUD.get(), dir)) {
            next = ModBlocks.LARGE_COBALT_BUD.get();
        } else if (facing(existing, ModBlocks.LARGE_COBALT_BUD.get(), dir)) {
            next = ForgeRegistries.BLOCKS.containsKey(TCON_CLUSTER)
                    ? ForgeRegistries.BLOCKS.getValue(TCON_CLUSTER) : null;
        }
        if (next == null) return;

        BlockState grown = next.defaultBlockState();
        if (grown.hasProperty(BlockStateProperties.FACING)) {
            grown = grown.setValue(BlockStateProperties.FACING, dir);
        }
        if (grown.hasProperty(BlockStateProperties.WATERLOGGED)) {
            grown = grown.setValue(BlockStateProperties.WATERLOGGED, existing.getFluidState().getType() == Fluids.WATER);
        }
        level.setBlockAndUpdate(target, grown);
    }

    private static boolean facing(BlockState s, Block block, Direction dir) {
        return s.is(block) && s.getValue(BlockStateProperties.FACING) == dir;
    }

    public static boolean canClusterGrowAtState(BlockState state) {
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8);
    }
}
