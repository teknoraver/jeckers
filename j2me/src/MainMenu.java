import java.io.IOException;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.List;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;

// $VF: renamed from: f
public final class MainMenu extends Canvas implements CommandListener {
	// $VF: renamed from: b int
	private int selection;
	// $VF: renamed from: c javax.microedition.lcdui.Image
	private Image logoImage;
	// $VF: renamed from: d javax.microedition.lcdui.Image
	private Image whiteSquareImage;
	// $VF: renamed from: e javax.microedition.lcdui.Image
	private Image whitePieceImage;
	// $VF: renamed from: f javax.microedition.lcdui.Image
	private Image blackPieceImage;
	// $VF: renamed from: g javax.microedition.lcdui.Image
	private Image searchImage;
	// $VF: renamed from: h javax.microedition.lcdui.Image
	private Image waitImage;
	// $VF: renamed from: i f
	private static MainMenu instance;
	// $VF: renamed from: j javax.microedition.lcdui.Command
	private final Command backCommand = new Command(Translations.translate("Back"), 2, 1);
	// $VF: renamed from: k boolean
	private boolean choosingPlayer = true;
	// $VF: renamed from: l int
	private int level = 2;
	// $VF: renamed from: m int
	private int screen = 0;
	// $VF: renamed from: n java.lang.String[]
	private String[] menuItems;
	// $VF: renamed from: o javax.microedition.lcdui.Image[]
	private Image[] menuIcons;
	// $VF: renamed from: a boolean
	static final boolean unusedFlag = GameCanvas.unusedFlag;

	private MainMenu() {
		DeviceEffects.getInstance().setFullScreen(this);
		selection = 0;
		menuItems = new String[]{
			Translations.translate("SinglePlayer"),
			Translations.translate("MultiPlayer"),
			Translations.translate("Change language"),
			Translations.translate("About…"),
			Translations.translate("Exit")
		};

		try {
			whiteSquareImage = Image.createImage("/bianco.png");
			whitePieceImage = Image.createImage("/pedinabianca.png");
			blackPieceImage = Image.createImage("/pedinanera.png");
			logoImage = Image.createImage("/logo.png");
			waitImage = Image.createImage("/wait.png");
			searchImage = Image.createImage("/search.png");
			menuIcons = new Image[]{
				GameCanvas.scaleImage(whitePieceImage, 16, whiteSquareImage),
				GameCanvas.scaleImage(waitImage, 16, whiteSquareImage),
				Image.createImage("/lang.png"),
				Image.createImage("/info.png"),
				Image.createImage("/exit.png")
			};
		} catch (IOException e) {
			e.printStackTrace();
			Jeckers.getDisplay().setCurrent(new Alert(Translations.translate("Error"), Translations.translate("can't find a needed image file"), null, AlertType.ERROR));
		}

		addCommand(backCommand);
		setCommandListener(this);
	}

	public final void paint(Graphics graphics) {
		int width = getWidth();
		int height = getHeight();

		for (int x = graphics.getClipX(); x < graphics.getClipX() + graphics.getClipWidth(); x += whiteSquareImage.getWidth())
			for (int y = graphics.getClipY(); y < graphics.getClipY() + graphics.getClipHeight(); y += whiteSquareImage.getHeight())
				graphics.drawImage(whiteSquareImage, x, y, 20);

		graphics.setFont(Font.getFont(64, 1, 0));
		switch (screen) {
		case 0:
			int rowHeight = height / 10;
			int selectionOffset = selection * rowHeight;
			graphics.drawImage(whitePieceImage, getWidth() / 2 - 21, 5, 17);
			graphics.drawImage(logoImage, getWidth() / 2, 0, 17);
			graphics.drawImage(menuIcons[0], 0, height / 2 + selectionOffset, 20);

			for (int index = 0; index < menuItems.length; index++) {
				if (index == selection) {
					graphics.setColor(255, 255, 0);
					graphics.drawImage(menuIcons[index], width, height / 2 + rowHeight * index, 24);
				} else
					graphics.setColor(0, 0, 0);

				graphics.drawString(menuItems[index], width / 2, height / 2 + rowHeight * index, 17);
			}

			return;
		case 1:
			if (!choosingPlayer)
				graphics.setColor(255, 255, 0);
			else
				graphics.setColor(0, 0, 0);

			graphics.drawString(Translations.translate("Select level:"), width / 2, height / 2, 17);
			graphics.setFont(Font.getFont(64, 2, 8));
			if (level == 1)
				graphics.drawString(Translations.translate("Easy»"), width / 2, height / 2 + 20, 17);
			else if (level == 2)
				graphics.drawString(Translations.translate("«Medium»"), width / 2, height / 2 + 20, 17);
			else
				graphics.drawString(Translations.translate("«Difficult"), width / 2, height / 2 + 20, 17);

			Image pieceImage = selection == 0 ? blackPieceImage : whitePieceImage;

			for (int index = 1; index <= level; index++)
				graphics.drawImage(pieceImage, width / 4 * index, height / 4 * 3, 17);
		case 3:
			if (choosingPlayer)
				graphics.setColor(255, 255, 0);
			else
				graphics.setColor(0, 0, 0);

			graphics.drawString(Translations.translate("Select player:"), width / 2, 0, 17);
			graphics.setFont(Font.getFont(64, 2, 8));
			if (selection == 0) {
				graphics.drawString(Translations.translate("Current: Black"), width / 2, height / 4, 17);
				graphics.drawRect(1, height / 4 + 10, 48, 48);
			} else {
				graphics.drawRect(width - 49, height / 4 + 10, 48, 48);
				graphics.drawString(Translations.translate("Current: White"), width / 2, height / 4, 17);
			}

			graphics.drawImage(blackPieceImage, 0, height / 4 + 10, 20);
			graphics.drawImage(whitePieceImage, width, height / 4 + 10, 24);
			graphics.setColor(255, 255, 0);
			return;
		case 2:
			graphics.drawString(Translations.translate("Select mode:"), width / 2, 0, 17);
			graphics.drawImage(waitImage, 0, height / 2, 20);
			graphics.drawImage(searchImage, width, height / 2, 24);
			graphics.setFont(Font.getFont(64, 2, 0));
			if (selection == 0) {
				graphics.drawString(Translations.translate("Current: Server"), width / 2, 20, 17);
				graphics.setColor(255, 255, 0);
				graphics.drawRect(1, height / 2, 48, 48);
				return;
			}

			graphics.drawString(Translations.translate("Current: Client"), width / 2, 20, 17);
			graphics.setColor(255, 255, 0);
			graphics.drawRect(width - 49, height / 2, 48, 48);
			return;
		case 4:
			graphics.drawString(Translations.translate("Waiting…"), width / 2, 20, 17);
			graphics.drawImage(waitImage, width / 2, height / 2, 17);
		}
	}

