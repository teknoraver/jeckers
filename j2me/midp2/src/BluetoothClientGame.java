import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.PrintStream;
import java.util.Vector;
import javax.bluetooth.BluetoothStateException;
import javax.bluetooth.DeviceClass;
import javax.bluetooth.DiscoveryAgent;
import javax.bluetooth.DiscoveryListener;
import javax.bluetooth.LocalDevice;
import javax.bluetooth.RemoteDevice;
import javax.bluetooth.ServiceRecord;
import javax.bluetooth.UUID;
import javax.microedition.io.Connector;
import javax.microedition.io.StreamConnection;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.List;
import javax.microedition.lcdui.Ticker;

// $VF: renamed from: i
final class BluetoothClientGame extends GameCanvas implements Runnable, DiscoveryListener {
	// $VF: renamed from: k java.util.Vector
	private Vector devices = new Vector();
	// $VF: renamed from: l javax.bluetooth.ServiceRecord
	private ServiceRecord serviceRecord;
	// $VF: renamed from: m java.util.Vector
	private Vector serviceUrls = new Vector();
	// $VF: renamed from: n java.io.InputStream
	private InputStream in;
	// $VF: renamed from: o java.io.PrintStream
	private PrintStream out;
	// $VF: renamed from: p boolean
	private boolean connected;
	// $VF: renamed from: q java.lang.Thread
	private Thread thread = new Thread(this);
	// $VF: renamed from: r javax.microedition.lcdui.List
	private List deviceList = new List(Translations.translate("Available devices"), 3);
	// $VF: renamed from: s java.lang.String
	private String selectedUrl;
	// $VF: renamed from: t int
	private int team;

	BluetoothClientGame() {
		super(3, 3);
		thread.start();
	}

	// $VF: renamed from: b () void
	final void setupPlayers() {
		if (connected)
			super.setupPlayers();
	}

	protected final void showNotify() {
		if (connected)
			super.showNotify();
	}

	// $VF: renamed from: run () void
	public final void run() {
		try {
			connected = connect();
			if (!connected)
				showError("Jeckers", Translations.translate("Can't connect"));
			else {
				Jeckers.getDisplay().setCurrent(this);
				deviceList = null;
				selectedUrl = null;
				devices = serviceUrls = null;
				serviceRecord = null;
				byte[] buffer = new byte[80];

				int length;
				byte greetingByte;
				for (length = 0; length < 80 && (greetingByte = (byte)in.read()) != 10 && greetingByte != -1; length++)
					buffer[length] = greetingByte;

				String greeting = new String(buffer, 0, length);
				new StringBuffer().append("Readed ").append(greeting).toString();
				if (greeting.length() >= 3 && greeting.substring(0, 3).equals("220")) {
					out.println("TEAM");
					out.flush();

					byte readByte;
					for (length = 0; length < 80 && (readByte = (byte)in.read()) != 10 && readByte != -1; length++)
						buffer[length] = readByte;

					String teamResponse = new String(buffer, 0, length);
					new StringBuffer().append("Readed ").append(teamResponse).toString();
					if (teamResponse.length() >= 3 && teamResponse.substring(0, 3).equals("250")) {
						team = Integer.parseInt(teamResponse.substring(9));
						players[team + 1] = new HumanPlayer(team);
						players[1 - team] = new Player(-team);
						if (team == 1) {
							viewDirection = -1;
							viewOrigin = 7;
						}

						new StringBuffer().append("My team is ").append(team).toString();
						Jeckers.getDisplay()
							.setCurrent(
								new Alert(
									Translations.translate("Game start"),
									Translations.translate("You are the " + (team == -1 ? "black" : "white") + " player"),
									GameCanvas.images[team + 8],
									AlertType.INFO
								)
							);
						setupPlayers();
						startGame();

						while (connected) {
							for (length = 0; length < 80 && (readByte = (byte)in.read()) != 10 && readByte != -1; length++)
								buffer[length] = readByte;

							String response = new String(buffer, 0, length);
							new StringBuffer().append("[Client] Readed \"").append(response).append('"').toString();
							if (response.length() > 3)
								switch (Integer.parseInt(response.substring(0, 3))) {
								case 221:
								case 222:
									showWinner(team);
									return;
								case 251:
								case 252:
									if (response.length() == 16) {
										currentMove = new Square[]{
											new Square(response.charAt(5) - '0', response.charAt(7) - '0'), new Square(response.charAt(12) - '0', response.charAt(14) - '0')
										};
										selectSquare(currentMove[0], true);
										cursor = currentMove[1];
										repaintSquare(cursor);

										try {
											Thread.sleep(1000L);
										} catch (InterruptedException e) {
										}

										super.makeMove(currentMove);
									}
								case 253:
								case 254:
								case 255:
								case 256:
									break;
								case 500:
								default:
									new StringBuffer().append("Bad response from server: ").append(response).toString();
								}
							else
								new StringBuffer().append("Bad response from server: ").append(response).toString();
						}
					} else
						throw new IOException(Translations.translate("Bad response from server: ") + teamResponse);
				} else
					throw new IOException(Translations.translate("Bad response from server: ") + greeting);
			}
		} catch (InterruptedIOException e) {
			e.printStackTrace();
			new StringBuffer().append("Exception: ").append(e).toString();
			connected = false;
			showWinner(-team);
		} catch (BluetoothStateException e) {
			e.printStackTrace();
			connected = false;
			new StringBuffer().append("Exception: ").append(e).toString();
			showError(Translations.translate("Bluetooth error"), Translations.translate("Can't use bluetooth"));
		} catch (IOException e) {
			e.printStackTrace();
			connected = false;
			new StringBuffer().append("Exception: ").append(e).toString();
			showError(Translations.translate("Bluetooth error"), Translations.translate("Got an error: ") + e.getMessage());
		}
	}

