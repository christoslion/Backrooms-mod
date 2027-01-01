package io.github.backrooms.level0.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.Creature;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Draws any creature. Textures are "(name).png", plus "(name)_glow.png" for the parts that shine in the dark. */
final class CreatureRenderer extends MobRenderer<Mob, CreatureState, CreatureModel> {
    private final Identifier[] textures;

    /** One name per variant. The flags say which of them have a glowing layer. */
    CreatureRenderer(EntityRendererProvider.Context context, ModelLayerLocation shape, float shadow, String[] names, boolean[] glows) {
        super(context, new CreatureModel(context.bakeLayer(shape)), shadow);
        textures = new Identifier[names.length];
        for (int i = 0; i < names.length; i++) {
            textures[i] = texture(names[i]);
            if (glows[i]) addLayer(new Glow(this, i, names.length, texture(names[i] + "_glow")));
        }
    }

    private static Identifier texture(String name) {
        return BackroomsMod.id("textures/entity/" + name + ".png");
    }

    @Override
    public CreatureState createRenderState() {
        return new CreatureState();
    }

    @Override
    public void extractRenderState(Mob mob, CreatureState state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        state.variant = ((Creature) mob).variant();
        state.aggressive = mob.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(CreatureState state) {
        return textures[Math.min(state.variant, textures.length - 1)];
    }

    /** Full brightness, whatever the light. This is all anybody sees of a Smiler. */
    private static final class Glow extends EyesLayer<CreatureState, CreatureModel> {
        private final int variant, variants;
        private final RenderType type;

        Glow(CreatureRenderer parent, int variant, int variants, Identifier texture) {
            super(parent);
            this.variant = variant;
            this.variants = variants;
            this.type = RenderTypes.eyes(texture);
        }

        @Override
        public void submit(PoseStack poses, SubmitNodeCollector collector, int light, CreatureState state, float yRot, float xRot) {
            if (Math.min(state.variant, variants - 1) == variant) super.submit(poses, collector, light, state, yRot, xRot);
        }

        @Override
        public RenderType renderType() {
            return type;
        }
    }
}
