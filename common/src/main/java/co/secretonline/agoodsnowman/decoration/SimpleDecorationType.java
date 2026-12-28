package co.secretonline.agoodsnowman.decoration;

import co.secretonline.agoodsnowman.decoration.core.Decoration;
import co.secretonline.agoodsnowman.decoration.core.DecorationType;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class SimpleDecorationType implements DecorationType<SimpleDecorationType.SimpleDecoration> {
	private final ItemPredicate itemPredicate;
	private final Identifier modelIdentifier;
	private final MapCodec<SimpleDecoration> decorationCodec;

	public SimpleDecorationType(ItemPredicate itemPredicate, Identifier modelIdentifier) {
		this.itemPredicate = itemPredicate;
		this.modelIdentifier = modelIdentifier;
		this.decorationCodec = ItemStack.CODEC.fieldOf("item")
			.xmap(item -> new SimpleDecoration(this, item), SimpleDecoration::item);
	}

	@Override
	public Optional<SimpleDecoration> fromItem(ItemStack item) {
		if (itemPredicate.test(item)) {
			return Optional.of(new SimpleDecoration(this, item.copyWithCount(1)));
		}
		return Optional.empty();
	}

	@Override
	public MapCodec<SimpleDecoration> getMapCodec() {
		return this.decorationCodec;
	}

	public record SimpleDecoration(SimpleDecorationType type, ItemStack item) implements Decoration {

		@Override
		public ItemStack getDrop() {
			return item;
		}

		@Override
		public Identifier getModelIdentifier() {
			return type.modelIdentifier;
		}

		@Override
		public DecorationType<SimpleDecoration> getDecorationType() {
			return type;
		}
	}
}
