// $VF: renamed from: j
final class Square {
	// $VF: renamed from: a int
	int row;
	// $VF: renamed from: b int
	int column;
	// $VF: renamed from: c int[][]
	static int[][] board;

	Square(int row, int column) {
		this.row = row;
		this.column = column;
	}

	Square(Square other) {
		this(other.row, other.column);
	}

	public final String toString() {
		return "(" + row + "," + column + ")";
	}

	public final boolean equals(Object other) {
		return other instanceof Square && row == ((Square)other).row && column == ((Square)other).column;
	}

	// $VF: renamed from: a (j) boolean
	final boolean canMoveTo(Square to) {
		return isLegalMove(board, this, to);
	}

	// $VF: renamed from: a (int[][], j, j) boolean
	static boolean isLegalMove(int[][] board, Square from, Square to) {
		int rowDirection = sign(to.row - from.row);
		int columnDirection = sign(to.column - from.column);
		int distance = rowDistance(from, to);
		return ((from.row | from.column | to.row | to.column) & -8) == 0
			&& getPiece(board, from) != 0
			&& getPiece(board, to) == 0
			&& distance == Math.abs(to.column - from.column)
			&& (Math.abs(getPiece(board, from)) != 1 || getTeam(board, from) == rowDirection)
			&& distance <= 2
			&& (
				distance != 2
					|| board[from.row + rowDirection][from.column + columnDirection] != 0
						&& !belongsTo(board, from, sign(board[from.row + rowDirection][from.column + columnDirection]))
						&& Math.abs(board[from.row + rowDirection][from.column + columnDirection]) <= Math.abs(getPiece(board, from))
			);
	}

	// $VF: renamed from: a (j, j) int
	static int rowDistance(Square from, Square to) {
		return Math.abs(from.row - to.row);
	}

	// $VF: renamed from: a (int[][], j) int
	static int getPiece(int[][] board, Square square) {
		return board[square.row][square.column];
	}

	// $VF: renamed from: a (int) void
	final void setPiece(int piece) {
		setPiece(board, this, piece);
	}

	// $VF: renamed from: a (int[][], j, int) void
	static void setPiece(int[][] board, Square square, int piece) {
		board[square.row][square.column] = piece;
	}

	// $VF: renamed from: b (int[][], j, j) void
	static void movePiece(int[][] board, Square from, Square to) {
		setPiece(board, to, getPiece(board, from));
		setPiece(board, from, 0);
	}

	// $VF: renamed from: b (int[][], j) boolean
	static boolean canCapture(int[][] board, Square from) {
		return isLegalMove(board, from, new Square(from.row + 2, from.column + 2))
			|| isLegalMove(board, from, new Square(from.row + 2, from.column - 2))
			|| isLegalMove(board, from, new Square(from.row - 2, from.column + 2))
			|| isLegalMove(board, from, new Square(from.row - 2, from.column - 2));
	}

	// $VF: renamed from: b (j, j) j
	static Square middleSquare(Square from, Square to) {
		return new Square((from.row + to.row) / 2, (from.column + to.column) / 2);
	}

	// $VF: renamed from: c (int[][], j) int
	static int getTeam(int[][] board, Square square) {
		return sign(getPiece(board, square));
	}

	// $VF: renamed from: b (int) boolean
	final boolean belongsTo(int team) {
		return belongsTo(board, this, team);
	}

	// $VF: renamed from: b (int[][], j, int) boolean
	private static boolean belongsTo(int[][] board, Square square, int team) {
		return sign(team) == getTeam(board, square);
	}

	// $VF: renamed from: c (int) int
	private static int sign(int value) {
		if (value < 0)
			return -1;
		else
			return value > 0 ? 1 : 0;
	}
}
