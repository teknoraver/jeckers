package dama;

import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

// $VF: renamed from: i
public final class HumanPlayer extends Player implements MouseListener {
	// $VF: renamed from: b h
	private Square selected;
	// $VF: renamed from: a boolean
	private boolean mustCapture;

	public HumanPlayer(int team) {
		super(team);
	}

	@Override
	public final void actionPerformed(ActionEvent event) {
		mustCapture = hasCaptures();
		if (!mustCapture && !hasMoves())
			game.makeMove(null);
		else
			game.boardPanel.addMouseListener(this);

		if (canContinueCapture())
			setSelected(capturingPiece, true);
	}

	@Override
	public final void mouseClicked(MouseEvent event) {
		Square clicked = new Square(game.viewOrigin + event.getY() / 48 * game.viewDirection, game.viewOrigin + event.getX() / 48 * game.viewDirection);
		if (selected == null) {
			Square clickedCopy = clicked;
			if (Square.getTeam(Square.board, clickedCopy) != team)
				return;
		}

		Square clickedCopy = clicked;
		if (Square.getTeam(Square.board, clickedCopy) == team && !clicked.equals(selected)) {
			if (selected != null)
				setSelected(selected, false);

			setSelected(clicked, true);
		} else {
			Square from = selected;
			setSelected(from, false);
			clickedCopy = clicked;
			if (Square.getPiece(Square.board, clickedCopy) == 0 && isMoveAllowed(from, clicked)) {
				game.boardPanel.removeMouseListener(this);
				game.makeMove(new Square[]{from, clicked});
			}
		}
	}

	// $VF: renamed from: a (h, boolean) void
	private void setSelected(Square square, boolean highlight) {
		Square squareCopy = square;
		if (Square.getPiece(Square.board, squareCopy) != 8) {
			int iconIndex = highlight ? 7 : 2;

			int distance;
			for (int rowOffset = -(distance = mustCapture ? 2 : 1); rowOffset <= distance; rowOffset += distance << 1)
				for (int columnOffset = -distance; columnOffset <= distance; columnOffset += distance << 1)
					if (isMoveAllowed(square, new Square(square.row + rowOffset, square.column + columnOffset)))
						game.squareLabels[game.viewOrigin + (square.row + rowOffset) * game.viewDirection][game.viewOrigin + (square.column + columnOffset) * game.viewDirection]
							.setIcon(game.boardIcons[iconIndex]);

			game.highlightSquare(square, highlight);
			selected = highlight ? square : null;
		}
	}

	// $VF: renamed from: a (h, h) boolean
	private boolean isMoveAllowed(Square from, Square to) {
		return from.canMoveTo(to)
			&& (!mustCapture || Square.rowDistance(from, to) == 2)
			&& (!canContinueCapture() || Square.rowDistance(from, to) == 2 && from.equals(capturingPiece));
	}

	@Override
	public final void mousePressed(MouseEvent event) {
	}

	@Override
	public final void mouseReleased(MouseEvent event) {
	}

	@Override
	public final void mouseEntered(MouseEvent event) {
	}

	@Override
	public final void mouseExited(MouseEvent event) {
	}
}
