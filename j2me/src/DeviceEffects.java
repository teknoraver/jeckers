import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;

// Screen and vibration effects. This base class does nothing, for MIDP 1.0 phones.
class DeviceEffects {
	private static DeviceEffects instance;

	// Midp2Effects is only named here as a string, so MIDP 1.0 phones never load it
	static DeviceEffects getInstance() {
		if (instance == null) {
			instance = new DeviceEffects();
			String profiles = System.getProperty("microedition.profiles");
			if (profiles != null && profiles.indexOf("MIDP-2.") != -1)
				try {
					instance = (DeviceEffects)Class.forName("Midp2Effects").newInstance();
				} catch (Exception e) {
					e.printStackTrace();
				}
		}

		return instance;
	}

	void setFullScreen(Canvas canvas) {
	}

	void vibrate(Display display, int duration) {
	}

	void flashBacklight(Display display, int duration) {
	}
}
