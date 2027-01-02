package io.github.backrooms.level0.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * One model class for every creature. It moves whatever parts a shape happens to have: head, arms,
 * two or four legs, wings, or a pile of limbs.
 */
final class CreatureModel extends EntityModel<CreatureState> {
    private static final float DEGREES = (float) Math.PI / 180.0F;
    private static final int LIMBS = 9;

    private final @Nullable ModelPart head, armL, armR, legL, legR, backL, backR, wingL, wingR, tail;
    private final ModelPart[] limbs;

    CreatureModel(ModelPart root) {
        super(root);
        head = part("head");
        armL = part("arm_l");
        armR = part("arm_r");
        legL = part("leg_l");
        legR = part("leg_r");
        backL = part("leg_bl");
        backR = part("leg_br");
        wingL = part("wing_l");
        wingR = part("wing_r");
        tail = part("tail");
        limbs = part("limb0") == null ? new ModelPart[0] : new ModelPart[LIMBS];
        for (int i = 0; i < limbs.length; i++) limbs[i] = root.getChild("limb" + i);
    }

    private @Nullable ModelPart part(String name) {
        return root.hasChild(name) ? root.getChild(name) : null;
    }

    @Override
    public void setupAnim(CreatureState state) {
        // Puts every part back where its shape defines it.
        super.setupAnim(state);
        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.1F * state.walkAnimationSpeed;
        float idle = Mth.sin(state.ageInTicks * 0.06F);
        turn(head, state.xRot * DEGREES, state.yRot * DEGREES, 0.0F);
        // Diagonal pairs, for two legs as well as four.
        turn(legL, swing, 0.0F, 0.0F);
        turn(legR, -swing, 0.0F, 0.0F);
        turn(backL, -swing, 0.0F, 0.0F);
        turn(backR, swing, 0.0F, 0.0F);
        float reach = state.aggressive ? -1.35F : 0.0F;
        turn(armL, -swing * 0.8F + reach + idle * 0.05F, 0.0F, -0.05F - idle * 0.03F);
        turn(armR, swing * 0.8F + reach - idle * 0.05F, 0.0F, 0.05F + idle * 0.03F);
        float flap = Mth.sin(state.ageInTicks * 1.3F) * 0.9F;
        turn(wingL, 0.0F, 0.0F, -flap);
        turn(wingR, 0.0F, 0.0F, flap);

        turn(tail, 0.0F, Mth.sin(state.ageInTicks * 0.22F) * (0.18F + Math.min(state.walkAnimationSpeed, 1.0F) * 0.4F), 0.0F);

        // Dormant limbs barely twitch, awake ones thrash.
        float unrest = state.variant == 1 ? 0.04F : 0.25F + state.walkAnimationSpeed * 0.6F;
        for (int i = 0; i < limbs.length; i++) {
            float phase = state.ageInTicks * (state.variant == 1 ? 0.05F : 0.35F) + i * 2.1F;
            turn(limbs[i], Mth.cos(phase) * unrest, 0.0F, Mth.sin(phase) * unrest);
        }
    }

    private static void turn(@Nullable ModelPart part, float x, float y, float z) {
        if (part == null) return;
        part.xRot += x;
        part.yRot += y;
        part.zRot += z;
    }
}
