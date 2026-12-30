package co.secretonline.agoodsnowman.helper;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.function.Function;

public class EnumMapCodecGenerator<T extends Enum<T> & StringRepresentable> {
	private final Class<T> clazz;
	private final T[] values;
	private final Codec<@NonNull T> codec;

	public EnumMapCodecGenerator(Class<T> clazz) {
		this.clazz = clazz;

		Method valuesMethod;
		try {
			valuesMethod = this.clazz.getMethod("values");
		} catch (NoSuchMethodException e) {
			throw new RuntimeException("Unable to find values method on Enum", e);
		}

		try {
			//noinspection unchecked
			this.values = (T[]) valuesMethod.invoke(null);
		} catch (IllegalAccessException | InvocationTargetException e) {
			throw new RuntimeException("Unable to invoke values method on Enum", e);
		}
		this.codec = StringRepresentable.fromEnum(() -> this.values);
	}

	public <U> MapCodec<EnumMap<T, U>> of(Codec<U> entryCodec) {
		return Codec.simpleMap(codec, entryCodec, StringRepresentable.keys(values))
			.xmap(map -> {
				EnumMap<T, U> enumMap = new EnumMap<>(clazz);
				enumMap.putAll(map);
				return enumMap;
			}, Function.identity());
	}
}
