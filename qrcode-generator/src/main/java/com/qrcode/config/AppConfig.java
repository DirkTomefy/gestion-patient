package com.qrcode.config;

import java.nio.file.Path;

import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class AppConfig {
    private final String qrcodeUrl;
    private final Path directory;
    private final String filePath;
    private final String fileExtension;
    private final int moduleSize;
    private final int quietZone;
    private final ErrorCorrectionLevel errorCorrection;

    public AppConfig(Env env) {
        this.qrcodeUrl = env.require("QRCODE_URL");
        this.directory = Path.of(env.require("DIRECTORY"));
        this.filePath = env.get("FILE_PATH", "patient/{id}/qrcode/{id}_qrcode.{ext}");
        this.fileExtension = env.get("FILE_EXTENSION", "png").toLowerCase();
        this.moduleSize = env.get("QRCODE_MODULE_SIZE", 10, Integer::parseInt);
        this.quietZone = env.get("QRCODE_QUIET_ZONE", 4, Integer::parseInt);
        this.errorCorrection = env.get("QRCODE_EC_LEVEL", ErrorCorrectionLevel.M,
                s -> ErrorCorrectionLevel.valueOf(s.toUpperCase()));
    }

    public String getQrcodeUrl() { return qrcodeUrl; }

    public Path getDirectory() { return directory; }

    public String getFilePath() { return filePath; }

    public String getFileExtension() { return fileExtension; }

    public int getModuleSize() { return moduleSize; }

    public int getQuietZone() { return quietZone; }

    public ErrorCorrectionLevel getErrorCorrection() { return errorCorrection; }
}
