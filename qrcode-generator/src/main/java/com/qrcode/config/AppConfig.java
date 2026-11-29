package com.qrcode.config;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;

import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public record AppConfig(
        URI apiUrl,
        String apiKey,
        Duration httpTimeout,
        String idField,
        String qrcodeUrl,
        Path directory,
        String filePath,
        String fileExtension,
        int moduleSize,
        int quietZone,
        ErrorCorrectionLevel errorCorrection) {
    public static AppConfig from(Env env) {
        return new AppConfig(
                URI.create(env.require("API_URL")),
                env.require("API_KEY"),
                env.get("HTTP_TIMEOUT_SECS", Duration.ofSeconds(10), s -> Duration.ofSeconds(Long.parseLong(s))),
                env.get("ID_FIELD", "id"),
                env.require("QRCODE_URL"),
                Path.of(env.require("DIRECTORY")),
                env.get("FILE_PATH", "patient/{id}/qrcode/{id}_qrcode.{ext}"),
                env.get("FILE_EXTENSION", "png").toLowerCase(),
                env.get("QRCODE_MODULE_SIZE", 10, Integer::parseInt),
                env.get("QRCODE_QUIET_ZONE", 4, Integer::parseInt),
                env.get("QRCODE_EC_LEVEL", ErrorCorrectionLevel.M, s -> ErrorCorrectionLevel.valueOf(s.toUpperCase())));
    }
}
