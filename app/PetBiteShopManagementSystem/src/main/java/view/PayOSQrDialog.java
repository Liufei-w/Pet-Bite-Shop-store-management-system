package view;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLink;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PayOSQrDialog extends JDialog {
    private final PayOS payOS;
    private final long orderCode;
    private final BigDecimal amount;
    private final String description;
    private final JLabel qrLabel = new JLabel("Đang tạo mã QR...", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Chờ quét mã thanh toán...", SwingConstants.CENTER);
    private Timer pollingTimer;
    private boolean paymentSuccess = false;

    public PayOSQrDialog(Frame owner, PayOS payOS, long orderCode, BigDecimal amount, String description) {
        super(owner, "Thanh toán VietQR - Đơn #" + orderCode, true);
        this.payOS = payOS;
        this.orderCode = orderCode;
        this.amount = amount;
        this.description = description;

        setSize(380, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("<html><center>Số tiền: <b>" + formatCurrency(amount) + " VNĐ</b><br/>" + description + "</center></html>", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(header, BorderLayout.NORTH);

        qrLabel.setPreferredSize(new Dimension(280, 280));
        qrLabel.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 238), 1, true));
        add(qrLabel, BorderLayout.CENTER);

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setForeground(new Color(18, 57, 88));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(statusLabel, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (pollingTimer != null) {
                    pollingTimer.stop();
                }
            }
        });

        initPayment();
    }

    public boolean isPaymentSuccess() {
        return paymentSuccess;
    }

    private void initPayment() {
        new SwingWorker<ImageIcon, Void>() {
            private String errorMessage = "";

            @Override
            protected ImageIcon doInBackground() throws Exception {
                CreatePaymentLinkRequest request = CreatePaymentLinkRequest.builder()
                        .orderCode(orderCode)
                        .amount(amount.longValue())
                        .description(description)
                        .returnUrl("https://example.com")
                        .cancelUrl("https://example.com")
                        .build();

                CreatePaymentLinkResponse response = payOS.paymentRequests().create(request);
                String rawQr = response.getQrCode();

                BitMatrix matrix = new QRCodeWriter().encode(rawQr, BarcodeFormat.QR_CODE, 260, 260);
                BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
                return new ImageIcon(image);
            }

            @Override
            protected void done() {
                try {
                    qrLabel.setText(null);
                    qrLabel.setIcon(get());
                    startPollingStatus();
                } catch (Exception ex) {
                    errorMessage = ex.getMessage();
                    qrLabel.setText("Lỗi tạo QR: " + errorMessage);
                    statusLabel.setText("Không thể tạo mã thanh toán");
                    statusLabel.setForeground(new Color(200, 45, 50));
                }
            }
        }.execute();
    }

    private void startPollingStatus() {
        pollingTimer = new Timer(3000, e -> new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                PaymentLink info = payOS.paymentRequests().get(orderCode);
                return info.getStatus().toString();
            }

            @Override
            protected void done() {
                try {
                    String status = get();
                    if ("PAID".equalsIgnoreCase(status)) {
                        pollingTimer.stop();
                        paymentSuccess = true;
                        statusLabel.setForeground(new Color(34, 160, 95));
                        statusLabel.setText("Thanh toán thành công!");
                        JOptionPane.showMessageDialog(PayOSQrDialog.this,
                                "Đã nhận thanh toán đơn #" + orderCode,
                                "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else if ("CANCELLED".equalsIgnoreCase(status) || "EXPIRED".equalsIgnoreCase(status)) {
                        pollingTimer.stop();
                        statusLabel.setForeground(new Color(200, 45, 50));
                        statusLabel.setText("Giao dịch đã hủy hoặc hết hạn.");
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute());
        pollingTimer.start();
    }

    private String formatCurrency(BigDecimal value) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0");
        return df.format(value);
    }
}