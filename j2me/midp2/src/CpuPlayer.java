import java.util.Random;
import java.util.Vector;

// $VF: renamed from: g
public final class CpuPlayer extends Player implements Runnable {
	// $VF: renamed from: e int
	private int searchDepth = 3;
	// $VF: renamed from: f java.util.Random
	private static final Random random = new Random();
	// $VF: renamed from: g int
	private int analyzedMoves;

	CpuPlayer(int team) {
		super(team);
	}

	// $VF: renamed from: a (java.util.Vector) void
	final void setPieces(Vector pieces) {
		super.setPieces(pieces);
	}

	// $VF: renamed from: a () void
	final void startTurn() {
		new Thread(this).start();
	}

	// $VF: renamed from: a (int) void
	final void setSearchDepth(int depth) {
		searchDepth = depth;
	}

	// $VF: renamed from: run () void
	public final void run() {
		CpuPlayer player = this;
		CpuPlayer searcher = player;
		long startTime = System.currentTimeMillis();
		searcher.analyzedMoves = 0;
		Vector moves = new Vector();
		BoardState state = new BoardState(searcher);
		if (searcher.turnHasCaptures(state))
			for (int row = 0; row < 8; row++)
				for (int column = row & 1; column < 8; column += 2) {
					Square from = new Square(row, column);
					if (sign(state.board[row][column]) == state.turn && (state.capturingPiece == null || from.equals(state.capturingPiece)))
						for (byte rowOffset = -2; rowOffset <= 2; rowOffset += 4)
							for (byte columnOffset = -2; columnOffset <= 2; columnOffset += 4) {
								Square to = new Square(row + rowOffset, column + columnOffset);
								if (Square.isLegalMove(state.board, from, to))
									moves.addElement(new Square[]{from, to});
							}
				}
		else
			for (int row = 0; row < 8; row++)
				for (int column = row & 1; column < 8; column += 2) {
					Square from = new Square(row, column);
					if (sign(state.board[row][column]) == state.turn && (state.capturingPiece == null || from.equals(state.capturingPiece)))
						for (byte rowOffset = -1; rowOffset <= 1; rowOffset += 2)
							for (byte columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
								Square to = new Square(row + rowOffset, column + columnOffset);
								if (Square.isLegalMove(state.board, from, to))
									moves.addElement(new Square[]{from, to});
							}
				}

		Square[] selectedMove;
		if (moves.isEmpty())
			selectedMove = null;
		else {
			Object chosen = null;
			if (moves.size() == 1)
				chosen = (Square[])moves.firstElement();
			else {
				Vector bestMoves = new Vector();
				int bestScore = 0;

				for (int index = 0; index < moves.size(); index++) {
					BoardState nextState = new BoardState(searcher, state);
					Square[] candidate = (Square[])moves.elementAt(index);
					searcher.applyMove(nextState, candidate[0], candidate[1]);
					chosen = searcher.minimax(nextState, searcher.searchDepth);
					if (chosen >= bestScore) {
						if (chosen > bestScore) {
							bestScore = (int)chosen;
							bestMoves = new Vector();
						}

						bestMoves.addElement(candidate);
					}
				}

				chosen = (Square[])bestMoves.elementAt(Math.abs(random.nextInt()) % bestMoves.size());
			}

			long elapsedTime = System.currentTimeMillis() - startTime;
			if (elapsedTime == 0L)
				elapsedTime = 1L;

			new StringBuffer()
				.append("Analyzed ")
				.append(searcher.analyzedMoves)
				.append(" moves in ")
				.append(elapsedTime / 1000L)
				.append(" seconds (")
				.append(searcher.analyzedMoves * 1000 / elapsedTime)
				.append(" moves/s)")
				.toString();
			selectedMove = (Square[])chosen;
		}

		Square[] move = selectedMove;
		if (selectedMove != null) {
			player.game.selectSquare(move[0], true);
			player.game.cursor = move[1];
			player.game.repaintSquare(player.game.cursor);
		}

		try {
			Thread.sleep(1000L);
		} catch (InterruptedException e) {
		}

		player.game.makeMove(move);
	}

	// $VF: renamed from: a (c, int) int
	private int minimax(BoardState state, int depth) {
		int bestScore;
		if (state.turn == team)
			bestScore = 0;
		else
			bestScore = 1638400;

		if (depth != 0 && state.score != 0 && state.score != 1638400) {
			if (turnHasCaptures(state))
				for (int row = 0; row < 8; row++)
					for (int column = row & 1; column < 8; column += 2) {
						Square from = new Square(row, column);
						if (sign(state.board[row][column]) == state.turn && (state.capturingPiece == null || from.equals(state.capturingPiece)))
							for (byte rowOffset = -2; rowOffset <= 2; rowOffset += 4)
								for (byte columnOffset = -2; columnOffset <= 2; columnOffset += 4) {
									Square to = new Square(row + rowOffset, column + columnOffset);
									if (Square.isLegalMove(state.board, from, to)) {
										BoardState nextState = new BoardState(this, state);
										applyMove(nextState, from, to);
										if (state.turn == team)
											bestScore = Math.max(minimax(nextState, depth - 1), bestScore);
										else
											bestScore = Math.min(minimax(nextState, depth - 1), bestScore);
									}
								}
					}
			else
				for (int row = 0; row < 8; row++)
					for (int column = row & 1; column < 8; column += 2) {
						Square from = new Square(row, column);
						if (sign(state.board[row][column]) == state.turn)
							for (byte rowOffset = -1; rowOffset <= 1; rowOffset += 2)
								for (byte columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
									Square to = new Square(row + rowOffset, column + columnOffset);
									if (Square.isLegalMove(state.board, from, to)) {
										BoardState nextState = new BoardState(this, state);
										applyMove(nextState, from, to);
										if (state.turn == team)
											bestScore = Math.max(minimax(nextState, depth - 1), bestScore);
										else
											bestScore = Math.min(minimax(nextState, depth - 1), bestScore);
									}
								}
					}

			return bestScore;
		} else
			return state.score;
	}

	// $VF: renamed from: a (c, j, j) void
	private void applyMove(BoardState state, Square from, Square to) {
		analyzedMoves++;
		Square.movePiece(state.board, from, to);
		state.capturingPiece = null;
		if ((to.row == 0 && state.turn == -1 || to.row == 7 && state.turn == 1) && Math.abs(Square.getPiece(state.board, to)) == 1) {
			state.board[to.row][to.column] = state.board[to.row][to.column] << 1;
			if (state.turn == team)
				state.ownMaterial++;
			else
				state.opponentMaterial++;

			state.updateScore();
		}

		if (Square.rowDistance(from, to) == 2) {
			from = Square.middleSquare(from, to);
			int capturedValue = Math.abs(Square.getPiece(state.board, from));
			Square.setPiece(state.board, from, 0);
			if (state.turn == team)
				state.opponentMaterial -= capturedValue;
			else
				state.ownMaterial -= capturedValue;

			state.updateScore();
			if (Square.canCapture(state.board, to)) {
				state.capturingPiece = to;
				return;
			}
		}

		state.turn = -state.turn;
	}

	// $VF: renamed from: a (c) boolean
	private boolean turnHasCaptures(BoardState state) {
		for (int row = 0; row < 8; row++)
			for (int column = row & 1; column < 8; column += 2)
				if (sign(state.board[row][column]) == state.turn && Square.canCapture(state.board, new Square(row, column)))
					return true;

		return false;
	}

	// $VF: renamed from: b (int) int
	private static int sign(int value) {
		if (value > 0)
			return 1;
		else
			return value < 0 ? -1 : 0;
	}
}
