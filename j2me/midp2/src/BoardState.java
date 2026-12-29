// $VF: renamed from: c
final class BoardState {
	// $VF: renamed from: a int[][]
	int[][] board;
	// $VF: renamed from: b int
	int turn;
	// $VF: renamed from: c j
	Square capturingPiece;
	// $VF: renamed from: d int
	int score;
	// $VF: renamed from: e int
	int ownMaterial;
	// $VF: renamed from: f int
	int opponentMaterial;
	// $VF: renamed from: g g
	private final CpuPlayer cpuPlayer;

	BoardState(CpuPlayer cpuPlayer) {
		this.cpuPlayer = cpuPlayer;
		turn = cpuPlayer.team;
		board = copyBoard(Square.board);
		capturingPiece = cpuPlayer.capturingPiece;
		countMaterial();
	}

	BoardState(CpuPlayer cpuPlayer, BoardState other) {
		this.cpuPlayer = cpuPlayer;
		turn = other.turn;
		board = copyBoard(other.board);
		capturingPiece = other.capturingPiece;
		score = other.score;
		ownMaterial = other.ownMaterial;
		opponentMaterial = other.opponentMaterial;
	}

	// $VF: renamed from: a () void
	final void updateScore() {
		if (opponentMaterial > 0)
			score = (ownMaterial << 16) / opponentMaterial;
		else
			score = 1638400;
	}

	// $VF: renamed from: b () void
	private void countMaterial() {
		for (int row = 0; row < 8; row++)
			for (int column = row & 1; column < 8; column += 2)
				if (board[row][column] == cpuPlayer.team)
					ownMaterial++;
				else if (board[row][column] == cpuPlayer.team << 1)
					ownMaterial += 2;
				else if (board[row][column] == -cpuPlayer.team)
					opponentMaterial++;
				else if (board[row][column] == cpuPlayer.team * -2)
					opponentMaterial += 2;

		updateScore();
	}

	// $VF: renamed from: a (int[][]) int[][]
	private static int[][] copyBoard(int[][] source) {
		int[][] copy = new int[8][8];

		for (int row = 0; row < 8; row++)
			System.arraycopy(source[row], 0, copy[row], 0, 8);

		return copy;
	}
}
