import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class BankClientGUI extends JFrame {
    private BankInterface bankService;
    private String currentAccount;
    private JLabel lblBalance;
    private JTextArea txtNotifications;

    private static final String SERVER_HOST = "192.168.56.101";
    private static final int SERVER_PORT = 1099;
    private static final Color VKU_YELLOW = new Color(255, 195, 0);
    private static final Color VKU_DARK_BLUE = new Color(0, 51, 102);
    private static final Color VKU_WHITE = Color.WHITE;
    private static final Color VKU_BLACK = Color.BLACK;
    private static final Color VKU_LIGHT_GRAY = new Color(245, 245, 245);

    private class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallbackInterface {
        protected ClientCallbackImpl() throws RemoteException {
            super();
        }

        @Override
        public void notifyTransfer(String message) throws RemoteException {
            SwingUtilities.invokeLater(() -> {
                txtNotifications.append("\n════════════════════════════════════════\n");
                txtNotifications.append(" THÔNG BÁO CHUYỂN KHOẢN ĐẾN\n");
                txtNotifications.append("════════════════════════════════════════\n");
                txtNotifications.append(" " + message.replace("\n", "\n ") + "\n");
                txtNotifications.append("════════════════════════════════════════\n\n");
                txtNotifications.setCaretPosition(txtNotifications.getDocument().getLength());
                JOptionPane.showMessageDialog(BankClientGUI.this, message, "Thông báo chuyển khoản đến", JOptionPane.INFORMATION_MESSAGE);
                refreshAccountInfo();
            });
        }
    }

    public BankClientGUI() {
        setTitle("eBanking System - Đăng nhập");
        setSize(450, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        createLoginUI();
        connectToServer();
    }

    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry(SERVER_HOST, SERVER_PORT);
            bankService = (BankInterface) registry.lookup("BankService");
            System.out.println("Đã kết nối thành công đến server!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể kết nối đến server!\n\n" +
                            "Lỗi: " + e.getMessage() + "\n\n" +
                            "Hãy đảm bảo:\n" +
                            "1. Server đã được khởi động\n" +
                            "2. Địa chỉ server đúng: " + SERVER_HOST + "\n" +
                            "3. Port: " + SERVER_PORT,
                    "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void createLoginUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(VKU_WHITE);
        panel.setBorder(BorderFactory.createLineBorder(VKU_YELLOW, 4));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("ĐĂNG NHẬP EBANKING", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitle.setForeground(VKU_DARK_BLUE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        JLabel lblAccount = new JLabel("Số tài khoản:");
        lblAccount.setFont(new Font("Arial", Font.BOLD, 14));
        lblAccount.setForeground(VKU_BLACK);
        panel.add(lblAccount, gbc);

        JTextField txtAccount = new JTextField(15);
        txtAccount.setFont(new Font("Arial", Font.PLAIN, 14));
        txtAccount.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VKU_DARK_BLUE, 2),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        gbc.gridx = 1;
        panel.add(txtAccount, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPassword = new JLabel("Mật khẩu:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblPassword.setForeground(VKU_BLACK);
        panel.add(lblPassword, gbc);

        JPasswordField txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VKU_DARK_BLUE, 2),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        JButton btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 16));
        btnLogin.setBackground(VKU_YELLOW);
        btnLogin.setForeground(VKU_BLACK);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        JLabel lblInfo = new JLabel(
                "<html><center><b>Tài khoản mẫu:</b><br>" +
                        "TK: 01234, 01235, 01236<br>" +
                        "Mật khẩu: 123456</center></html>", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 13));
        lblInfo.setForeground(VKU_DARK_BLUE);
        gbc.gridy = 4;
        panel.add(lblInfo, gbc);

        txtPassword.addActionListener(e -> btnLogin.doClick());

        btnLogin.addActionListener(e -> {
            String account = txtAccount.getText().trim();
            String password = new String(txtPassword.getPassword());
            if (account.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                if (bankService.login(account, password)) {
                    currentAccount = account;
                    createMainUI();
                    ClientCallbackImpl callback = new ClientCallbackImpl();
                    bankService.registerCallback(currentAccount, callback);
                    JOptionPane.showMessageDialog(this,
                            "Đăng nhập thành công!\nChào mừng bạn đến với eBanking.",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Sai tài khoản hoặc mật khẩu!\nVui lòng thử lại.",
                            "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
                    txtPassword.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        add(panel);
    }

    private void createMainUI() {
        getContentPane().removeAll();
        setTitle("eBanking System - Tài khoản: " + currentAccount);
        setSize(820, 670);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createLineBorder(VKU_YELLOW, 5));
        mainPanel.setBackground(VKU_WHITE);

        // ===== THÔNG TIN TÀI KHOẢN =====
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VKU_BLACK, 3),
                "THÔNG TIN TÀI KHOẢN",
                0, 0, new Font("Arial", Font.BOLD, 16), VKU_DARK_BLUE));
        infoPanel.setBackground(VKU_WHITE);

        JLabel lblAccount = new JLabel(" Số tài khoản: " + currentAccount);
        lblAccount.setFont(new Font("Arial", Font.BOLD, 17));
        lblAccount.setForeground(VKU_BLACK);

        lblBalance = new JLabel(" Số dư: Đang tải...");
        lblBalance.setFont(new Font("Arial", Font.BOLD, 22));
        lblBalance.setForeground(new Color(0, 120, 0));

        JButton btnRefresh = new JButton("LÀM MỚI");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 15));
        btnRefresh.setBackground(VKU_YELLOW);
        btnRefresh.setForeground(VKU_BLACK);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btnRefresh.addActionListener(e -> refreshAccountInfo());

        infoPanel.add(lblAccount);
        infoPanel.add(lblBalance);
        infoPanel.add(btnRefresh);

        // ===== CHỨC NĂNG =====
        JPanel functionPanel = new JPanel(new GridLayout(2, 2, 18, 18));
        functionPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VKU_BLACK, 3),
                "CHỨC NĂNG",
                0, 0, new Font("Arial", Font.BOLD, 16), VKU_DARK_BLUE));
        functionPanel.setBackground(VKU_WHITE);

        JButton btnDeposit = createVKUButton("NẠP TIỀN", new Color(0, 150, 70));
        JButton btnWithdraw = createVKUButton("RÚT TIỀN", new Color(255, 140, 0));
        JButton btnTransfer = createVKUButton("CHUYỂN KHOẢN", new Color(0, 100, 200));
        JButton btnLogout = createVKUButton("ĐĂNG XUẤT", new Color(200, 40, 40));

        btnDeposit.addActionListener(e -> handleDeposit());
        btnWithdraw.addActionListener(e -> handleWithdraw());
        btnTransfer.addActionListener(e -> handleTransfer());
        btnLogout.addActionListener(e -> handleLogout());

        functionPanel.add(btnDeposit);
        functionPanel.add(btnWithdraw);
        functionPanel.add(btnTransfer);
        functionPanel.add(btnLogout);

        // ===== THÔNG BÁO =====
        JPanel notifPanel = new JPanel(new BorderLayout());
        notifPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VKU_BLACK, 3),
                "LỊCH SỬ GIAO DỊCH & THÔNG BÁO",
                0, 0, new Font("Arial", Font.BOLD, 16), VKU_DARK_BLUE));
        notifPanel.setBackground(VKU_WHITE);

        txtNotifications = new JTextArea(14, 50);
        txtNotifications.setEditable(false);
        txtNotifications.setFont(new Font("Monospaced", Font.PLAIN, 14));
        txtNotifications.setForeground(VKU_BLACK);
        txtNotifications.setBackground(VKU_LIGHT_GRAY);
        txtNotifications.setBorder(BorderFactory.createLineBorder(VKU_DARK_BLUE, 1));
        txtNotifications.setText("════════════════════════════════════════\n" +
                "   CHÀO MỪNG ĐẾN eBANKING SYSTEM - VKU\n" +
                "   Tài khoản: " + currentAccount + "\n" +
                "════════════════════════════════════════\n\n");

        JScrollPane scrollPane = new JScrollPane(txtNotifications);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        notifPanel.add(scrollPane);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(functionPanel, BorderLayout.CENTER);
        mainPanel.add(notifPanel, BorderLayout.SOUTH);
        add(mainPanel);

        revalidate();
        repaint();
        refreshAccountInfo();
    }

    private JButton createVKUButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 19));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    private void refreshAccountInfo() {
        try {
            AccountInfo info = bankService.getAccountInfo(currentAccount);
            if (info != null) {
                lblBalance.setText(" Số dư: " + String.format("%,d", (long)info.getBalance()) + " VND");
            } else {
                lblBalance.setText(" Số dư: Không có dữ liệu");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // === CÁC HÀM XỬ LÝ (GIỮ NGUYÊN) ===
    private void handleDeposit() {
        String input = JOptionPane.showInputDialog(this, "Nhập số tiền muốn nạp (VND):", "Nạp tiền", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double amount = Double.parseDouble(input.replace(",", ""));
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (bankService.deposit(currentAccount, amount)) {
                txtNotifications.append(String.format("[NẠP TIỀN] +%,d VND\n", (long)amount));
                JOptionPane.showMessageDialog(this, "Nạp tiền thành công!\n\nSố tiền: " + String.format("%,d", (long)amount) + " VND", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                refreshAccountInfo();
            } else {
                JOptionPane.showMessageDialog(this, "Nạp tiền thất bại!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void handleWithdraw() {
        String input = JOptionPane.showInputDialog(this, "Nhập số tiền muốn rút (VND):", "Rút tiền", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double amount = Double.parseDouble(input.replace(",", ""));
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (bankService.withdraw(currentAccount, amount)) {
                txtNotifications.append(String.format("[RÚT TIỀN] -%,d VND\n", (long)amount));
                JOptionPane.showMessageDialog(this, "Rút tiền thành công!\n\nSố tiền: " + String.format("%,d", (long)amount) + " VND", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                refreshAccountInfo();
            } else {
                JOptionPane.showMessageDialog(this, "Rút tiền thất bại!\n\nKiểm tra số dư trong tài khoản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void handleTransfer() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField txtToAccount = new JTextField();
        JTextField txtAmount = new JTextField();
        panel.add(new JLabel("Tài khoản nhận:"));
        panel.add(txtToAccount);
        panel.add(new JLabel("Số tiền (VND):"));
        panel.add(txtAmount);
        int result = JOptionPane.showConfirmDialog(this, panel, "Chuyển khoản", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String toAccount = txtToAccount.getText().trim();
                double amount = Double.parseDouble(txtAmount.getText().replace(",", ""));
                if (toAccount.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập tài khoản nhận!");
                    return;
                }
                if (toAccount.equals(currentAccount)) {
                    JOptionPane.showMessageDialog(this, "Không thể chuyển tiền cho chính mình!");
                    return;
                }
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Xác nhận chuyển khoản?\n\n" +
                                "Tài khoản nhận: " + toAccount + "\n" +
                                "Số tiền: " + String.format("%,d", (long)amount) + " VND",
                        "Xác nhận", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                if (bankService.transfer(currentAccount, toAccount, amount)) {
                    txtNotifications.append(String.format("[CHUYỂN KHOẢN] -%,d VND → TK: %s\n", (long)amount, toAccount));
                    JOptionPane.showMessageDialog(this,
                            "Chuyển khoản thành công!\n\n" +
                                    "Tài khoản nhận: " + toAccount + "\n" +
                                    "Số tiền: " + String.format("%,d", (long)amount) + " VND",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    refreshAccountInfo();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Chuyển khoản thất bại!\n\n" +
                                    "Kiểm tra:\n" +
                                    "- Số dư trong tài khoản\n" +
                                    "- Tài khoản nhận có tồn tại không",
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?", "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bankService.unregisterCallback(currentAccount);
                getContentPane().removeAll();
                createLoginUI();
                setSize(450, 280);
                setTitle("eBanking System - Đăng nhập");
                setLocationRelativeTo(null);
                revalidate();
                repaint();
                currentAccount = null;
                JOptionPane.showMessageDialog(this, "Đã đăng xuất thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankClientGUI client = new BankClientGUI();
            client.setVisible(true);
        });
    }
}