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
import java.nio.channels.SocketChannel;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

// $VF: renamed from: b
public final class NetworkGameWindow extends GameWindow implements WindowListener, Runnable {
	// $VF: renamed from: a java.nio.channels.SocketChannel
	SocketChannel socket;
	// $VF: renamed from: a java.io.PrintWriter
	PrintWriter out;
	// $VF: renamed from: a java.io.BufferedReader
	BufferedReader in;

	public NetworkGameWindow(String host) throws IOException {
		super(null, null);
		JDialog dialog = new JDialog(this, "Connessione", true);
		dialog.setDefaultCloseOperation(2);
		dialog.addWindowListener(this);
		JLabel statusLabel = new JLabel("Connessione in corso...");
		dialog.getContentPane().add(statusLabel);
		dialog.pack();
		dialog.setResizable(false);
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension dialogSize = dialog.getSize();
		dialog.setLocation((screenSize.width - dialogSize.width) / 2, (screenSize.height - dialogSize.height) / 2);
		NetworkGameWindow window = this;
		ClientConnectionWorker worker = new ClientConnectionWorker(this, host, statusLabel, dialog);
		worker.start();
		dialog.setVisible(true);
		if (worker.get() instanceof IOException)
			throw (IOException)worker.get();

		if ((Integer)worker.get() == 1) {
			viewDirection = -1;
			viewOrigin = 7;
		}

		JOptionPane.showMessageDialog(window, "Tu sei il " + ((Integer)worker.get() == -1 ? "nero" : "bianco"), "Inizio partita", 1);
	}

	// $VF: renamed from: a () void
	@Override
	public final void startGame() {
		super.startGame();
		new Thread(this).start();
	}

	// $VF: renamed from: run () void
	@Override
	public final void run() {
		if (socket != null) {
			String response = null;

			try {
				while (true) {
					while ((response = in.readLine()) != null) {
						if (response.length() <= 3)
							throw new NumberFormatException();

						int responseCode = Integer.parseInt(response.substring(0, 3));
						boolean unused = false;
						switch (responseCode) {
						case 221:
							JOptionPane.showMessageDialog(this, "Il server ha chiuso la conessione");
							socket.close();
							dispose();
							return;
						case 222:
							currentMove = null;
							super.actionPerformed(null);
							socket.close();
							return;
						case 251:
						case 252:
							if (response.length() == 16) {
								currentMove = new Square[]{
									new Square(response.charAt(5) - '0', response.charAt(7) - '0'), new Square(response.charAt(12) - '0', response.charAt(14) - '0')
								};
								Player currentPlayer = players[currentTeam + 1];
								Square from = currentMove[0];
								Square to = currentMove[1];
								currentPlayer.capturingPiece = Square.rowDistance(from, to) == 2 ? currentMove[1] : null;
								super.actionPerformed(null);
							}
							break;
						case 253:
						case 254:
							super.actionPerformed(null);
						case 255:
						case 256:
							break;
						case 500:
						default:
							throw new NumberFormatException();
						}
					}

					socket.close();
				}
			} catch (NumberFormatException e) {
				JOptionPane.showMessageDialog(this, "Bad response from server:\n" + response, "Error", 0);
			} catch (ClosedChannelException e) {
				JOptionPane.showMessageDialog(this, "La connessione è stata terminata", "Error", 0);
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, "IOError:\n" + e.getLocalizedMessage(), "Error", 0);
			}

			try {
				socket.close();
			} catch (IOException e) {
			}

			dispose();
		}
	}

	@Override
	public final void actionPerformed(ActionEvent event) {
		if (out != null)
			out.println("MOVE " + currentMove[0].row + "," + currentMove[0].column + "," + currentMove[1].row + "," + currentMove[1].column);
	}

	@Override
	public final void windowClosing(WindowEvent event) {
		dispose();

		try {
			socket.close();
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
