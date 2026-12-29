import javax.bluetooth.UUID;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;

public final class Jeckers extends MIDlet {
	// $VF: renamed from: a javax.bluetooth.UUID
	static final UUID serviceUuid = new UUID("5261766549734E6F74414372696D6521", false);
	// $VF: renamed from: b javax.microedition.lcdui.Display
	private static Display display;
	// $VF: renamed from: c Jeckers
	private static Jeckers instance;

	public Jeckers() {
		instance = this;
		display = Display.getDisplay(this);

		try {
			byte[] language;
			RecordStore store = RecordStore.openRecordStore("language", false);
			if (store.getNumRecords() > 0 && (language = store.getRecord(1)).length == 2)
				Translations.setLanguage(new String(language));

			store.closeRecordStore();
		} catch (RecordStoreException e) {
			e.printStackTrace();
		}
	}

	public final void startApp() {
		if (display.getCurrent() == null)
			display.setCurrent(MainMenu.getInstance());
	}

	// $VF: renamed from: a () Jeckers
	static Jeckers getInstance() {
		return instance;
	}

	// $VF: renamed from: b () javax.microedition.lcdui.Display
	static Display getDisplay() {
		return display;
	}

	public final void pauseApp() {
	}

	public final void destroyApp(boolean unconditional) {
	}
}
