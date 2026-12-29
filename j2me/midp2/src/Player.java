import java.util.Vector;

// $VF: renamed from: e
class Player {
	// $VF: renamed from: a int
	int team;
	// $VF: renamed from: b h
	GameCanvas game;
	// $VF: renamed from: c java.util.Vector
	Vector pieces;
	// $VF: renamed from: d j
	Square capturingPiece;

	public Player(int team) {
		this.team = team;
	}

	// $VF: renamed from: c () boolean
	final boolean hasCaptures() {
		for (int index = 0; index < pieces.size(); index++) {
			Square piece = (Square)pieces.elementAt(index);
			if (Square.canCapture(Square.board, piece))
				return true;
		}

		return false;
	}

	// $VF: renamed from: d () boolean
	final boolean hasMoves() {
		int index = 0;

		while (true) {
			if (index >= pieces.size())
				return false;

			Square pieceCopy = (Square)pieces.elementAt(index);
			Square piece = pieceCopy;
			if (piece.canMoveTo(new Square(piece.row + 1, piece.column + 1))
				|| piece.canMoveTo(new Square(piece.row + 1, piece.column - 1))
				|| piece.canMoveTo(new Square(piece.row - 1, piece.column + 1))
				|| piece.canMoveTo(new Square(piece.row - 1, piece.column - 1)))
				break;

			pieceCopy = pieceCopy;
			if (Square.canCapture(Square.board, pieceCopy))
				break;

			index++;
		}

		return true;
	}

	// $VF: renamed from: a (java.util.Vector) void
	void setPieces(Vector pieces) {
		this.pieces = pieces;
	}

	// $VF: renamed from: e () boolean
	final boolean canContinueCapture() {
		if (capturingPiece != null) {
			Square piece = capturingPiece;
			if (Square.canCapture(Square.board, piece))
				return true;
		}

		return false;
	}

	// $VF: renamed from: a (j[]) void
	void opponentMoved(Square[] move) {
	}

	// $VF: renamed from: a () void
	void startTurn() {
		if (!hasCaptures() && !hasMoves())
			game.makeMove(null);
	}

	// $VF: renamed from: b () void
	void close() {
	}
}
