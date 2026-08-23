package com.github.wolfshotz.wyrmroost.entities.dragon.helpers.ai.goals;

import com.github.wolfshotz.wyrmroost.WRConfig;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class MoveToHomeGoal extends Goal
{
    private int time;
    private final AbstractDragonEntity dragon;
    private static final int TIME_UNTIL_TELEPORT = 600; // 30 seconds

    public MoveToHomeGoal(AbstractDragonEntity creatureIn)
    {
        this.dragon = creatureIn;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse()
    {
        return dragon.getHomePos().isPresent() && !dragon.isWithinRestriction();
    }

    @Override
    public void start()
    {
        dragon.stopInPlace();
    }

    @Override
    public void stop()
    {
        this.time = 0;
    }

    @Override
    public void tick()
    {
        int sq = WRConfig.homeRadius * WRConfig.homeRadius;
        Vec3 home = Vec3.atBottomCenterOf(dragon.getRestrictCenter());

        time++;
        if (dragon.distanceToSqr(home) > sq + 35 || time >= TIME_UNTIL_TELEPORT)
        {
            // Home block may have been removed since it was set; try to relocate it to solid
            // ground before teleporting - scan down from the home Y, falling back to a scan
            // from the build height ceiling if that column is entirely empty.
            if (isEmptyAt(dragon.getRestrictCenter()))
            {
                BlockPos.MutableBlockPos mutablePos = dragon.getRestrictCenter().mutable();
                while (isEmptyAt(mutablePos) && mutablePos.getY() > dragon.level().getMinBuildHeight())
                    mutablePos.move(0, -1, 0);

                if (isEmptyAt(mutablePos))
                {
                    mutablePos.setY(dragon.level().getMaxBuildHeight());
                    while (isEmptyAt(mutablePos) && mutablePos.getY() > dragon.level().getMinBuildHeight())
                        mutablePos.move(0, -1, 0);
                }

                if (!isEmptyAt(mutablePos)) dragon.setHomePos(mutablePos.immutable());
            }

            if (!isEmptyAt(dragon.getRestrictCenter()))
            {
                dragon.trySafeTeleport(dragon.getRestrictCenter().above());
                return;
            }
            else time = 0; // home is still unrecoverable (e.g. whole column is air) - stop retrying this cycle
        }

        BlockPos movePos;
        // dragon.random is a protected LivingEntity field; this class isn't an Entity subtype,
        // so use dragon.level().getRandom() instead of reading it directly.
        if (dragon.getNavigation().isDone() && (movePos = RandomPos.generateRandomPosTowardDirection(dragon, WRConfig.homeRadius, dragon.level().getRandom(), dragon.getRestrictCenter())) != null)
            dragon.getNavigation().moveTo(movePos.getX(), movePos.getY(), movePos.getZ(), 1.1);
    }

    private boolean isEmptyAt(BlockPos pos)
    {
        return dragon.level().getBlockState(pos).getCollisionShape(dragon.level(), pos).isEmpty();
    }
}
