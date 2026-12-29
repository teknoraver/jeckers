package dama;

import java.awt.event.ActionEvent;
import java.util.Random;
import java.util.Vector;

// $VF: renamed from: m
public final class CpuPlayer extends Player {
	// $VF: renamed from: b int
	private int searchDepth = 5;
	// $VF: renamed from: a java.util.Random
	private static Random random = new Random();
	// $VF: renamed from: c int
	private int analyzedMoves;

	public CpuPlayer(int team) {
		super(team);
	}

	@Override
	public final void actionPerformed(ActionEvent event) {
		CpuPlayer player = this;
		long startTime = System.currentTimeMillis();
		player.analyzedMoves = 0;
		Vector moves = new Vector();
		BoardState state = new BoardState(player);
		if (player.turnHasCaptures(state))
			for (int row = 0; row < 8; row++)
				for (int column = row & 1; column < 8; column += 2) {
					Square from = new Square(row, column);
					if (sign(state.board[row][column]) == state.turn && (state.capturingPiece == null || from.equals(state.capturingPiece)))
						for (int rowOffset = -2; rowOffset <= 2; rowOffset += 4)
							for (int columnOffset = -2; columnOffset <= 2; columnOffset += 4) {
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
						for (int rowOffset = -1; rowOffset <= 1; rowOffset += 2)
							for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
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
				float bestScore = 0.0F;
				float score;

				for (int index = 0; index < moves.size(); index++) {
					BoardState nextState = new BoardState(player, state);
					Square[] candidate = (Square[])moves.elementAt(index);
					player.applyMove(nextState, candidate[0], candidate[1]);
					score = player.minimax(nextState, player.searchDepth);
					if (score >= bestScore) {
						if (score > bestScore) {
							bestScore = score;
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

			new StringBuilder()
				.append("Analyzed ")
				.append(player.analyzedMoves)
				.append(" moves in ")
				.append((float)elapsedTime / 1000.0F)
				.append(" seconds (")
				.append(player.analyzedMoves * 1000.0F / (float)elapsedTime)
				.append(" moves/s)")
				.toString();
			selectedMove = (Square[])chosen;
		}

		Square[] move = selectedMove;
		if (selectedMove != null)
			game.highlightSquare(move[0], true);

		game.makeMove(move);
	}

	// $VF: renamed from: a (j, int) float
	private float minimax(BoardState state, int depth) {
		float bestScore;
		if (state.turn == team)
			bestScore = 0.0F;
		else
			bestScore = 25.0F;

		if (depth != 0 && state.score != 0.0F && state.score != 25.0F) {
			if (turnHasCaptures(state))
				for (int row = 0; row < 8; row++)
					for (int column = row & 1; column < 8; column += 2) {
						Square from = new Square(row, column);
						if (sign(state.board[row][column]) == state.turn && (state.capturingPiece == null || from.equals(state.capturingPiece)))
							for (int rowOffset = -2; rowOffset <= 2; rowOffset += 4)
								for (int columnOffset = -2; columnOffset <= 2; columnOffset += 4) {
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
							for (int rowOffset = -1; rowOffset <= 1; rowOffset += 2)
								for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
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

	// $VF: renamed from: a (j, h, h) void
	private void applyMove(BoardState state, Square from, Square to) {
		analyzedMoves++;
		Square.movePiece(state.board, from, to);
		state.capturingPiece = null;
		if ((to.row == 0 && state.turn == -1 || to.row == 7 && state.turn == 1) && Math.abs(Square.getPiece(state.board, to)) == 1) {
			state.board[to.row][to.column] <<= 1;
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

	// $VF: renamed from: a (j) boolean
	private boolean turnHasCaptures(BoardState state) {
		for (int row = 0; row < 8; row++)
			for (int column = row & 1; column < 8; column += 2)
				if (sign(state.board[row][column]) == state.turn && Square.canCapture(state.board, new Square(row, column)))
					return true;

		return false;
	}

	// $VF: renamed from: a (int) int
	private static int sign(int value) {
		if (value > 0)
			return 1;
		else
			return value < 0 ? -1 : 0;
	}
}
