package dama;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.image.FilteredImageSource;
import java.util.Collection;
import java.util.LinkedList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

// $VF: renamed from: a
public class GameWindow extends JFrame implements ActionListener {
	// $VF: renamed from: a boolean
	private boolean disposed;
	// $VF: renamed from: a javax.swing.ImageIcon[]
	ImageIcon[] boardIcons;
	// $VF: renamed from: b javax.swing.ImageIcon[]
	private ImageIcon[] turnIcons;
	// $VF: renamed from: a javax.swing.JLabel
	private JLabel turnLabel;
	// $VF: renamed from: a javax.swing.JLabel[]
	private JLabel[] statsLabels;
	// $VF: renamed from: a javax.swing.JLabel[][]
	JLabel[][] squareLabels;
	// $VF: renamed from: a java.awt.image.BufferedImage[]
	private BufferedImage[] statsImages;
	// $VF: renamed from: a h[]
	Square[] currentMove;
	// $VF: renamed from: a int
	int currentTeam;
	// $VF: renamed from: b int
	int viewDirection = 1;
	// $VF: renamed from: c int
	int viewOrigin;
	// $VF: renamed from: a javax.swing.JPanel
	JPanel boardPanel;
	// $VF: renamed from: a k[]
	Player[] players;

	public GameWindow(Player blackPlayer, Player whitePlayer) {
		super("Partita");
		if (whitePlayer instanceof HumanPlayer && !(blackPlayer instanceof HumanPlayer)) {
			viewDirection = -1;
			viewOrigin = 7;
		}

		players = new Player[]{blackPlayer, null, whitePlayer};
		currentTeam = -1;
		Square.board = new int[][]{
			{1, 8, 1, 8, 1, 8, 1, 8},
			{8, 1, 8, 1, 8, 1, 8, 1},
			{1, 8, 1, 8, 1, 8, 1, 8},
			{8, 0, 8, 0, 8, 0, 8, 0},
			{0, 8, 0, 8, 0, 8, 0, 8},
			{8, -1, 8, -1, 8, -1, 8, -1},
			{-1, 8, -1, 8, -1, 8, -1, 8},
			{8, -1, 8, -1, 8, -1, 8, -1}
		};
		ClassLoader classLoader = getClass().getClassLoader();
		turnIcons = new ImageIcon[]{
			new ImageIcon(classLoader.getResource("images/pedinanera.png")), null, new ImageIcon(classLoader.getResource("images/pedinabianca.png"))
		};
		boardIcons = new ImageIcon[]{
			new ImageIcon(classLoader.getResource("images/damanera.png")),
			new ImageIcon(classLoader.getResource("images/pedinanera.png")),
			new ImageIcon(classLoader.getResource("images/nero.png")),
			new ImageIcon(classLoader.getResource("images/pedinabianca.png")),
			new ImageIcon(classLoader.getResource("images/damabianca.png")),
			null,
			null,
			null,
			null,
			null,
			new ImageIcon(classLoader.getResource("images/bianco.png"))
		};

		for (byte iconIndex = 0; iconIndex < 5; iconIndex++)
			boardIcons[iconIndex + 5] = new ImageIcon(
				Toolkit.getDefaultToolkit().createImage(new FilteredImageSource(boardIcons[iconIndex].getImage().getSource(), new HalfTransparentFilter()))
			);

		boardIcons[7] = new ImageIcon(classLoader.getResource("images/muovibile.png"));
		ImageIcon[] icons = boardIcons;
		int iconCount = boardIcons.length;

		for (int index = 0; index < iconCount; index++) {
			ImageIcon icon = icons[index];
			BufferedImage image = new BufferedImage(48, 48, 1);
			Graphics2D graphics = image.createGraphics();
			graphics.drawImage(boardIcons[2].getImage(), 0, 0, boardIcons[2].getImageObserver());
			graphics.drawImage(icon.getImage(), 0, 0, icon.getImageObserver());
			icon.setImage(image);
		}

		getContentPane().setLayout(new BorderLayout());
		Container contentPane = getContentPane();
		GameWindow turnPanelOwner = this;
		JPanel turnPanel = new JPanel();
		turnPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Prossimo a muovere"), BorderFactory.createEmptyBorder(5, 35, 5, 35)));
		turnPanelOwner.turnLabel = new JLabel(new ImageIcon(turnPanelOwner.getClass().getClassLoader().getResource("images/pedinanera.png")));
		turnPanel.add(turnPanelOwner.turnLabel);
		contentPane.add(turnPanel, "West");
		contentPane = getContentPane();
		GameWindow statsPanelOwner = this;
		JPanel statsPanel = new JPanel();
		statsPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Statistiche"), BorderFactory.createEmptyBorder(5, 15, 5, 15)));
		statsPanel.setLayout(new FlowLayout());
		statsPanelOwner.statsImages = new BufferedImage[3];
		statsPanelOwner.statsLabels = new JLabel[3];
		statsPanelOwner.statsImages[0] = new BufferedImage(12, 50, 1);
		Graphics2D statsGraphics = statsPanelOwner.statsImages[0].createGraphics();
		statsGraphics.setColor(Color.WHITE);
		statsGraphics.drawRect(0, 0, 11, 49);
		statsGraphics.setColor(Color.BLACK);
		statsGraphics.fillRect(1, 1, 10, 48);
		statsPanelOwner.statsLabels[0] = new JLabel(new ImageIcon(statsPanelOwner.statsImages[0]));
		statsPanel.add(statsPanelOwner.statsLabels[0]);
		statsPanelOwner.statsImages[2] = new BufferedImage(12, 50, 1);
		statsGraphics = statsPanelOwner.statsImages[2].createGraphics();
		statsGraphics.setColor(Color.BLACK);
		statsGraphics.drawRect(0, 0, 11, 49);
		statsGraphics.setColor(Color.WHITE);
		statsGraphics.fillRect(1, 1, 10, 48);
		statsPanelOwner.statsLabels[2] = new JLabel(new ImageIcon(statsPanelOwner.statsImages[2]));
		statsPanel.add(statsPanelOwner.statsLabels[2]);
		statsPanel.add(statsPanelOwner.statsLabels[2]);
		contentPane.add(statsPanel, "East");
		setResizable(false);
		setDefaultCloseOperation(2);
	}

