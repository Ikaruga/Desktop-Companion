import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DesktopCompanion extends JFrame {
    private final Random random = new Random();
    private final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    
    // Made these fields so the menu actions can modify them dynamically
    private String imagePath = "src/Media/Mikuuuu.png";
    private int imageSize = 150;
    private Timer teleportTimer;
    private JLabel label;

    public DesktopCompanion(){
        setUndecorated(true);
        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setType(Window.Type.UTILITY); // Hides taskbar from OS
        setBackground(new Color(0, 0, 0, 0)); // Transparent background

        // Initialize label and load initial image
        label = new JLabel();
        reloadAndScaleImage();
        add(label);
        pack();

        // Initial random spot
        teleportToRandomSpot();

        // Setup Timer (default 2.5 seconds)
        teleportTimer = new Timer(2500, e -> teleportToRandomSpot());
        teleportTimer.start();

        // Add a right-click mouse listener to open the settings menu
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger() || e.getButton() == MouseEvent.BUTTON3) {
                    showContextMenu(e.getComponent(), e.getX(), e.getY());
                }
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger() || e.getButton() == MouseEvent.BUTTON3) {
                    showContextMenu(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    // Helper method to reload and scale images on the fly
    private void reloadAndScaleImage() {
    if (imagePath.toLowerCase().endsWith(".gif")) {
        // Load GIFs directly without scaling to preserve their animation and transparency
        ImageIcon gifIcon = new ImageIcon(imagePath);
        label.setIcon(gifIcon);
    } else {
        // Scale normal PNG and JPG images as usual
        ImageIcon originalIcon = new ImageIcon(imagePath);
        Image scaledImage = originalIcon.getImage().getScaledInstance(imageSize, imageSize, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaledImage));
    }
    pack(); // Resize window container to match the image
    }

    // Creates the right-click popup menu
    private void showContextMenu(Component invoker, int x, int y) {
        JPopupMenu menu = new JPopupMenu();

        // Pause the timer while the menu is open so Miku stays still!
        menu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                teleportTimer.stop();
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                teleportTimer.start();
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                teleportTimer.start();
            }
        });

        JMenuItem changeImg = new JMenuItem("Upload Custom Image...");
        changeImg.addActionListener(e -> promptForNewImage());

        JMenuItem changeSize = new JMenuItem("Change Size...");
        changeSize.addActionListener(e -> promptForNewSize());

        JMenuItem changeSpeed = new JMenuItem("Change Speed (ms)...");
        changeSpeed.addActionListener(e -> promptForNewSpeed());

        JMenuItem exitApp = new JMenuItem("Exit");
        exitApp.addActionListener(e -> System.exit(0));

        menu.add(changeImg);
        menu.add(changeSize);
        menu.add(changeSpeed);
        menu.addSeparator();
        menu.add(exitApp);

        menu.show(invoker, x, y);
    }

        private void promptForNewImage() {

            JFileChooser fileChooser = new JFileChooser();
    
            // Create a filter that only allows common image formats
            FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Images (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif");
            fileChooser.setFileFilter(filter);

            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                imagePath = fileChooser.getSelectedFile().getAbsolutePath();
                reloadAndScaleImage();
            }
        }

        private void promptForNewSize() {
            if (imagePath.toLowerCase().endsWith(".gif")) {
                JOptionPane.showMessageDialog(this, 
                    "Animated GIFs display at their native resolution to preserve animation!", 
                    "Notice", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String input = JOptionPane.showInputDialog(this, "Enter new size in pixels:", imageSize);
            if (input != null) {
                try {
                    int newSize = Integer.parseInt(input.trim());
                    if (newSize > 10) {
                        imageSize = newSize;
                        reloadAndScaleImage();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid integer number.");
                }
            }
        }

    private void promptForNewSpeed() {
        String input = JOptionPane.showInputDialog(this, "Enter teleport delay in milliseconds (e.g., 2500):", teleportTimer.getDelay());
        if (input != null) {
            try {
                int newDelay = Integer.parseInt(input.trim());
                if (newDelay >= 100) {
                    teleportTimer.setDelay(newDelay);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid integer number.");
            }
        }
    }

    public void teleportToRandomSpot() {
       int maxX = screenSize.width - getWidth();
       int maxY = screenSize.height - getHeight();
       int randomX = random.nextInt(Math.max(1, maxX));
       int randomY = random.nextInt(Math.max(1, maxY));
       setLocation(randomX, randomY);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DesktopCompanion companion = new DesktopCompanion();
            companion.setVisible(true);
        });
    }
}