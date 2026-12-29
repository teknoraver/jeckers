import java.io.IOException;
import java.util.Stack;
import java.util.Vector;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

// $VF: renamed from: h
class GameCanvas extends Canvas implements CommandListener {
	// $VF: renamed from: a j[]
	protected Square[] currentMove;
	// $VF: renamed from: b e[]
	protected Player[] players;
	// $VF: renamed from: k int
	private int currentTeam = -1;
	// $VF: renamed from: l java.util.Vector
	private final Vector blackPieces = new Vector(12);
	// $VF: renamed from: m java.util.Vector
	private final Vector whitePieces = new Vector(12);
	// $VF: renamed from: n javax.microedition.lcdui.Command
	private final Command aboutCommand = new Command(Translations.translate("About…"), 1, 2);
	// $VF: renamed from: o javax.microedition.lcdui.Command
	private final Command endGameCommand = new Command(Translations.translate("End game"), 2, 1);
	// $VF: renamed from: c javax.microedition.lcdui.Image[]
	static Image[] images;
	// $VF: renamed from: p javax.microedition.lcdui.Image
	private static Image logo;
	// $VF: renamed from: q boolean
	private boolean gameOver;
	// $VF: renamed from: d boolean
	static final boolean unusedFlag = MainMenu.unusedFlag;
	// $VF: renamed from: s int
	private int squareSize;
	// $VF: renamed from: t int
	private int boardX;
	// $VF: renamed from: u int
	private int boardY;
	// $VF: renamed from: e int
	int viewDirection = 1;
	// $VF: renamed from: f int
	int viewOrigin;
	// $VF: renamed from: g j
	Square cursor;
	// $VF: renamed from: h j
	Square previousCursor;
	// $VF: renamed from: i j
	Square selected;
	// $VF: renamed from: j java.util.Stack
	Stack destinations;

	private GameCanvas() {
	}

	GameCanvas(int blackPlayerType, int whitePlayerType) {
		DeviceEffects.getInstance().setFullScreen(this);
		if (whitePlayerType == 1 && blackPlayerType != 1) {
			viewDirection = -1;
			viewOrigin = 7;
		}

		addCommand(endGameCommand);
		addCommand(aboutCommand);
		setCommandListener(this);
		players = new Player[3];
		switch (blackPlayerType) {
		case 0:
			players[0] = new CpuPlayer(-1);
			break;
		case 1:
			players[0] = new HumanPlayer(-1);
			break;
		case 2:
			players[0] = new BluetoothServerPlayer(-1);
		}

		switch (whitePlayerType) {
		case 0:
			players[2] = new CpuPlayer(1);
			break;
		case 1:
			players[2] = new HumanPlayer(1);
			break;
		case 2:
			players[2] = new BluetoothServerPlayer(1);
		}

		Square.board = new int[][]{
			{1, 3, 1, 3, 1, 3, 1, 3},
			{3, 1, 3, 1, 3, 1, 3, 1},
			{1, 3, 1, 3, 1, 3, 1, 3},
			{3, 0, 3, 0, 3, 0, 3, 0},
			{0, 3, 0, 3, 0, 3, 0, 3},
			{3, -1, 3, -1, 3, -1, 3, -1},
			{-1, 3, -1, 3, -1, 3, -1, 3},
			{3, -1, 3, -1, 3, -1, 3, -1}
		};
		Vector[] piecesByTeam = new Vector[]{blackPieces, new Vector(), whitePieces};

		for (int row = 0; row < 8; row++)
			for (int column = row & 1; column < 8; column += 2)
				piecesByTeam[Square.board[row][column] + 1].addElement(new Square(row, column));

		squareSize = Math.min(getWidth(), getHeight()) / 8;
		boardX = (getWidth() - (squareSize << 3)) / 2;
		boardY = (getHeight() - (squareSize << 3)) / 2;
		if (!loadImages(squareSize))
			showError(Translations.translate("Error"), Translations.translate("can't find a needed image file"));

		setupPlayers();
	}

	// $VF: renamed from: a () void
	final void startGame() {
		players[0].startTurn();
	}

	// $VF: renamed from: b () void
	void setupPlayers() {
		Player player = players[0];
		GameCanvas game = this;
		player.game = game;
		players[0].setPieces(blackPieces);
		player = players[2];
		game = this;
		player.game = game;
		players[2].setPieces(whitePieces);
	}

	protected void showNotify() {
	}

	protected void hideNotify() {
	}

