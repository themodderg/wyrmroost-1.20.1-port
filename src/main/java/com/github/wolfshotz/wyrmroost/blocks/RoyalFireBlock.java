package com.github.wolfshotz.wyrmroost.blocks;

import com.github.wolfshotz.wyrmroost.registry.WRBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fire lit by the Royal Red's breath weapon. Reimplements tick()/updateShape() instead of
 * inheriting them, since the vanilla versions hardcode replacement back to Blocks.FIRE.
 */
public class RoyalFireBlock extends FireBlock
{
    public RoyalFireBlock(BlockBehaviour.Properties properties)
    {
        super(properties);
    }

    public static BlockState getState(BlockGetter level, BlockPos pos)
    {
        return ((RoyalFireBlock) WRBlocks.ROYAL_FIRE.get()).getStateForPlacement(level, pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        return canSurvive(state, level, pos) ? withAge(getStateForPlacement(level, pos), state.getValue(AGE)) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        level.scheduleTick(pos, this, nextTickDelay(random));
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) return;

        if (!state.canSurvive(level, pos)) level.removeBlock(pos, false);

        BlockState below = level.getBlockState(pos.below());
        boolean fireSource = below.isFireSource(level, pos, Direction.UP);
        int age = state.getValue(AGE);

        if (!fireSource && level.isRaining() && isNearRain(level, pos) && random.nextFloat() < 0.2F + (float) age * 0.03F)
        {
            level.removeBlock(pos, false);
            return;
        }

        int newAge = Math.min(15, age + random.nextInt(3) / 2);
        if (age != newAge)
        {
            state = state.setValue(AGE, newAge);
            level.setBlock(pos, state, 4);
        }

        if (!fireSource)
        {
            if (!isValidFireLocation(level, pos))
            {
                BlockPos below2 = pos.below();
                if (!level.getBlockState(below2).isFaceSturdy(level, below2, Direction.UP) || age > 3)
                    level.removeBlock(pos, false);
                return;
            }

            if (age == 15 && random.nextInt(4) == 0 && !canCatchFire(level, pos.below(), Direction.UP))
            {
                level.removeBlock(pos, false);
                return;
            }
        }

        boolean increasedBurnout = level.getBiome(pos).is(BiomeTags.INCREASED_FIRE_BURNOUT);
        int burnoutOffset = increasedBurnout ? -50 : 0;
        tryCatchFire(level, pos.east(), 300 + burnoutOffset, random, age, Direction.WEST);
        tryCatchFire(level, pos.west(), 300 + burnoutOffset, random, age, Direction.EAST);
        tryCatchFire(level, pos.below(), 250 + burnoutOffset, random, age, Direction.UP);
        tryCatchFire(level, pos.above(), 250 + burnoutOffset, random, age, Direction.DOWN);
        tryCatchFire(level, pos.north(), 300 + burnoutOffset, random, age, Direction.SOUTH);
        tryCatchFire(level, pos.south(), 300 + burnoutOffset, random, age, Direction.NORTH);

        BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; ++dx)
        {
            for (int dz = -1; dz <= 1; ++dz)
            {
                for (int dy = -1; dy <= 4; ++dy)
                {
                    if (dx == 0 && dy == 0 && dz == 0) continue;

                    int odds = 100;
                    if (dy > 1) odds += (dy - 1) * 100;

                    scratch.setWithOffset(pos, dx, dy, dz);
                    int igniteOdds = getIgniteOdds(level, scratch);
                    if (igniteOdds <= 0) continue;

                    int chance = (igniteOdds + 40 + level.getDifficulty().getId() * 7) / (age + 30);
                    if (increasedBurnout) chance /= 2;

                    if (chance > 0 && random.nextInt(odds) <= chance && (!level.isRaining() || !isNearRain(level, scratch)))
                    {
                        int spawnAge = Math.min(15, age + random.nextInt(5) / 4);
                        level.setBlock(scratch, withAge(getStateForPlacement(level, scratch), spawnAge), 3);
                    }
                }
            }
        }
    }

    private void tryCatchFire(Level level, BlockPos pos, int odds, RandomSource random, int age, Direction face)
    {
        int flammability = level.getBlockState(pos).getFlammability(level, pos, face);
        if (random.nextInt(odds) >= flammability) return;

        BlockState state = level.getBlockState(pos);
        state.onCaughtFire(level, pos, face, (LivingEntity) null);
        if (random.nextInt(odds + 10) < 5 && !level.isRainingAt(pos))
        {
            int newAge = Math.min(age + random.nextInt(5) / 4, 15);
            level.setBlock(pos, withAge(getStateForPlacement(level, pos), newAge), 3);
        }
        else
        {
            level.removeBlock(pos, false);
        }
    }

    private boolean isValidFireLocation(BlockGetter level, BlockPos pos)
    {
        for (Direction direction : Direction.values())
            if (canCatchFire(level, pos.relative(direction), direction.getOpposite())) return true;
        return false;
    }

    private int getIgniteOdds(LevelReader level, BlockPos pos)
    {
        if (!level.isEmptyBlock(pos)) return 0;

        int odds = 0;
        for (Direction direction : Direction.values())
        {
            BlockState state = level.getBlockState(pos.relative(direction));
            odds = Math.max(state.getFireSpreadSpeed(level, pos.relative(direction), direction.getOpposite()), odds);
        }
        return odds;
    }

    private static BlockState withAge(BlockState state, int age)
    {
        return state.hasProperty(AGE) ? state.setValue(AGE, age) : state;
    }

    private static int nextTickDelay(RandomSource random)
    {
        return 30 + random.nextInt(10);
    }
}
