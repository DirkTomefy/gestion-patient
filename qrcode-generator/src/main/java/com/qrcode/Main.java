package com.qrcode;

import com.qrcode.config.AppConfig;
import com.qrcode.config.Env;
import com.qrcode.messaging.PatientListener;
import com.qrcode.qr.QrEncoder;
import com.qrcode.source.JsonApiIdSource;
import com.qrcode.storage.ImageStorage;

public final class Main {
    public static void main(String[] args) {
        try {
            Arguments arguments = Arguments.parse(args);
            Env env = Env.load(arguments.envFile());
            AppConfig cfg = AppConfig.from(env);
            System.out.println("Configuration : " + arguments.envFile().toAbsolutePath());
            if (arguments.listen()) {
                new PatientListener(env, build(cfg, true), storage(cfg, true)).start();
                return;
            }
            System.out.println("Source        : " + cfg.apiUrl());
            System.out.println("Fichiers existants : " + (arguments.override() ? "remplacés" : "conservés"));

            QrCodeGenerator.Report report = build(cfg, arguments.override()).run();

            System.out.printf("Terminé : %d généré(s), %d ignoré(s), %d erreur(s)%n",
                    report.generated(), report.skipped(), report.errors());
            System.exit(report.ok() ? 0 : 1);
        } catch (Exception e) {
            System.err.println("Erreur : " + (e.getMessage() != null ? e.getMessage() : e.toString()));
            System.exit(1);
        }
    }

    static QrCodeGenerator build(AppConfig cfg, boolean override) {
        return new QrCodeGenerator(
                new JsonApiIdSource(cfg.apiUrl(), cfg.apiKey(), cfg.idField(), cfg.httpTimeout()),
                cfg.qrcodeUrl(),
                new QrEncoder(cfg.moduleSize(), cfg.quietZone(), cfg.errorCorrection()),
                storage(cfg, override));
    }

    static ImageStorage storage(AppConfig cfg, boolean override) {
        return new ImageStorage(cfg.directory(), cfg.filePath(), cfg.fileExtension(), override);
    }
}