	// $VF: renamed from: a (j[]) void
	final void makeMove(Square[] move) {
		if (move != null && out != null) {
			out.println("MOVE " + move[0].row + "," + move[0].column + "," + move[1].row + "," + move[1].column);
			out.flush();
		}

		super.makeMove(move);
	}

	// $VF: renamed from: d () boolean
	private boolean connect() throws IOException {
		deviceList.setCommandListener(this);
		deviceList.setTicker(new Ticker(Translations.translate("Searching other devices")));
		Jeckers.getDisplay().setCurrent(deviceList);
		DiscoveryAgent discoveryAgent = LocalDevice.getLocalDevice().getDiscoveryAgent();
		discoveryAgent.startInquiry(10390323, this);

		try {
			synchronized (this) {
				wait();
			}
		} catch (InterruptedException e) {
		}

		deviceList.setTicker(new Ticker(Translations.translate("Search completed")));
		int deviceCount = devices.size();
		if (deviceCount <= 0)
			return false;

		for (int index = 0; index < deviceCount; index++) {
			RemoteDevice device = (RemoteDevice)devices.elementAt(index);
			String deviceName = device.getFriendlyName(true);
			new StringBuffer().append(index + 1).append(") ").append(device.getBluetoothAddress()).append(" (").append(deviceName).append(")").toString();
			discoveryAgent.searchServices(new int[]{6533}, new UUID[]{Jeckers.serviceUuid}, device, this);
			serviceRecord = null;

			try {
				synchronized (this) {
					wait();
				}
			} catch (InterruptedException e) {
			}

			if (serviceRecord != null) {
				new StringBuffer().append("Service found at: ").append(deviceName).toString();
				deviceList.append(deviceName, null);
				serviceUrls.addElement(serviceRecord.getConnectionURL(0, false));
			}
		}

		if (serviceUrls.isEmpty())
			return false;

		try {
			synchronized (deviceList) {
				deviceList.wait();
			}
		} catch (InterruptedException e) {
		}

		new StringBuffer().append("Connecting to: ").append(selectedUrl).toString();
		if (selectedUrl == null)
			return false;

		StreamConnection connection = (StreamConnection)Connector.open(selectedUrl);
		in = connection.openInputStream();
		out = new PrintStream(connection.openOutputStream());
		return true;
	}

	public final void deviceDiscovered(RemoteDevice device, DeviceClass deviceClass) {
		new StringBuffer().append("Device discovered: ").append(device.getBluetoothAddress()).toString();
		if (!devices.contains(device))
			devices.addElement(device);
	}

	public final void servicesDiscovered(int transactionId, ServiceRecord[] records) {
		serviceRecord = records[0];
	}

	public final void serviceSearchCompleted(int transactionId, int responseCode) {
		synchronized (this) {
			notify();
		}
	}

	public final void inquiryCompleted(int discoveryType) {
		synchronized (this) {
			notify();
		}
	}

	public final void commandAction(Command command, Displayable displayable) {
		if (command == List.SELECT_COMMAND) {
			selectedUrl = (String)serviceUrls.elementAt(deviceList.getSelectedIndex());
			synchronized (deviceList) {
				deviceList.notify();
			}
		} else
			super.commandAction(command, displayable);
	}

	// $VF: renamed from: c () void
	final void endGame() {
		if (out != null) {
			out.println("QUIT");
			out = null;
		}

		in = null;
		thread = null;
		super.endGame();
	}
}
