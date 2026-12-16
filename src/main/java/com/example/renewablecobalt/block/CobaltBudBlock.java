package com.example.renewablecobalt.block;

import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/** Small/medium/large cobalt bud. Like vanilla amethyst buds, a piston cannot move it (it breaks instead). */
public class CobaltBudBlock extends AmethystClusterBlock {
    public CobaltBudBlock(int height, int xzOffset, Properties props) {
        super(height, xzOffset, props);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.DESTROY; // use PushReaction.BLOCK if you'd rather pistons be blocked outright
    }
}
