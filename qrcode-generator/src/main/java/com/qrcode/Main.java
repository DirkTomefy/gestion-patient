package com.qrcode;

import java.nio.file.Path;

import com.qrcode.config.AppConfig;
import com.qrcode.config.Env;
import com.qrcode.messaging.PatientListener;
import com.qrcode.qr.QrEncoder;
import com.qrcode.storage.ImageStorage;

public final class Main {
    public static void main(String[] args) {
        try {
            Path fichier = Path.of(".env");
            Env env = Env.load(fichier);
            AppConfig cfg = new AppConfig(env);
            System.out.println("Configuration : " + fichier.toAbsolutePath());
            QrCodeGenerator generator = new QrCodeGenerator(
                    cfg.getQrcodeUrl(),
                    new QrEncoder(cfg.getModuleSize(), cfg.getQuietZone(), cfg.getErrorCorrection()),
                    new ImageStorage(cfg.getDirectory(), cfg.getFilePath(), cfg.getFileExtension()));
            new PatientListener(env, generator).start();
        } catch (Exception e) {
            System.err.println("Erreur : " + (e.getMessage() != null ? e.getMessage() : e.toString()));
            System.exit(1);
        }
    }
}
