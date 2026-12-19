
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;

public class AES_GUI extends JFrame {

    private static final Color BG = new Color(0xEEF2F7);
    private static final Color PANEL = Color.WHITE;
    private static final Color ACCENT = new Color(0x1565C0);
    private static final Color TEXT = new Color(0x0F172A);
    private static final Color MUTED = new Color(0x475569);

    private JTextArea logArea;

    public AES_GUI() {
        setTitle("AES-256 Secure File Locker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(840, 520));

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        JLabel title = new JLabel("🔐  AES-256 Encryption / Decryption");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Encryption", buildEncryptPanel());
        tabs.addTab("Decryption", buildDecryptPanel());
        root.add(tabs, BorderLayout.CENTER);

        // Log
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));
        JLabel logLabel = new JLabel("Operation Log");
        logLabel.setForeground(MUTED);
        bottom.add(logLabel, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(0x0B1020));
        logArea.setForeground(new Color(0xE5E7EB));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBorder(new LineBorder(new Color(0xCBD5E1)));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(10, 150));
        bottom.add(scroll, BorderLayout.CENTER);

        root.add(bottom, BorderLayout.SOUTH);
        log("Ready.");
    }

    private JPanel buildEncryptPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel("Plaintext File:");
        lbl.setForeground(MUTED);
        card.add(lbl, c);

        JTextField inputField = createField();
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(inputField, c);

        JButton browseIn = primaryButton("Browse");
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        card.add(browseIn, c);

        c.gridy++;
        c.gridx = 0;
        JLabel outLbl = new JLabel("Output File (optional):");
        outLbl.setForeground(MUTED);
        card.add(outLbl, c);

        JTextField outField = createField();
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(outField, c);

        JButton browseOut = primaryButton("Browse");
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        card.add(browseOut, c);

        c.gridy++;
        c.gridx = 0;
        c.gridwidth = 3;
        c.insets = new Insets(20, 10, 0, 10);
        JButton encryptBtn = primaryButton("Encrypt File");
        encryptBtn.setPreferredSize(new Dimension(180, 38));
        card.add(encryptBtn, c);

        // Actions
        browseIn.addActionListener(e -> chooseOpen(inputField, "Select Plaintext File"));
        browseOut.addActionListener(e -> chooseSave(outField, "Select Output Encrypted File"));

        encryptBtn.addActionListener(e -> {
            encryptBtn.setEnabled(false);
            String in = inputField.getText().trim();
            String out = outField.getText().trim();
            if (in.isEmpty()) {
                warn("Please choose a plaintext file.");
                encryptBtn.setEnabled(true);
                return;
            }
            log("Starting encryption...");
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    try {
                        // 1) Generate key
                        byte[] key = AES_KeyGenerator.generate256BitKey();

                        // 2) Encrypt
                        Path outPath = null;
                        try {
                            outPath = AES_Encryptor.encryptFile(in, out.isEmpty() ? null : out, key);
                        } catch (Exception ex) {
                            throw ex;
                        }

                        // 3) Ask where to save the key (optional)
                        int choice = JOptionPane.showConfirmDialog(AES_GUI.this,
                                "Save the generated key now? (Recommended)\nIf you choose No, the key will be saved next to the plaintext file.",
                                "Save Key File", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        Path keyPath;
                        if (choice == JOptionPane.YES_OPTION) {
                            JFileChooser chooser = new JFileChooser();
                            chooser.setDialogTitle("Save Key File As");
                            chooser.setSelectedFile(AES_KeyGenerator.defaultKeyPathFor(Paths.get(in)).toFile());
                            int r = chooser.showSaveDialog(AES_GUI.this);
                            if (r == JFileChooser.APPROVE_OPTION) {
                                keyPath = chooser.getSelectedFile().toPath();
                            } else {
                                keyPath = AES_KeyGenerator.defaultKeyPathFor(Paths.get(in));
                            }
                        } else {
                            keyPath = AES_KeyGenerator.defaultKeyPathFor(Paths.get(in));
                        }
                        AES_KeyGenerator.saveKeyAsText(keyPath, key);
                        log("Key saved at: " + keyPath.toString());
                        log("Encrypted file: " + outPath.toString());
                    } catch (Exception ex) {
                        log("ERROR: " + ex.getMessage());
                        ex.printStackTrace();
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(AES_GUI.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    encryptBtn.setEnabled(true);
                }
            }.execute();
        });

        return card;
    }

    private JPanel buildDecryptPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel("Ciphertext (.enc) File:");
        lbl.setForeground(new Color(0x475569));
        card.add(lbl, c);

        JTextField inputField = createField();
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(inputField, c);

        JButton browseIn = primaryButton("Browse");
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        card.add(browseIn, c);

        c.gridy++;
        c.gridx = 0;
        JLabel outLbl = new JLabel("Output File (optional):");
        outLbl.setForeground(new Color(0x475569));
        card.add(outLbl, c);

        JTextField outField = createField();
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(outField, c);

        JButton browseOut = primaryButton("Browse");
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        card.add(browseOut, c);

        c.gridy++;
        c.gridx = 0;
        c.gridwidth = 3;
        c.insets = new Insets(20, 10, 0, 10);
        JButton decryptBtn = primaryButton("Decrypt File");
        decryptBtn.setPreferredSize(new Dimension(180, 38));
        card.add(decryptBtn, c);

        // Actions
        browseIn.addActionListener(e -> chooseOpen(inputField, "Select Ciphertext File"));
        browseOut.addActionListener(e -> chooseSave(outField, "Select Output Decrypted File"));

        decryptBtn.addActionListener(e -> {
            decryptBtn.setEnabled(false);
            String enc = inputField.getText().trim();
            String out = outField.getText().trim();
            if (enc.isEmpty()) {
                warn("Please choose a ciphertext (.enc) file.");
                decryptBtn.setEnabled(true);
                return;
            }
            log("Starting decryption...");
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    try {
                        Path encPath = Paths.get(enc);

                        // 1) Try to find sibling key file automatically
                        byte[] key = AES_Decryptor.tryLoadSiblingKey(encPath);
                        if (key == null) {
                            // Ask user to choose key manually
                            JFileChooser chooser = new JFileChooser();
                            chooser.setDialogTitle("Select Key File (_key.txt)");
                            int r = chooser.showOpenDialog(AES_GUI.this);
                            if (r == JFileChooser.APPROVE_OPTION) {
                                key = AES_KeyGenerator.loadKeyFromText(chooser.getSelectedFile().toPath());
                            } else {
                                throw new IllegalStateException("Key file not provided.");
                            }
                        }

                        Path outPath = AES_Decryptor.decryptFile(enc, out.isEmpty() ? null : out, key);
                        log("Decrypted file: " + outPath.toString());
                    } catch (Exception ex) {
                        log("ERROR: " + ex.getMessage());
                        ex.printStackTrace();
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(AES_GUI.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    decryptBtn.setEnabled(true);
                }
            }.execute();
        });

        return card;
    }

    private JTextField createField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(Color.WHITE);
        tf.setForeground(TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xCBD5E1), 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return tf;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);                  // blue background
        b.setForeground(ACCENT);             // white text (always visible)
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0x1E88E5), 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // hover effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(0x1976D2));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(ACCENT);
            }
        });
        return b;
    }

    private void chooseOpen(JTextField target, String title) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        int r = chooser.showOpenDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void chooseSave(JTextField target, String title) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        int r = chooser.showSaveDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + java.time.LocalTime.now().withNano(0).toString() + "] " + s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void warn(String message) {
        // Log the warning and show a modal warning dialog on the EDT
        SwingUtilities.invokeLater(() -> {
            log("WARNING: " + message);
            JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AES_GUI().setVisible(true));
    }
}
