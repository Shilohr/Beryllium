package dev.beryllium.worldgen;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** One cursor per fixed list in a feature invocation. The loops never overlap. */
public final class FeatureCursor implements Iterator<Object> {
	private static final Class<?> SMALL = List.of(0).getClass();
	private static final Class<?> OTHER = List.of().getClass();
	private final List<?> source;
	private final Object[] entries;
	private int index;

	public FeatureCursor(List<?> source) {
		this.source = source;
		entries = source.toArray();
	}

	public static boolean immutable(List<?> list) {
		return list.getClass() == SMALL || list.getClass() == OTHER;
	}

	public boolean matches(List<?> entries) {
		return source == entries;
	}

	public FeatureCursor rewind() {
		index = 0;
		return this;
	}

	@Override
	public boolean hasNext() {
		return index < entries.length;
	}

	@Override
	public Object next() {
		if (!hasNext()) throw new NoSuchElementException();
		return entries[index++];
	}
}
