package dama;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.nio.channels.Channels;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SocketChannel;
import javax.swing.JDialog;
import javax.swing.JLabel;

// $VF: renamed from: l
final class ClientConnectionWorker extends SwingWorker {
	// $VF: renamed from: a java.lang.String
	// $VF: synthetic field
	private String host;
	// $VF: renamed from: a javax.swing.JLabel
	// $VF: synthetic field
	private JLabel statusLabel;
	// $VF: renamed from: a javax.swing.JDialog
	// $VF: synthetic field
	private JDialog dialog;
	// $VF: renamed from: a b
	// $VF: synthetic field
	private NetworkGameWindow game;

	ClientConnectionWorker(NetworkGameWindow game, String host, JLabel statusLabel, JDialog dialog) {
		this.game = game;
		this.host = host;
		this.statusLabel = statusLabel;
		this.dialog = dialog;
	}

	// $VF: renamed from: a () java.lang.Object
	@Override
	public final Object construct() {
		try {
			NetworkGameWindow targetGame = game;
			SocketChannel channel = SocketChannel.open();
			targetGame.socket = channel;
			game.socket.connect(new InetSocketAddress(host, 1985));
			statusLabel.setText("Inizializzazione");
			game.out = new PrintWriter(Channels.newWriter(game.socket, "us-ascii"), true);
			game.in = new BufferedReader(Channels.newReader(game.socket, "us-ascii"));
			String response = game.in.readLine();
			if (response.length() >= 3 && response.substring(0, 3).equals("220")) {
				game.out.println("TEAM");
				response = game.in.readLine();
				if (response.length() >= 3 && response.substring(0, 3).equals("250")) {
					int team = Integer.valueOf(response.substring(9));
					game.players[team + 1] = new HumanPlayer(team);
					game.players[1 - team] = new Player(-team);
					dialog.dispose();
					return team;
				} else
					return new IOException("Bad response from server:\n" + response);
			} else
				return new IOException("Not a dama server");
		} catch (ClosedChannelException e) {
			return e;
		} catch (IOException e) {
			dialog.dispose();
			return e;
		}
	}
}