	protected final void keyPressed(int keyCode) {
		label72:
		switch (getGameAction(keyCode)) {
		case 1:
			switch (screen) {
			case 0:
				selection = Math.max(--selection, 0);
				break label72;
			case 1:
				if (!choosingPlayer)
					choosingPlayer = true;
				break label72;
			default:
				return;
			}
		case 2:
			switch (screen) {
			case 1:
				if (!choosingPlayer) {
					level = Math.max(--level, 1);
					break label72;
				}
			case 2:
			case 3:
				selection = 0;
				break label72;
			default:
				return;
			}
		case 3:
		case 4:
		case 7:
		default:
			return;
		case 5:
			switch (screen) {
			case 1:
				if (!choosingPlayer) {
					level = Math.min(++level, 3);
					break label72;
				}
			case 2:
			case 3:
				selection = 1;
				break label72;
			default:
				return;
			}
		case 6:
			switch (screen) {
			case 0:
				selection = Math.min(++selection, 4);
				break label72;
			case 1:
				if (choosingPlayer)
					choosingPlayer = false;
				break label72;
			default:
				return;
			}
		case 8:
			label57:
			switch (screen) {
			case 0:
				switch (selection) {
				case 0:
					screen = 1;
					selection = 0;
					break label57;
				case 1:
					screen = 2;
					selection = 0;
					break label57;
				case 2:
					try {
						String[] languages = new String[]{"English", "Italiano", "Français", "Español", "Deutsch"};
						Image[] flags = new Image[]{
							Image.createImage("/en.png"),
							Image.createImage("/it.png"),
							Image.createImage("/fr.png"),
							Image.createImage("/es.png"),
							Image.createImage("/de.png")
						};
						List languageList = new List(Translations.translate("Select Language"), 3, languages, flags);
						languageList.setCommandListener(this);
						Jeckers.getDisplay().setCurrent(languageList);
					} catch (IOException e) {
						e.printStackTrace();
					}
					break label57;
				case 3:
					Alert alert = new Alert("Jeckers", Translations.translate("Jeckers - A J2ME Checkers by Openjlabs.com"), whitePieceImage, AlertType.INFO);
					alert.setTimeout(-2);
					Jeckers.getDisplay().setCurrent(alert);
					break label57;
				case 4:
					Jeckers.getInstance().notifyDestroyed();
				default:
					break label57;
				}
			case 1:
				GameCanvas game;
				if (selection == 0)
					game = new GameCanvas(1, 0);
				else
					game = new GameCanvas(0, 1);

				game.setLevel(level);
				Jeckers.getDisplay().setCurrent(game);
				game.startGame();
				break;
			case 2:
				if (selection == 0) {
					screen = 3;
					selection = 0;
				} else
					new BluetoothClientGame();
				break;
			case 3:
				screen = 4;
				if (selection == 0)
					new GameCanvas(1, 2).startGame();
				else
					new GameCanvas(2, 1).startGame();
				break;
			default:
				return;
			}
		}

		repaint();
	}

	// $VF: renamed from: a () f
	static MainMenu getInstance() {
		if (instance == null)
			instance = new MainMenu();
		else
			instance.screen = 0;

		return instance;
	}

	public final void commandAction(Command command, Displayable displayable) {
		if (command == backCommand) {
			screen = 0;
			repaint();
		} else
			if (command == List.SELECT_COMMAND) {
				String language;
				switch (((List)displayable).getSelectedIndex()) {
				case 1:
					language = "it";
					break;
				case 2:
					language = "fr";
					break;
				case 3:
					language = "es";
					break;
				case 4:
					language = "de";
					break;
				default:
					language = "en";
				}

				Translations.setLanguage(language);

				try {
					RecordStore store = RecordStore.openRecordStore("language", true);
					if (store.getNumRecords() > 0)
						store.setRecord(1, language.getBytes(), 0, 2);
					else
						store.addRecord(language.getBytes(), 0, 2);

					store.closeRecordStore();
				} catch (RecordStoreException e) {
					e.printStackTrace();
				}

				instance = null;
				Jeckers.getDisplay().setCurrent(getInstance());
			}
	}
}
