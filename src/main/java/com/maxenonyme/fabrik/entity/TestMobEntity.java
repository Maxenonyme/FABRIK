package com.maxenonyme.fabrik.entity;

import com.maxenonyme.fabrik.entity.ik.IKController;
import com.maxenonyme.fabrik.entity.ik.IKLeg;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TestMobEntity extends PathfinderMob implements GeoEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final IKController ikController;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.test_mob.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.test_mob.walk");

    public TestMobEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.ikController = buildIKController();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 2.0));
        this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0, 6.0f, 2.0f));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    private IKController buildIKController() {
        IKController c = new IKController();

        float thighLen = 0.8125f;
        float calfLen  = 0.75f;

        float ph0 = 0f;
        float phP = (float) Math.PI;

        c.addLeg(new IKLeg("legs_left_forward",  "foot",
            thighLen, calfLen, new Vec3( 0.0625, 1.5625, -0.375), ph0));

        c.addLeg(new IKLeg("legs_right_forward", "foot2",
            thighLen, calfLen, new Vec3(-0.375,  1.5,    -0.375), phP));

        c.addLeg(new IKLeg("legs_left_back",     "foot3",
            thighLen, calfLen, new Vec3(-0.375,  1.5,     0.375), phP));

        c.addLeg(new IKLeg("legs_right_back",    "foot4",
            thighLen, calfLen, new Vec3( 0.03,   1.5,     0.344), ph0));

        return c;
    }

    public IKController getIKController() {
        return ikController;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH,     20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.FOLLOW_RANGE,   16.0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "locomotion", 5, state -> {
            if (state.isMoving()) {
                state.getController().setAnimation(WALK_ANIM);
            } else {
                state.getController().setAnimation(IDLE_ANIM);
            }
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
