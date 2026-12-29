import java.util.Stack;

// $VF: renamed from: b
final class HumanPlayer extends Player {
	// $VF: renamed from: e boolean
	private boolean mustCapture;
	// $VF: renamed from: f j
	private Square lastCursor;

	HumanPlayer(int team) {
		super(team);
	}

	// $VF: renamed from: a (int) void
	final void handleKey(int keyCode) {
		if (game.cursor == null)
			if (game.selected == null)
				game.cursor = new Square(4, 4);
			else
				game.cursor = new Square(game.selected);

		game.previousCursor = game.cursor;
		game.cursor = new Square(game.cursor);
		switch (game.getGameAction(keyCode)) {
		case 1:
			game.cursor.row = game.cursor.row - game.viewDirection;
			break;
		case 2:
			game.cursor.column = game.cursor.column - game.viewDirection;
			break;
		case 3:
		case 4:
		case 7:
		default:
			return;
		case 5:
			game.cursor.column = game.cursor.column + game.viewDirection;
			break;
		case 6:
			game.cursor.row = game.cursor.row + game.viewDirection;
			break;
		case 8:
			if (game.selected == null && !game.cursor.belongsTo(team))
				return;

			if (game.cursor.belongsTo(team) && !game.cursor.equals(game.selected)) {
				if (game.selected != null && game.selected.belongsTo(team))
					setSelected(game.selected, false);

				setSelected(game.cursor, true);
				return;
			}

			Square from = game.selected;
			setSelected(from, false);
			Square cursorCopy = game.cursor;
			if (Square.getPiece(Square.board, cursorCopy) == 0 && isMoveAllowed(from, game.cursor)) {
				lastCursor = game.cursor;
				game.makeMove(new Square[]{from, game.cursor});
			}

			return;
		}

		game.cursor.row &= 7;
		game.cursor.column &= 7;
		game.repaintSquare(game.previousCursor);
		game.repaintSquare(game.cursor);
	}

	// $VF: renamed from: a (j, boolean) void
	private void setSelected(Square square, boolean select) {
		Stack destinations = new Stack();
		Square squareCopy = square;
		if (Square.getPiece(Square.board, squareCopy) != 8) {
			int distance = mustCapture ? 2 : 1;
			for (int rowOffset = -distance; rowOffset <= distance; rowOffset += distance << 1)
				for (int columnOffset = -distance; columnOffset <= distance; columnOffset += distance << 1)
					if (isMoveAllowed(square, new Square(square.row + rowOffset, square.column + columnOffset)))
						destinations.push(new Square(square.row + rowOffset, square.column + columnOffset));

			destinations.trimToSize();
			game.destinations = destinations;
			game.selectSquare(square, select);
			game.selected = select ? square : null;

			for (int index = 0; index < destinations.size(); index++)
				game.repaintSquare((Square)destinations.elementAt(index));
		}
	}

	// $VF: renamed from: a (j, j) boolean
	private boolean isMoveAllowed(Square from, Square to) {
		if (from.canMoveTo(to)) {
			if (mustCapture) {
				Square toCopy = to;
				if (Square.rowDistance(from, toCopy) != 2)
					return false;
			}

			if (!canContinueCapture())
				return true;

			Square toCopy = to;
			if (Square.rowDistance(from, toCopy) == 2 && from.equals(capturingPiece))
				return true;
		}

		return false;
	}

	// $VF: renamed from: a () void
	final void startTurn() {
		mustCapture = hasCaptures();
		game.cursor = lastCursor;
		if (!hasMoves() && !mustCapture)
			game.makeMove(null);

		if (canContinueCapture())
			setSelected(capturingPiece, true);
	}
}
