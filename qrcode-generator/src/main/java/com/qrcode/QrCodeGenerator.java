package com.qrcode;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import com.qrcode.qr.QrEncoder;
import com.qrcode.source.IdSource;
import com.qrcode.storage.ImageStorage;
import com.qrcode.util.Template;

public class QrCodeGenerator {
    public record Report(int generated, int skipped, int errors) {
        public boolean ok() { return errors == 0; }
    }

    private final IdSource source;
    private final String urlTemplate;
    private final QrEncoder encoder;
    private final ImageStorage storage;

    public QrCodeGenerator(IdSource source, String urlTemplate, QrEncoder encoder, ImageStorage storage) {
        this.source = source;
        this.urlTemplate = urlTemplate;
        this.encoder = encoder;
        this.storage = storage;
    }

    public Report run() throws Exception {
        List<String> ids = source.fetchIds();
        System.out.println(ids.size() + " élément(s) trouvé(s)");

        int generated = 0, skipped = 0, errors = 0;
        for (String id : ids) {
            if (!storage.shouldWrite(id)) {
                skipped++;
                System.out.println("[existe] " + id + " (relancer avec --override pour remplacer)");
                continue;
            }
            try {
                Path path = generate(id);
                generated++;
                System.out.println("[ok]     " + id + " -> " + path);
            } catch (Exception e) {
                errors++;
                System.err.println("[erreur] " + id + " : " + e.getMessage());
            }
        }
        return new Report(generated, skipped, errors);
    }

    public Path generate(String id) throws Exception {
        String content = Template.fill(urlTemplate, Map.of("id", id));
        return storage.save(id, encoder.encode(content));
    }
}