	// $VF: renamed from: a () void
	public void startGame() {
		if (!disposed) {
			GameWindow window = this;
			JPanel panel = new JPanel();
			panel.setLayout(new GridLayout(8, 8));
			window.squareLabels = new JLabel[8][8];

			for (int row = 0; row < 8; row++)
				for (int column = 0; column < 8; column++) {
					JLabel[] labelRow = window.squareLabels[row];
					ImageIcon[] icons = window.boardIcons;
					Square square = new Square(window.viewOrigin + row * window.viewDirection, window.viewOrigin + column * window.viewDirection);
					panel.add(labelRow[column] = new JLabel(icons[Square.getPiece(Square.board, square) + 2]));
				}

			boardPanel = panel;
			getContentPane().add(boardPanel, "North");
			setIconImage(new ImageIcon(getClass().getClassLoader().getResource("images/icon.png")).getImage());
			pack();
			Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
			Dimension windowSize = getSize();
			setLocation((screenSize.width - windowSize.width) / 2, (screenSize.height - windowSize.height) / 2);
			LinkedList blackPieces = new LinkedList();
			LinkedList whitePieces = new LinkedList();

			for (int row = 0; row < 8; row++)
				for (int column = row & 1; column < 8; column += 2) {
					Square square = new Square(row, column);
					if (Square.getTeam(Square.board, square) == 1)
						whitePieces.add(new Square(row, column));
					else {
						square = new Square(row, column);
						if (Square.getTeam(Square.board, square) == -1)
							blackPieces.add(new Square(row, column));
					}
				}

			players[2].pieces = whitePieces;
			players[0].pieces = blackPieces;
			players[2].setGame(this);
			players[0].setGame(this);
			setVisible(true);
			players[0].actionPerformed(null);
		}
	}

