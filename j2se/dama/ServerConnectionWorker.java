package dama;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.channels.Channels;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ServerSocketChannel;
import javax.swing.JDialog;

// $VF: renamed from: f
final class ServerConnectionWorker extends SwingWorker {
	// $VF: renamed from: a javax.swing.JDialog
	// $VF: synthetic field
	private JDialog dialog;
	// $VF: renamed from: a c
	// $VF: synthetic field
	private NetworkPlayer networkTask;
	// $VF: renamed from: b c
	// $VF: synthetic field
	private NetworkPlayer player;

	ServerConnectionWorker(NetworkPlayer player, JDialog dialog, NetworkPlayer networkTask) {
		this.player = player;
		this.dialog = dialog;
		this.networkTask = networkTask;
	}

	// $VF: renamed from: a () java.lang.Object
	@Override
	public final Object construct() {
		try {
			player.serverSocket = ServerSocketChannel.open();
			ServerSocket listenSocket = player.serverSocket.socket();
			listenSocket.bind(new InetSocketAddress(1985), 1);
			player.socket = player.serverSocket.accept();
			listenSocket.close();
			player.out = new PrintWriter(Channels.newWriter(player.socket, "us-ascii"), true);
			player.in = new BufferedReader(Channels.newReader(player.socket, "us-ascii"));
			dialog.dispose();
			player.out.println("220 Dama server 1.0 ready");
			new Thread(networkTask).start();
			return null;
		} catch (ClosedChannelException e) {
			return e;
		} catch (IOException e) {
			dialog.dispose();
			return e;
		}
	}
}
