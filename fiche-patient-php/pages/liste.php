<?php

declare(strict_types=1);

$recherche = trim((string) ($_GET['q'] ?? ''));

$sql = 'SELECT u.id, u.nom, u.prenom, p.sexe, p.date_naissance, p.cin,
               (SELECT COUNT(*) FROM consultation c WHERE c.patient_id = p.id) AS nb_consultations
        FROM patient p JOIN utilisateur u ON u.id = p.id';
$parametres = [];
if ($recherche !== '') {
    $sql .= ' WHERE u.nom LIKE :nom OR u.prenom LIKE :prenom OR p.cin LIKE :cin';
    $motif = '%' . $recherche . '%';
    $parametres = ['nom' => $motif, 'prenom' => $motif, 'cin' => $motif];
}
$sql .= ' ORDER BY u.nom, u.prenom';

$requete = db()->prepare($sql);
$requete->execute($parametres);
$patients = $requete->fetchAll();

entete('Patients');
?>
<h1>Patients</h1>

<form method="get" action="/">
    <input type="search" name="q" value="<?= e($recherche) ?>" placeholder="Nom, prénom ou CIN" aria-label="Rechercher">
    <button type="submit">Rechercher</button>
</form>

<?php if (!$patients): ?>
    <p>Aucun patient trouvé.</p>
<?php else: ?>
<table>
    <thead><tr><th>Nom</th><th>Sexe</th><th>Naissance</th><th>CIN</th><th>Consultations</th></tr></thead>
    <tbody>
    <?php foreach ($patients as $p): ?>
        <tr>
            <td><a href="/patient/<?= (int) $p['id'] ?>"><?= e(trim($p['nom'] . ' ' . $p['prenom'])) ?></a></td>
            <td><?= $p['sexe'] === 'F' ? 'Féminin' : 'Masculin' ?></td>
            <td><?= e(date_fr($p['date_naissance'])) ?></td>
            <td><?= e($p['cin']) ?></td>
            <td><?= (int) $p['nb_consultations'] ?></td>
        </tr>
    <?php endforeach; ?>
    </tbody>
</table>
<?php endif; ?>
<?php pied();
