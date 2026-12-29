package dama;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;

// $VF: renamed from: k
public class Player implements ActionListener {
	// $VF: renamed from: a int
	protected int team;
	// $VF: renamed from: a a
	protected GameWindow game;
	// $VF: renamed from: a java.util.Collection
	Collection<Square> pieces;
	// $VF: renamed from: a h
	protected Square capturingPiece;

	public Player(int team) {
		if (this.team <= 1 && this.team >= -1)
			this.team = team;
		else
			throw new IllegalArgumentException(this.team + "is not a valid team");
	}

	// $VF: renamed from: a () boolean
	protected final boolean hasCaptures() {
		for (Square piece : pieces)
			if (Square.canCapture(Square.board, piece))
				return true;

		return false;
	}

	// $VF: renamed from: b () boolean
	protected final boolean hasMoves() {
		for (Square candidate : pieces) {
			Square piece = null;
			piece = candidate;
			if (candidate.canMoveTo(new Square(piece.row + 1, piece.column + 1))
				|| piece.canMoveTo(new Square(piece.row + 1, piece.column - 1))
				|| piece.canMoveTo(new Square(piece.row - 1, piece.column + 1))
				|| piece.canMoveTo(new Square(piece.row - 1, piece.column - 1)))
				return true;
		}

		return false;
	}

	// $VF: renamed from: a (a) void
	final void setGame(GameWindow game) {
		this.game = game;
	}

	// $VF: renamed from: c () boolean
	final boolean canContinueCapture() {
		if (capturingPiece != null) {
			Square piece = capturingPiece;
			if (Square.canCapture(Square.board, piece))
				return true;
		}

		return false;
	}

	// $VF: renamed from: a (h[]) void
	protected void opponentMoved(Square[] move) {
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		if (!hasCaptures() && !hasMoves())
			game.makeMove(null);
	}
}