	@Override
	public void dispose() {
		players = null;
		System.gc();
		disposed = true;
		super.dispose();
	}

	// $VF: renamed from: a (h[]) void
	final void makeMove(Square[] move) {
		currentMove = move;
		Timer timer = new Timer(500, this);
		timer.setRepeats(false);
		timer.start();
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		if (!disposed)
			if (currentMove == null) {
				int winner = -currentTeam;
				GameWindow window = this;
				JOptionPane.showMessageDialog(this, "Il giocatore " + (winner == 1 ? "bianco" : "nero") + " vince la partita", "Fine partita", 1);
				window.dispose();
			} else {
				Square from;
				Square to;
				label46: {
					label52: {
						highlightSquare(currentMove[0], true);
						from = currentMove[0];
						to = currentMove[1];
						Square squareCopy = from;
						Player movingPlayer = players[Square.getTeam(Square.board, squareCopy) + 1];
						Collection pieces = null;
						pieces = movingPlayer.pieces;
						squareCopy = to;
						Square fromCopy = from;
						Square.movePiece(Square.board, fromCopy, squareCopy);
						pieces.remove(from);
						pieces.add(to);
						players[currentTeam + 1].capturingPiece = null;
						if (to.row == 0) {
							squareCopy = to;
							if (Square.getPiece(Square.board, squareCopy) == -1)
								break label52;
						}

						if (to.row != 7)
							break label46;

						squareCopy = to;
						if (Square.getPiece(Square.board, squareCopy) != 1)
							break label46;
					}

					Square toCopy = to;
					to.setPiece(Square.getPiece(Square.board, toCopy) << 1);
				}

				if (Square.rowDistance(from, to) == 2) {
					Square captured = Square.middleSquare(from, to);
					Collection opponentPieces = players[1 - currentTeam].pieces;
					captured.setPiece(0);
					opponentPieces.remove(captured);
					Square toCopy = to;
					if (Square.canCapture(Square.board, toCopy))
						players[currentTeam + 1].capturingPiece = to;

					squareLabels[viewOrigin + captured.row * viewDirection][viewOrigin + captured.column * viewDirection].setIcon(boardIcons[2]);
					Graphics2D graphics = statsImages[1 - currentTeam].createGraphics();
					graphics.setColor(new Color(15658734));
					graphics.fillRect(0, 11 - opponentPieces.size() << 2, 12, 4);
					graphics.setColor(currentTeam == 1 ? Color.WHITE : Color.BLACK);
					graphics.drawLine(0, 12 - opponentPieces.size() << 2, 12, 12 - opponentPieces.size() << 2);
					statsLabels[1 - currentTeam].repaint();
				}

				JLabel squareLabel = squareLabels[viewOrigin + from.row * viewDirection][viewOrigin + from.column * viewDirection];
				Square squareCopy = from;
				squareLabel.setIcon(boardIcons[Square.getPiece(Square.board, squareCopy) + 2]);
				squareLabel = squareLabels[viewOrigin + to.row * viewDirection][viewOrigin + to.column * viewDirection];
				squareCopy = to;
				squareLabel.setIcon(boardIcons[Square.getPiece(Square.board, squareCopy) + 2]);
				Player player = players[currentTeam + 1];
				players[1 - currentTeam].opponentMoved(currentMove);
				currentTeam = player.canContinueCapture() ? currentTeam : -currentTeam;
				player = players[currentTeam + 1];
				turnLabel.setIcon(turnIcons[currentTeam + 1]);
				Timer timer = new Timer(500, player);
				timer.setRepeats(false);
				timer.start();
			}
	}

	// $VF: renamed from: a (h, boolean) void
	final void highlightSquare(Square square, boolean highlight) {
		JLabel label = squareLabels[viewOrigin + square.row * viewDirection][viewOrigin + square.column * viewDirection];
		Square squareCopy = square;
		label.setIcon(boardIcons[Square.getPiece(Square.board, squareCopy) + (highlight ? 7 : 2)]);
	}
}