	public void paint(Graphics graphics) {
		int newSizeOrX = Math.min(getWidth(), getHeight()) / 8;
		if (newSizeOrX != squareSize) {
			squareSize = newSizeOrX;
			images = null;
			loadImages(squareSize);
			repaint();
		} else {
			newSizeOrX = (getWidth() - (squareSize << 3)) / 2;
			int newBoardY = (getHeight() - (squareSize << 3)) / 2;
			if (newSizeOrX == boardX && newBoardY == boardY) {
				graphics.setColor(0, 0, 0);
				graphics.fillRect(graphics.getClipX(), graphics.getClipY(), graphics.getClipWidth(), graphics.getClipHeight());
				if (images != null)
					for (int row = Math.max(graphics.getClipY() - boardY, 0) / squareSize;
						row < Math.min((graphics.getClipY() + graphics.getClipHeight() - boardY) / squareSize, 8);
						row++
					)
						for (int column = Math.max(graphics.getClipX() - boardX, 0) / squareSize;
							column < Math.min((graphics.getClipX() + graphics.getClipWidth() - boardX) / squareSize, 8);
							column++
						) {
							Square square = new Square(viewOrigin + row * viewDirection, viewOrigin + column * viewDirection);
							Square squareCopy = square;
							graphics.drawImage(
								images[Square.getPiece(Square.board, squareCopy) + 2], column * squareSize + boardX, row * squareSize + boardY, 20
							);
							if (selected != null && square.equals(selected))
								for (int border = 0; border < squareSize / 10; border++) {
									graphics.setColor(0, 255, 0);
									graphics.drawRect(
										column * squareSize + border + boardX,
										row * squareSize + border + boardY,
										squareSize - (border << 1) - 1,
										squareSize - (border << 1) - 1
									);
								}
							else {
								if (destinations != null && selected != null)
									for (int index = 0; index < destinations.size(); index++)
										if (square.equals((Square)destinations.elementAt(index)))
											graphics.drawImage(images[6], column * squareSize + boardX, row * squareSize + boardY, 20);

								if (cursor != null && square.equals(cursor))
									for (int border = 0; border < squareSize / 10; border++) {
										graphics.setColor(255, 0, 0);
										graphics.drawRect(
											column * squareSize + border + boardX,
											row * squareSize + border + boardY,
											squareSize - (border << 1) - 1,
											squareSize - (border << 1) - 1
										);
									}
							}
						}
			} else {
				boardX = newSizeOrX;
				boardY = newBoardY;
				repaint();
			}
		}
	}

	protected void keyPressed(int keyCode) {
		if (!gameOver && players[currentTeam + 1] instanceof HumanPlayer)
			((HumanPlayer)players[currentTeam + 1]).handleKey(keyCode);
	}

	// $VF: renamed from: a (int) void
	final void showWinner(int winner) {
		endGame();
		Alert alert = new Alert(Translations.translate("End game"), Translations.translate((winner == -1 ? "Black" : "White") + " player won!"), null, AlertType.INFO);
		alert.setTimeout(-2);
		Jeckers.getDisplay().setCurrent(alert, MainMenu.getInstance());
	}

	// $VF: renamed from: a (j[]) void
	void makeMove(Square[] move) {
		if (!gameOver)
			if (move == null)
				showWinner(-currentTeam);
			else {
				Square from;
				Square to;
				label49: {
					label56: {
						from = move[0];
						to = move[1];
						Square squareCopy = from;
						Vector pieces = players[Square.getTeam(Square.board, squareCopy) + 1].pieces;
						Square toCopy = to;
						Square fromCopy = from;
						Square.movePiece(Square.board, fromCopy, toCopy);
						pieces.removeElement(from);
						pieces.addElement(to);
						players[currentTeam + 1].capturingPiece = null;
						if (to.row == 0) {
							squareCopy = to;
							if (Square.getPiece(Square.board, squareCopy) == -1)
								break label56;
						}

						if (to.row != 7)
							break label49;

						squareCopy = to;
						if (Square.getPiece(Square.board, squareCopy) != 1)
							break label49;
					}

					Square toCopy = to;
					to.setPiece(Square.getPiece(Square.board, toCopy) << 1);
					DeviceEffects.getInstance().vibrate(Jeckers.getDisplay(), 333);
				}

				Square captured = to;
				if (Square.rowDistance(from, captured) == 2) {
					Square toCopy = to;
					captured = Square.middleSquare(from, toCopy);
					Player opponent = players[1 - currentTeam];
					Vector opponentPieces = opponent.pieces;
					captured.setPiece(0);
					opponentPieces.removeElement(captured);
					repaintSquare(captured);
					Square landing = to;
					if (Square.canCapture(Square.board, landing))
						players[currentTeam + 1].capturingPiece = to;

					DeviceEffects.getInstance().flashBacklight(Jeckers.getDisplay(), 333);
				}

				selected = cursor = previousCursor = null;
				repaintSquare(from);
				repaintSquare(to);
				if (destinations != null)
					while (!destinations.empty())
						repaintSquare((Square)destinations.pop());

				destinations = null;
				Player player = players[currentTeam + 1];
				players[1 - currentTeam].opponentMoved(move);
				currentTeam = player.canContinueCapture() ? currentTeam : -currentTeam;
				Player nextPlayer = players[currentTeam + 1];
				nextPlayer.startTurn();
			}
	}

