package dev.beryllium.core;

import java.util.concurrent.CancellationException;
import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;

/**
 * One fixed shape per feature. Only checkout and return touch the arena under the lock;
 * sampling and nested calls run outside it. Callers must completely overwrite each grid.
 */
public final class DensityScratch {
	private final DensityBufferPool arena = new DensityBufferPool(0);
	private final int size;
	private final int channels;
	private final int limit;
	private int active, peak;
	private long peakBytes, activeBytes;
	private long calls, nanos, hits, fallbacks, cancellations, failures;

	public DensityScratch(int size, int channels, int limit) {
		if (size <= 0 || channels <= 0 || limit <= 0) throw new IllegalArgumentException("Invalid scratch dimensions");
		this.size = size;
		this.channels = channels;
		this.limit = limit;
	}

	public void run(Consumer<Scope> task) {
		var scope = new Scope();
		long start = System.nanoTime();
		Throwable failure = null;
		try {
			task.accept(scope);
		} catch (RuntimeException | Error error) {
			failure = error;
			throw error;
		} finally {
			finish(scope, start, failure);
		}
	}

	public final class Scope {
		private Thread owner = Thread.currentThread();
		private ScopedDensityBuffer[] buffers;
		private int next;
		private long bytes;

		private Scope() {}

		/** Reserve the whole batch or take the ordinary allocation path without queuing. */
		public boolean tryAcquire() {
			if (owner != Thread.currentThread() || buffers != null) return false;
			return acquire(this);
		}

		/** A borrow is valid only inside the synchronous task that requested it. */
		public DensityBuffer next(int requestedSize) {
			if (owner != Thread.currentThread() || buffers == null || requestedSize != size || next == channels) {
				return null;
			}
			return buffers[next++];
		}
	}

	private synchronized boolean acquire(Scope scope) {
		if (active == limit) return false;
		scope.buffers = new ScopedDensityBuffer[channels];
		active++;
		for (int i = 0; i < channels; i++) {
			var buffer = arena.acquire(size);
			scope.buffers[i] = buffer;
			long bytes = (long) buffer.capacity() * Float.BYTES;
			scope.bytes += bytes;
			activeBytes += bytes;
		}
		// No mixed sizes, eviction or other arena users: only a new high-water mark grows it.
		if (active > peak) {
			peak = active;
			peakBytes = activeBytes;
		} else {
			hits++;
		}
		return true;
	}

	private synchronized void finish(Scope scope, long start, Throwable failure) {
		scope.owner = null;
		if (scope.buffers == null) {
			fallbacks++;
		} else {
			for (var buffer : scope.buffers) {
				if (buffer != null) buffer.close();
			}
			scope.buffers = null;
			active--;
			activeBytes -= scope.bytes;
		}
		if (failure instanceof CancellationException) cancellations++;
		else if (failure != null) failures++;
		calls++;
		nanos += System.nanoTime() - start;
	}

	/** Bytes count float capacity, including Minecraft's padding, excluding object headers. */
	public synchronized Stats stats() {
		return new Stats(calls, nanos, active, peak, hits, fallbacks, cancellations, failures,
			peakBytes, peakBytes - activeBytes);
	}

	public record Stats(long calls, long nanos, int active, int peak, long hits, long fallbacks,
			long cancellations, long failures, long peakBytes, long idleBytes) {}
}
