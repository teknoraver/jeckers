import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.PrintStream;
import javax.bluetooth.BluetoothStateException;
import javax.bluetooth.DataElement;
import javax.bluetooth.LocalDevice;
import javax.bluetooth.ServiceRecord;
import javax.microedition.io.Connector;
import javax.microedition.io.StreamConnection;
import javax.microedition.io.StreamConnectionNotifier;

// $VF: renamed from: d
final class BluetoothServerPlayer extends Player implements Runnable {
	// $VF: renamed from: e java.lang.Thread
	private Thread thread = new Thread(this);
	// $VF: renamed from: f boolean
	private boolean myTurn;
	// $VF: renamed from: g boolean
	private boolean running;
	// $VF: renamed from: h javax.microedition.io.StreamConnection
	private StreamConnection connection;
	// $VF: renamed from: i java.io.InputStream
	private InputStream in;
	// $VF: renamed from: j java.io.PrintStream
	private PrintStream out;

	BluetoothServerPlayer(int team) {
		super(team);
		thread.start();
	}

	// $VF: renamed from: run () void
	public final void run() {
		try {
			LocalDevice localDevice = LocalDevice.getLocalDevice();
			new StringBuffer().append("localDevice = ").append(localDevice).toString();
			localDevice.setDiscoverable(10390323);
			StreamConnectionNotifier notifier = (StreamConnectionNotifier)Connector.open(
				"btspp://localhost:" + Jeckers.serviceUuid + ";name=Jeckers Server;authorize=false"
			);
			new StringBuffer().append("notifier = ").append(notifier).toString();
			ServiceRecord record = localDevice.getRecord(notifier);
			new StringBuffer().append("record = ").append(record).toString();
			DataElement attribute = new DataElement(48);
			new StringBuffer().append("base = ").append(attribute).toString();
			attribute.addElement(new DataElement(32, "btplayer"));
			record.setAttributeValue(6533, attribute);
			localDevice.updateRecord(record);
			connection = notifier.acceptAndOpen();
			in = connection.openInputStream();
			out = new PrintStream(connection.openOutputStream());
			out.println("220 Jeckers server 1.0 ready");
			out.flush();
			running = true;
			Jeckers.getDisplay().setCurrent(game);

			while (running) {
				byte[] buffer = new byte[80];

				int length;
				byte readByte;
				for (length = 0; length < 80 && (readByte = (byte)in.read()) != 10 && readByte != -1; length++)
					buffer[length] = readByte;

				String command = new String(buffer, 0, length);
				if (length != 0) {
					new StringBuffer().append("[Server] Readed(").append(length).append("): \"").append(command).append('"').toString();
					if (command.length() == 4 && command.equals("TEAM"))
						out.println("250 TEAM " + team);
					else if (command.length() == 5 && command.equals("BOARD")) {
						out.println("256 board is:");

						for (int row = 0; row < 8; row++) {
							out.print("256 |");

							for (int column = 0; column < 8; column++)
								switch (Square.board[row][column]) {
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
					} else if (command.length() == 12 && command.substring(0, 4).equals("MOVE")) {
						if (!myTurn) {
							out.println("500 not your turn");
							continue;
						}

						if (buffer[4] == 32
							&& buffer[5] >= 48
							&& buffer[5] < 56
							&& buffer[6] == 44
							&& buffer[7] >= 48
							&& buffer[7] < 56
							&& buffer[8] == 44
							&& buffer[9] >= 48
							&& buffer[9] < 56
							&& buffer[10] == 44
							&& buffer[11] >= 48
							&& buffer[11] < 56) {
							Square[] move = new Square[]{new Square(buffer[5] - 48, buffer[7] - 48), new Square(buffer[9] - 48, buffer[11] - 48)};
							boolean validMove;
							label115: {
								label114: {
									Square firstSquare = move[0];
									Square to = move[1];
									Square from = firstSquare;
									BluetoothServerPlayer player = this;
									if (from.canMoveTo(to)) {
										Square fromCopy = from;
										if (Square.getTeam(Square.board, fromCopy) == player.team) {
											if (!player.canContinueCapture())
												break label114;

											Square toCopy = to;
											if (Square.rowDistance(from, toCopy) == 2 && from.equals(player.capturingPiece))
												break label114;
										}
									}

									validMove = false;
									break label115;
								}

								validMove = true;
							}

							if (validMove) {
								myTurn = false;
								out.println("253 " + move[0] + " to " + move[1] + " moved ok");
								game.selectSquare(move[0], true);
								game.cursor = move[1];
								game.repaintSquare(game.cursor);

								try {
									Thread.sleep(1000L);
								} catch (InterruptedException e) {
								}

								game.makeMove(move);
							} else
								out.println("500 invalid move");
						}
					} else {
						if (command.length() == 4 && command.equals("QUIT")) {
							out.println("221 See you");
							game.makeMove(null);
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
							out.println("500 " + command + ": command not understood");
					}

					out.flush();
				}
			}
		} catch (InterruptedIOException e) {
			e.printStackTrace();
			running = false;
			game.endGame();
		} catch (BluetoothStateException e) {
			e.printStackTrace();
			running = false;
			new StringBuffer().append(Translations.translate("Got an error: ")).append(e).toString();
			game.showError(Translations.translate("Bluetooth error"), Translations.translate("Can't use bluetooth"));
		} catch (IOException e) {
			e.printStackTrace();
			running = false;
			new StringBuffer().append(Translations.translate("Got an error: ")).append(e).toString();
			game.showError(Translations.translate("Bluetooth error"), Translations.translate("Got an error: ") + e);
		}
	}

	// $VF: renamed from: a (j[]) void
	final void opponentMoved(Square[] move) {
		out.println("251 " + move[0] + "->" + move[1]);
		out.flush();
	}

	// $VF: renamed from: a () void
	final void startTurn() {
		if (!hasMoves() && !hasCaptures())
			game.makeMove(null);
		else
			myTurn = true;
	}

	// $VF: renamed from: b () void
	final void close() {
		running = false;
		if (out != null) {
			out.println("222 See you");
			out.flush();
			out.close();
		}

		if (in != null)
			try {
				in.close();
			} catch (IOException e) {
				e.printStackTrace();
			}

		if (connection != null)
			try {
				connection.close();
				return;
			} catch (IOException e) {
				e.printStackTrace();
			}
	}
}