	// $VF: renamed from: a (j, boolean) void
	final void selectSquare(Square square, boolean select) {
		Square previous = selected;
		if (select) {
			selected = square;
			if (previous != null)
				repaintSquare(previous);

			repaintSquare(selected);
		} else {
			selected = null;
			if (previous != null)
				repaintSquare(previous);
		}
	}

	// $VF: renamed from: a (j) void
	final void repaintSquare(Square square) {
		repaint(
			(viewOrigin + square.column * viewDirection) * squareSize + boardX,
			(viewOrigin + square.row * viewDirection) * squareSize + boardY,
			squareSize,
			squareSize
		);
	}

	// $VF: renamed from: a (java.lang.String, java.lang.String) void
	final void showError(String title, String message) {
		closePlayers();
		gameOver = true;
		Jeckers.getDisplay().setCurrent(new Alert(title, message, null, AlertType.ERROR), MainMenu.getInstance());
	}

	// $VF: renamed from: c () void
	void endGame() {
		closePlayers();
		gameOver = true;
		Jeckers.getDisplay().setCurrent(MainMenu.getInstance());
	}

	// $VF: renamed from: d () void
	private void closePlayers() {
		if (!gameOver && players != null) {
			if (players[0] != null)
				players[0].close();

			if (players[2] != null)
				players[2].close();

			players = null;
		}
	}

	// $VF: renamed from: b (int) void
	final void setLevel(int level) {
		level = (level << 1) - 1;
		if (players[0] instanceof CpuPlayer)
			((CpuPlayer)players[0]).setSearchDepth(level);

		if (players[2] instanceof CpuPlayer)
			((CpuPlayer)players[2]).setSearchDepth(level);

		Jeckers.getDisplay().setCurrent(this);
	}

	public void commandAction(Command command, Displayable displayable) {
		if (command == endGameCommand)
			endGame();
		else
			if (command == aboutCommand) {
				Alert alert = new Alert("Jeckers", Translations.translate("Jeckers - A J2ME Checkers by Openjlabs.com"), logo, AlertType.INFO);
				alert.setTimeout(-2);
				Jeckers.getDisplay().setCurrent(alert);
			}
	}

	// $VF: renamed from: c (int) boolean
	private static boolean loadImages(int size) {
		if (images != null)
			return true;

		try {
			images = new Image[]{
				Image.createImage("/damanera.png"),
				Image.createImage("/pedinanera.png"),
				Image.createImage("/nero.png"),
				Image.createImage("/pedinabianca.png"),
				Image.createImage("/damabianca.png"),
				Image.createImage("/bianco.png"),
				Image.createImage("/muovibile.png"),
				null,
				null,
				null
			};
			logo = Image.createImage("/jeckers.png");
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}

		images[7] = images[1];
		images[9] = images[3];
		Image background = images[2];

		for (int index = 0; index < 7; index++)
			if (index != 5)
				images[index] = scaleImage(images[index], size, background);
			else
				images[5] = scaleImage(images[5], size, null);

		return true;
	}

	// $VF: renamed from: a (javax.microedition.lcdui.Image, int, javax.microedition.lcdui.Image) javax.microedition.lcdui.Image
	static Image scaleImage(Image image, int size, Image background) {
		int width = image.getWidth();
		int height = image.getHeight();
		Image stretched = Image.createImage(size, height);
		Graphics graphics = stretched.getGraphics();
		int step = (width << 16) / size;
		int position = step / 2;
		if (background != null) {
			Image composite = Image.createImage(width, height);
			Graphics compositeGraphics = composite.getGraphics();
			compositeGraphics.drawImage(background, 0, 0, 20);
			compositeGraphics.drawImage(image, 0, 0, 20);
			image = composite;
		}

		for (int x = 0; x < size; x++) {
			graphics.setClip(x, 0, 1, height);
			graphics.drawImage(image, x - (position >> 16), 0, 20);
			position += step;
		}

		Image result = Image.createImage(size, size);
		graphics = result.getGraphics();
		step = (height << 16) / size;
		position = step / 2;

		for (int y = 0; y < size; y++) {
			graphics.setClip(0, y, size, 1);
			graphics.drawImage(stretched, 0, y - (position >> 16), 20);
			position += step;
		}

		return Image.createImage(result);
	}
}
