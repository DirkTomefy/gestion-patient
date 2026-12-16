<?php

declare(strict_types=1);

$recherche = trim((string) ($_GET['q'] ?? ''));

$patients = null;
$erreur = null;
try {
    $patients = api('/api/patients', $recherche !== '' ? ['q' => $recherche] : []);
} catch (RuntimeException | JsonException $ex) {
    $erreur = $ex->getMessage();
}

entete('Patients');
?>
<h1>Patients</h1>

<form method="get" action="/">
    <input type="search" name="q" value="<?= e($recherche) ?>" placeholder="Nom, prénom ou CIN" aria-label="Rechercher">
    <button type="submit">Rechercher</button>
</form>

<?php if ($erreur !== null): ?>
    <p>Liste indisponible : <?= e($erreur) ?></p>
<?php elseif (!$patients): ?>
    <p>Aucun patient trouvé.</p>
<?php else: ?>
<table>
    <thead><tr><th>Nom</th><th>Sexe</th><th>Naissance</th><th>CIN</th><th>Consultations</th></tr></thead>
    <tbody>
    <?php foreach ($patients as $p): ?>
        <tr>
            <td><a href="/patient/<?= (int) $p['id'] ?>"><?= e(trim($p['nom'] . ' ' . $p['prenom'])) ?></a></td>
            <td><?= $p['sexe'] === 'F' ? 'Féminin' : 'Masculin' ?></td>
            <td><?= e(date_fr($p['dateNaissance'])) ?></td>
            <td><?= e($p['cin']) ?></td>
            <td><?= (int) $p['nbConsultations'] ?></td>
        </tr>
    <?php endforeach; ?>
    </tbody>
</table>
<?php endif; ?>
<?php pied();
