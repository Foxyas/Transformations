package net.foxyas.transformations.renderer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.client.model.animate.SpringType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Objects;

public class TailedRenderer extends CustomRenderer {
    public record SpringConfig(SpringType springType, SpringType.Direction direction) {
        public static final Codec<SpringConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                SpringType.CODEC.fieldOf("spring_type").forGetter(SpringConfig::springType),
                SpringType.Direction.CODEC.fieldOf("direction").forGetter(SpringConfig::direction)
        ).apply(instance, SpringConfig::new));
    }

    public static final List<SpringConfig> DEFAULT_SPRINGS = List.of(
            new SpringConfig(SpringType.HEAVY_WEAK, SpringType.Direction.VERTICAL)
    );

    public static final MapCodec<TailedRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("model").forGetter(CustomRenderer::model),
            Identifier.CODEC.fieldOf("texture").forGetter(CustomRenderer::texture),
            SpringConfig.CODEC.listOf()
                    .optionalFieldOf("springs", DEFAULT_SPRINGS)
                    .forGetter(TailedRenderer::springs),
            Codec.BOOL.optionalFieldOf("apply_drag", true).forGetter(TailedRenderer::applyDrag),
            Codec.BOOL.optionalFieldOf("apply_flying_scale", true).forGetter(TailedRenderer::applyFlyingScale)
    ).apply(instance, TailedRenderer::new));

    private final List<SpringConfig> springs;
    private final boolean applyDrag;
    private final boolean applyFlyingScale;

    public TailedRenderer(
            Identifier model,
            Identifier texture,
            List<SpringConfig> springs,
            boolean applyDrag,
            boolean applyFlyingScale
    ) {
        super(model, texture);
        this.springs = List.copyOf(Objects.requireNonNull(springs, "springs"));
        this.applyDrag = applyDrag;
        this.applyFlyingScale = applyFlyingScale;
    }

    public TailedRenderer(Identifier model, Identifier texture) {
        this(model, texture, DEFAULT_SPRINGS, true, true);
    }

    public List<SpringConfig> springs() {
        return springs;
    }

    public boolean applyDrag() {
        return applyDrag;
    }

    public boolean applyFlyingScale() {
        return applyFlyingScale;
    }

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.TAILED.get(); // Ensure this registry entry exists
    }
}