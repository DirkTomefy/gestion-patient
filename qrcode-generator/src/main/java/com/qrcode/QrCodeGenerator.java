package com.qrcode;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import com.qrcode.qr.QrEncoder;
import com.qrcode.storage.ImageStorage;
import com.qrcode.util.Template;

public class QrCodeGenerator {
    private final String urlTemplate;
    private final QrEncoder encoder;
    private final ImageStorage storage;

    public QrCodeGenerator(String urlTemplate, QrEncoder encoder, ImageStorage storage) {
        this.urlTemplate = urlTemplate;
        this.encoder = encoder;
        this.storage = storage;
    }

    public Path generate(String id) throws Exception {
        String content = Template.fill(urlTemplate, Map.of("id", id));
        return storage.save(id, encoder.encode(content));
    }

    public boolean delete(String id) throws IOException {
        return storage.delete(id);
    }
}
