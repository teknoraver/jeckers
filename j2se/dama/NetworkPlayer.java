package dama;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.StringTokenizer;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

// $VF: renamed from: c
public final class NetworkPlayer extends Player implements WindowListener, Runnable {
	// $VF: renamed from: a java.nio.channels.SocketChannel
	SocketChannel socket;
	// $VF: renamed from: a java.nio.channels.ServerSocketChannel
	ServerSocketChannel serverSocket;
	// $VF: renamed from: a java.io.PrintWriter
	PrintWriter out;
	// $VF: renamed from: a java.io.BufferedReader
	BufferedReader in;
	// $VF: renamed from: a boolean
	private boolean myTurn;
	// $VF: renamed from: b boolean
	private boolean mustCapture;

	public NetworkPlayer(int team) throws IOException {
		super(team);
		JDialog dialog = new JDialog(game, "Connessione", true);
		dialog.setDefaultCloseOperation(2);
		dialog.addWindowListener(this);
		dialog.getContentPane().add(new JLabel("Attesa connessione dell'altro giocatore..."));
		dialog.pack();
		dialog.setResizable(false);
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension dialogSize = dialog.getSize();
		dialog.setLocation((screenSize.width - dialogSize.width) / 2, (screenSize.height - dialogSize.height) / 2);
		NetworkPlayer networkTask = this;
		ServerConnectionWorker worker = new ServerConnectionWorker(this, dialog, networkTask);
		worker.start();
		dialog.setVisible(true);
		if (worker.get() != null)
			throw (IOException)worker.get();
	}

	// $VF: renamed from: run () void
	@Override
	public final void run() {
		try {
			while (true) {
				String command = in.readLine();
				if (command == null)
					socket.close();
				else if (command.length() == 4 && command.equals("TEAM"))
					out.println("250 TEAM " + team);
				else if (command.length() == 5 && command.equals("BOARD")) {
					out.println("256 board is:");
					int[][] rows = Square.board;
					int rowCount = Square.board.length;

					for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
						int[] row = rows[rowIndex];
						out.print('|');
						int[] squares = row;
						int squareCount = squares.length;

						for (int column = 0; column < squareCount; column++)
							switch (squares[column]) {
							case -2:
								out.print('B');
								break;
							case -1:
								out.print('b');
								break;
							case 0:
							default:
								out.print(' ');
								break;
							case 1:
								out.print('w');
								break;
							case 2:
								out.print('W');
							}

						out.println('|');
					}
				} else if (command.length() == 12 && command.substring(0, 4).equals("MOVE"))
					if (!myTurn)
						out.println("500 not your turn");
					else {
						Square[] move;
						boolean validMove;
						label124: {
							StringTokenizer tokenizer = new StringTokenizer(command.substring(5), ",");
							move = new Square[]{
								new Square(Integer.parseInt(tokenizer.nextToken()), Integer.parseInt(tokenizer.nextToken())),
								new Square(Integer.parseInt(tokenizer.nextToken()), Integer.parseInt(tokenizer.nextToken()))
							};
							Square firstSquare = move[0];
							Square to = move[1];
							Square from = firstSquare;
							NetworkPlayer player = this;
							if (from.canMoveTo(to)) {
								Square fromCopy = from;
								if (Square.getTeam(Square.board, fromCopy) == player.team
									&& (!player.mustCapture || Square.rowDistance(from, to) == 2)
									&& (!player.canContinueCapture() || Square.rowDistance(from, to) == 2 && from.equals(player.capturingPiece))) {
									validMove = true;
									break label124;
								}
							}

							validMove = false;
						}

						if (validMove) {
							myTurn = false;
							out.printf("253 %s to %s moved ok\n", move[0], move[1]);
							game.makeMove(move);
						} else
							out.println("500 invalid move");
					}
				else {
					if (command.length() == 4 && command.equals("QUIT")) {
						out.println("221 See you");
						game.makeMove(null);
						socket.close();
						return;
					}

					if (command.length() == 4 && command.equals("HELP")) {
						out.println("255 Commands available:");
						out.println("255 - TEAM Get the player's team");
						out.println("255 - BOARD Prints the board");
						out.println("255 - MOVE x1,y1,x2,y2 Moves (x1,y1) to (x2,y2)");
						out.println("255 - QUIT disconnect from the server");
						out.println("255 - HELP this help");
					} else
						out.printf("500 %s: command not understood\n", command);
				}
			}
		} catch (ClosedChannelException e) {
			JOptionPane.showMessageDialog(game, "La connessione è stata terminata", "Error", 0);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(game, "IOError:\n" + e.getLocalizedMessage(), "Error", 0);
		}

		try {
			socket.close();
		} catch (IOException e) {
		}

		game.dispose();
	}

	@Override
	public final void actionPerformed(ActionEvent event) {
		mustCapture = hasCaptures();
		if (!mustCapture && !hasMoves()) {
			out.println("222 See you");

			try {
				socket.close();
			} catch (IOException e) {
			}

			game.makeMove(null);
		} else
			myTurn = true;
	}

	// $VF: renamed from: a (h[]) void
	@Override
	protected final void opponentMoved(Square[] move) {
		out.printf("251 %s->%s\n", move[0], move[1]);
	}

	@Override
	public final void windowClosing(WindowEvent event) {
		socket = null;

		try {
			serverSocket.close();
		} catch (Exception e) {
		}
	}

	@Override
	public final void windowClosed(WindowEvent event) {
	}

	@Override
	public final void windowOpened(WindowEvent event) {
	}

	@Override
	public final void windowIconified(WindowEvent event) {
	}

	@Override
	public final void windowDeiconified(WindowEvent event) {
	}

	@Override
	public final void windowActivated(WindowEvent event) {
	}

	@Override
	public final void windowDeactivated(WindowEvent event) {
	}
}
