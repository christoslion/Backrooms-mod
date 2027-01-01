package io.github.backrooms.level0.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What {@link CreatureModel} and {@link CreatureRenderer} need to know about one creature in one frame. */
final class CreatureState extends LivingEntityRenderState {
    int variant;
    boolean aggressive;
}
