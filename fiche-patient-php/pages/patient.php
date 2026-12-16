<?php

declare(strict_types=1);

$fiche = null;
$erreur = null;
if ($id > 0) {
    try {
        $fiche = api('/api/patient', ['id' => $id]);
    } catch (RuntimeException | JsonException $ex) {
        $erreur = $ex->getMessage();
    }
}

if ($erreur !== null) {
    http_response_code(502);
    entete('Erreur');
    echo '<p><a href="/">&larr; Patients</a></p><h1>Fiche indisponible</h1><p>' . e($erreur) . '</p>';
    pied();
    exit;
}

if (!$fiche) {
    http_response_code(404);
    entete('Patient introuvable');
    echo '<p><a href="/">&larr; Patients</a></p><h1>Patient introuvable</h1>';
    pied();
    exit;
}

function parametres_affiches(array $filles): array
{
    usort($filles, fn($a, $b) => [$a['parametre']['ordre'], $a['parametre']['id']]
        <=> [$b['parametre']['ordre'], $b['parametre']['id']]);
    $parCode = [];
    foreach ($filles as $p) {
        $parCode[$p['parametre']['code']] = $p;
    }
    $systolique = $parCode['TENSION_SYSTOLIQUE'] ?? null;
    $diastolique = $parCode['TENSION_DIASTOLIQUE'] ?? null;

    $lignes = [];
    foreach ($filles as $p) {
        $code = $p['parametre']['code'];
        if ($systolique && $diastolique && $code === 'TENSION_DIASTOLIQUE') {
            continue;
        }
        if ($systolique && $diastolique && $code === 'TENSION_SYSTOLIQUE') {
            $lignes[] = ['Tension', nombre($systolique['valeur']) . '/' . nombre($diastolique['valeur'])
                . ' ' . $systolique['parametre']['unite']];
            continue;
        }
        $lignes[] = [$p['parametre']['libelle'], nombre($p['valeur']) . ' ' . $p['parametre']['unite']];
    }
    return $lignes;
}

$patient = $fiche['patient'];
$consultations = $fiche['consultations'] ?? [];
$naissance = new DateTimeImmutable($patient['dateNaissance']);
$age = $naissance->diff(new DateTimeImmutable('today'))->y;
$qrcode = config('QRCODE_IMAGE_URL');
$nom = trim($patient['nom'] . ' ' . ($patient['prenom'] ?? ''));

entete($nom);
?>
<p><a href="/">&larr; Patients</a></p>
<h1><?= e($nom) ?></h1>

<section class="fiche">
    <dl>
        <dt>Identifiant</dt><dd><?= (int) $patient['id'] ?></dd>
        <dt>Sexe</dt><dd><?= $patient['sexe'] === 'F' ? 'Féminin' : 'Masculin' ?></dd>
        <dt>Date de naissance</dt><dd><?= e(date_fr($patient['dateNaissance'])) ?> (<?= $age ?> ans)</dd>
        <dt>Lieu de naissance</dt><dd><?= e($patient['lieuNaissance']) ?></dd>
        <dt>Situation matrimoniale</dt><dd><?= e($patient['situationMatrimoniale']) ?></dd>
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
<?php $lignes = $c['ordonnance']['lignes'] ?? []; ?>
<article class="consultation">
    <h3><?= e(date_fr($c['dateHeure'], true)) ?> — <?= e($c['etablissement']['nom']) ?></h3>
    <p class="secondaire">
        Dr <?= e(trim($c['medecin']['nom'] . ' ' . ($c['medecin']['prenom'] ?? ''))) ?>
        <?= !empty($c['etablissement']['adresse']) ? '· ' . e($c['etablissement']['adresse']) : '' ?>
    </p>

    <?php if (!empty($c['filles'])): ?>
    <ul class="parametres">
        <?php foreach (parametres_affiches($c['filles']) as [$libelle, $valeur]): ?>
        <li><strong><?= e($libelle) ?></strong> <?= e($valeur) ?></li>
        <?php endforeach; ?>
    </ul>
    <?php endif; ?>

    <h4>Ordonnance</h4>
    <?php if (empty($c['ordonnance'])): ?>
        <p class="secondaire">Aucune ordonnance.</p>
    <?php else: ?>
        <p class="secondaire">
            Prescrite le <?= e(date_fr($c['ordonnance']['dateHeure'], true)) ?>
            par Dr <?= e(trim($c['ordonnance']['medecin']['nom'] . ' ' . ($c['ordonnance']['medecin']['prenom'] ?? ''))) ?>
        </p>
    <?php endif; ?>
    <?php if ($lignes): ?>
    <table>
        <thead><tr><th>Médicament</th><th>Type</th><th>Posologie</th><th>Durée</th></tr></thead>
        <tbody>
        <?php foreach ($lignes as $l): ?>
            <tr>
                <td><?= e($l['medicament']['libelle']) ?></td>
                <td><?= e($l['medicament']['type']['libelle'] ?? '') ?></td>
                <td><?= e($l['posologie']) ?></td>
                <td><?= (int) $l['nbJours'] ?> jour(s)</td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
    <?php endif; ?>
</article>
<?php endforeach; ?>
<?php pied();
