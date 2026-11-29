package com.qrcode.qr;

import java.awt.image.BufferedImage;
import java.util.Map;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class QrEncoder {
    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;

    private final int moduleSize;
    private final int quietZone;
    private final ErrorCorrectionLevel errorCorrection;
    private final QRCodeWriter writer = new QRCodeWriter();

    public QrEncoder(int moduleSize, int quietZone, ErrorCorrectionLevel errorCorrection) {
        this.moduleSize = moduleSize;
        this.quietZone = quietZone;
        this.errorCorrection = errorCorrection;
    }

    public BufferedImage encode(String content) throws WriterException {
        return toImage(matrix(content));
    }

    private BitMatrix matrix(String content) throws WriterException {
        Map<EncodeHintType, Object> hints = Map.of(
                EncodeHintType.ERROR_CORRECTION, errorCorrection,
                EncodeHintType.MARGIN, quietZone,
                EncodeHintType.CHARACTER_SET, "UTF-8");
        return writer.encode(content, BarcodeFormat.QR_CODE, 0, 0, hints);
    }

    private BufferedImage toImage(BitMatrix m) {
        int size = m.getWidth() * moduleSize;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                img.setRGB(x, y, m.get(x / moduleSize, y / moduleSize) ? BLACK : WHITE);
            }
        }
        return img;
    }
}
