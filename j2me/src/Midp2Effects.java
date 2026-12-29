import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;

// The only class that calls MIDP 2.0 methods. Loaded by name from DeviceEffects.
public final class Midp2Effects extends DeviceEffects {
	public Midp2Effects() {
	}

	final void setFullScreen(Canvas canvas) {
		canvas.setFullScreenMode(true);
	}

	final void vibrate(Display display, int duration) {
		display.vibrate(duration);
	}

	final void flashBacklight(Display display, int duration) {
		display.flashBacklight(duration);
	}
}
