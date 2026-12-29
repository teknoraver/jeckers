package dama;

// $VF: renamed from: o
final class ThreadVar {
	// $VF: renamed from: a java.lang.Thread
	private Thread thread;

	ThreadVar(Thread thread) {
		this.thread = thread;
	}

	// $VF: renamed from: a () java.lang.Thread
	final synchronized Thread get() {
		return thread;
	}

	// $VF: renamed from: a () void
	final synchronized void clear() {
		thread = null;
	}
}
