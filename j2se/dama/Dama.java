package dama;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.IOException;
import java.net.UnknownHostException;
import java.nio.channels.ClosedChannelException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public final class Dama extends JFrame implements ActionListener, WindowListener {
	// $VF: renamed from: a javax.swing.JComboBox
	private JComboBox blackPlayerCombo;
	// $VF: renamed from: b javax.swing.JComboBox
	private JComboBox whitePlayerCombo;

	public static void main(String[] args) {
		setDefaultLookAndFeelDecorated(true);
		JDialog.setDefaultLookAndFeelDecorated(true);
		new Dama();
	}

	private Dama() {
		super("Dama");
		JMenuBar menuBar = new JMenuBar();
		JMenu menu = new JMenu("File");
		JMenuItem menuItem = new JMenuItem("Connetti ad una partita online");
		menu.add(menuItem);
		menuItem.addActionListener(this);
		menuItem = new JMenuItem("Exit");
		menu.add(menuItem);
		menuItem.addActionListener(this);
		menuBar.add(menu);
		menu = new JMenu("Help");
		menuItem = new JMenuItem("About...");
		menuItem.addActionListener(this);
		menu.add(menuItem);
		menuBar.add(menu);
		setJMenuBar(menuBar);
		setDefaultCloseOperation(3);
		JPanel whitePanel = new JPanel();
		whitePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("White Player"), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		whitePlayerCombo = new JComboBox<>(new String[]{"Cpu Player", "Human Player", "Network Player"});
		whitePanel.add(whitePlayerCombo);
		getContentPane().add(whitePanel);
		JPanel blackPanel = new JPanel();
		blackPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Black Player"), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		blackPlayerCombo = new JComboBox<>(new String[]{"Cpu Player", "Human Player", "Network Player"});
		blackPlayerCombo.setSelectedIndex(1);
		blackPanel.add(blackPlayerCombo);
		getContentPane().add(blackPanel);
		JButton playButton = new JButton("Play");
		playButton.setDefaultCapable(true);
		playButton.addActionListener(this);
		getContentPane().setLayout(new GridLayout(3, 1));
		getContentPane().add(playButton);
		setIconImage(new ImageIcon(getClass().getClassLoader().getResource("images/icon.png")).getImage());
		pack();
		setResizable(false);
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension windowSize = getSize();
		setLocation((screenSize.width - windowSize.width) / 2, (screenSize.height - windowSize.height) / 2);
		setVisible(true);
	}

	@Override
	public final void actionPerformed(ActionEvent event) {
		if (event.getActionCommand().equals("Exit"))
			dispose();
		else if (event.getActionCommand().equals("About..."))
			JOptionPane.showMessageDialog(
				this,
				"Dama - un semplice gioco di Dama per java\nMatteo Croce <technoboy@email.it>\nhttp://teknoraver.campuslife.it/",
				"About...",
				1,
				new ImageIcon(getClass().getClassLoader().getResource("images/damabianca.png"))
			);
		else
			try {
				GameWindow game;
				if (event.getActionCommand().equals("Connetti ad una partita online")) {
					String host = JOptionPane.showInputDialog(this, "Host remoto", "127.1");
					if (host == null)
						return;

					game = new NetworkGameWindow(host);
				} else {
					Player whitePlayer = null;
					Player blackPlayer = null;
					switch (blackPlayerCombo.getSelectedIndex()) {
					case 0:
						blackPlayer = new CpuPlayer(-1);
						break;
					case 1:
						blackPlayer = new HumanPlayer(-1);
						break;
					case 2:
						blackPlayer = new NetworkPlayer(-1);
					}

					switch (whitePlayerCombo.getSelectedIndex()) {
					case 0:
						whitePlayer = new CpuPlayer(1);
						break;
					case 1:
						whitePlayer = new HumanPlayer(1);
						break;
					case 2:
						whitePlayer = new NetworkPlayer(1);
					}

					game = new GameWindow(blackPlayer, whitePlayer);
				}

				game.addWindowListener(this);
				setVisible(false);
				game.startGame();
			} catch (ClosedChannelException e) {
			} catch (UnknownHostException e) {
				JOptionPane.showMessageDialog(this, "Host sconosciuto:\n" + e.getLocalizedMessage(), "Errore", 0);
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, e.getLocalizedMessage(), "Errore", 0);
			}
	}

	@Override
	public final void windowClosed(WindowEvent event) {
		setVisible(true);
	}

	@Override
	public final void windowClosing(WindowEvent event) {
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
