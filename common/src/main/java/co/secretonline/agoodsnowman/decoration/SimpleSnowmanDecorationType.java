package co.secretonline.agoodsnowman.decoration;

import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecoration;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecorationType;
import co.secretonline.agoodsnowman.helper.SnowmanInteractionHit;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class SimpleSnowmanDecorationType implements SnowmanDecorationType<SimpleSnowmanDecorationType.SimpleSnowmanDecoration> {
	private final ItemPredicate itemPredicate;
	private final Identifier modelIdentifier;
	private final DecorationPlacement.RotationGetter rotationGetter;
	private final MapCodec<SimpleSnowmanDecoration> decorationCodec;

	public SimpleSnowmanDecorationType(ItemPredicate itemPredicate, Identifier modelIdentifier) {
		this(itemPredicate, modelIdentifier, DecorationPlacement::facingOut);
	}

	public SimpleSnowmanDecorationType(ItemPredicate itemPredicate, Identifier modelIdentifier, DecorationPlacement.RotationGetter rotationGetter) {
		this.itemPredicate = itemPredicate;
		this.modelIdentifier = modelIdentifier;
		this.rotationGetter = rotationGetter;
		this.decorationCodec = ItemStack.CODEC.fieldOf("item")
			.xmap(item -> new SimpleSnowmanDecoration(this, item), SimpleSnowmanDecoration::item);
	}

	@Override
	public Optional<DecorationPlacement> tryPlaceItem(ItemStack item, SnowmanInteractionHit hit) {
		if (itemPredicate.test(item)) {
			return Optional.of(DecorationPlacement.from(hit, new SimpleSnowmanDecoration(this, item.copyWithCount(1)), rotationGetter));
		}
		return Optional.empty();
	}

	@Override
	public MapCodec<SimpleSnowmanDecoration> getMapCodec() {
		return this.decorationCodec;
	}

	public record SimpleSnowmanDecoration(SimpleSnowmanDecorationType type, ItemStack item) implements SnowmanDecoration {

		@Override
		public ItemStack getDrop() {
			return item;
		}

		@Override
		public Identifier getModelIdentifier() {
			return type.modelIdentifier;
		}

		@Override
		public SimpleSnowmanDecoration copy() {
			return new SimpleSnowmanDecoration(type, item.copy());
		}

		@Override
		public SnowmanDecorationType<SimpleSnowmanDecoration> getDecorationType() {
			return type;
		}
	}
}
