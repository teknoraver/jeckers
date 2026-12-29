package dama;

import javax.swing.SwingUtilities;

// $VF: renamed from: g
final class ConstructRunnable implements Runnable {
	// $VF: renamed from: a java.lang.Runnable
	// $VF: synthetic field
	private Runnable doFinished;
	// $VF: renamed from: a n
	// $VF: synthetic field
	private SwingWorker worker;

	ConstructRunnable(SwingWorker worker, Runnable doFinished) {
		this.worker = worker;
		this.doFinished = doFinished;
	}

	// $VF: renamed from: run () void
	@Override
	public final void run() {
		try {
			SwingWorker targetWorker = worker;
			Object result = worker.construct();
			Object unused = null;
			targetWorker.setValue(result);
		} finally {
			worker.threadVar.clear();
		}

		SwingUtilities.invokeLater(doFinished);
	}
}
