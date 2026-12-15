<?php

declare(strict_types=1);

$patient = false;
if ($id > 0) {
    $requete = db()->prepare(
        'SELECT u.id, u.nom, u.prenom, p.sexe, p.date_naissance, p.lieu_naissance,
                p.situation_matrimoniale, p.nationalite, p.cin
         FROM patient p JOIN utilisateur u ON u.id = p.id
         WHERE p.id = ?');
    $requete->execute([$id]);
    $patient = $requete->fetch();
}

if (!$patient) {
    http_response_code(404);
    entete('Patient introuvable');
    echo '<p><a href="/">&larr; Patients</a></p><h1>Patient introuvable</h1>';
    pied();
    exit;
}

$requete = db()->prepare(
    'SELECT c.id, c.date_heure, e.nom AS etablissement, e.adresse,
            m.nom AS medecin_nom, m.prenom AS medecin_prenom,
            pa.pouls, pa.temperature, pa.tension_systolique, pa.tension_diastolique, pa.poids
     FROM consultation c
     JOIN etablissement e ON e.id = c.etablissement_id
     JOIN utilisateur m ON m.id = c.medecin_id
     LEFT JOIN parametre pa ON pa.consultation_id = c.id
     WHERE c.patient_id = ?
     ORDER BY c.date_heure DESC, c.id DESC');
$requete->execute([$id]);
$consultations = $requete->fetchAll();

$requete = db()->prepare(
    'SELECT o.consultation_id, me.libelle, l.posologie, l.nb_jours
     FROM ligne_ordonnance l
     JOIN ordonnance o ON o.id = l.ordonnance_id
     JOIN consultation c ON c.id = o.consultation_id
     JOIN medicament me ON me.id = l.medicament_id
     WHERE c.patient_id = ?
     ORDER BY l.id');
$requete->execute([$id]);
$lignes = [];
foreach ($requete->fetchAll() as $l) {
    $lignes[$l['consultation_id']][] = $l;
}

$naissance = new DateTimeImmutable($patient['date_naissance']);
$age = $naissance->diff(new DateTimeImmutable('today'))->y;
$qrcode = config('QRCODE_IMAGE_URL');
$nom = trim($patient['nom'] . ' ' . $patient['prenom']);

entete($nom);
?>
<p><a href="/">&larr; Patients</a></p>
<h1><?= e($nom) ?></h1>

<section class="fiche">
    <dl>
        <dt>Identifiant</dt><dd><?= (int) $patient['id'] ?></dd>
        <dt>Sexe</dt><dd><?= $patient['sexe'] === 'F' ? 'Féminin' : 'Masculin' ?></dd>
        <dt>Date de naissance</dt><dd><?= e(date_fr($patient['date_naissance'])) ?> (<?= $age ?> ans)</dd>
        <dt>Lieu de naissance</dt><dd><?= e($patient['lieu_naissance']) ?></dd>
        <dt>Situation matrimoniale</dt><dd><?= e($patient['situation_matrimoniale']) ?></dd>
        <dt>Nationalité</dt><dd><?= e($patient['nationalite']) ?></dd>
        <dt>N° CIN</dt><dd><?= e($patient['cin']) ?></dd>
    </dl>
    <?php if ($qrcode): ?>
        <img class="qrcode" src="<?= e(str_replace('{id}', (string) $patient['id'], $qrcode)) ?>"
             alt="QR code du patient" width="160" height="160" onerror="this.hidden = true">
    <?php endif; ?>
</section>

<h2>Consultations (<?= count($consultations) ?>)</h2>

<?php if (!$consultations): ?>
    <p>Aucune consultation.</p>
<?php endif; ?>

<?php foreach ($consultations as $c): ?>
<article class="consultation">
    <h3><?= e(date_fr($c['date_heure'], true)) ?> — <?= e($c['etablissement']) ?></h3>
    <p class="secondaire">
        Dr <?= e(trim($c['medecin_nom'] . ' ' . $c['medecin_prenom'])) ?>
        <?= $c['adresse'] ? '· ' . e($c['adresse']) : '' ?>
    </p>

    <?php if ($c['pouls'] !== null): ?>
    <ul class="parametres">
        <li><strong>Pouls</strong> <?= (int) $c['pouls'] ?> battements/min</li>
        <li><strong>Température</strong> <?= e(nombre($c['temperature'])) ?> °C</li>
        <li><strong>Tension</strong> <?= e(nombre($c['tension_systolique'])) ?>/<?= e(nombre($c['tension_diastolique'])) ?> cmHg</li>
        <li><strong>Poids</strong> <?= e(nombre($c['poids'])) ?> kg</li>
    </ul>
    <?php endif; ?>

    <h4>Ordonnance</h4>
    <?php if (empty($lignes[$c['id']])): ?>
        <p class="secondaire">Aucun médicament prescrit.</p>
    <?php else: ?>
    <table>
        <thead><tr><th>Médicament</th><th>Posologie</th><th>Durée</th></tr></thead>
        <tbody>
        <?php foreach ($lignes[$c['id']] as $l): ?>
            <tr>
                <td><?= e($l['libelle']) ?></td>
                <td><?= e($l['posologie']) ?></td>
                <td><?= (int) $l['nb_jours'] ?> jour(s)</td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
    <?php endif; ?>
</article>
<?php endforeach; ?>
<?php pied();
