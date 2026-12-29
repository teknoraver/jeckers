package dama;

// $VF: renamed from: n
public abstract class SwingWorker {
	// $VF: renamed from: a java.lang.Object
	private Object value;
	// $VF: renamed from: a o
	ThreadVar threadVar;

	// $VF: renamed from: c () java.lang.Object
	private synchronized Object getValue() {
		return value;
	}

	// $VF: renamed from: a (java.lang.Object) void
	final synchronized void setValue(Object value) {
		this.value = value;
	}

	// $VF: renamed from: a () java.lang.Object
	public abstract Object construct();

	// $VF: renamed from: b () java.lang.Object
	public final Object get() {
		Thread thread;
		while ((thread = threadVar.get()) != null)
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return null;
			}

		return getValue();
	}

	public SwingWorker() {
		FinishedRunnable doFinished = new FinishedRunnable();
		ConstructRunnable doConstruct = new ConstructRunnable(this, doFinished);
		new Thread(doConstruct);
		threadVar = new ThreadVar(new Thread(doConstruct));
	}

	// $VF: renamed from: a () void
	public final void start() {
		Thread thread = threadVar.get();
		if (thread != null)
			thread.start();
	}
}
