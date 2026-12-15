<?php

declare(strict_types=1);

function config(string $cle, ?string $defaut = null): ?string
{
    static $valeurs = null;
    if ($valeurs === null) {
        $valeurs = [];
        $fichier = dirname(__DIR__) . '/main-app/.env';
        if (is_readable($fichier)) {
            foreach (file($fichier, FILE_IGNORE_NEW_LINES) as $ligne) {
                $ligne = trim($ligne);
                if ($ligne === '' || $ligne[0] === '#' || !str_contains($ligne, '=')) {
                    continue;
                }
                [$k, $v] = array_map('trim', explode('=', $ligne, 2));
                if (strlen($v) >= 2 && ($v[0] === '"' || $v[0] === "'") && $v[-1] === $v[0]) {
                    $v = substr($v, 1, -1);
                }
                $valeurs[$k] = $v;
            }
        }
    }
    $env = getenv($cle);
    if ($env !== false && $env !== '') {
        return $env;
    }
    return isset($valeurs[$cle]) && $valeurs[$cle] !== '' ? $valeurs[$cle] : $defaut;
}

function db(): PDO
{
    static $pdo = null;
    if ($pdo === null) {
        $dsn = sprintf('mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
            config('DB_HOST', '127.0.0.1'), config('DB_PORT', '3306'), config('DB_NAME', 'gestion_patient'));
        $pdo = new PDO($dsn, config('DB_USER'), config('DB_PASSWORD'), [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
    }
    return $pdo;
}

function api(string $chemin, array $parametres = []): ?array
{
    $base = rtrim((string) config('API_URL', 'http://localhost:9080/test'), '/');
    $url = $base . $chemin . ($parametres ? '?' . http_build_query($parametres) : '');
    $contexte = stream_context_create(['http' => [
        'method' => 'GET',
        'header' => "Accept: application/json\r\nX-Api-Key: " . config('API_KEY', ''),
        'timeout' => (float) config('API_TIMEOUT', '5'),
        'ignore_errors' => true,
    ]]);
    $corps = @file_get_contents($url, false, $contexte);
    if ($corps === false) {
        throw new RuntimeException('API injoignable : ' . $url);
    }
    $statut = 0;
    foreach ($http_response_header ?? [] as $ligne) {
        if (preg_match('#^HTTP/\S+\s+(\d{3})#', $ligne, $m)) {
            $statut = (int) $m[1];
        }
    }
    if ($statut === 404) {
        return null;
    }
    if ($statut !== 200) {
        throw new RuntimeException('Réponse HTTP ' . $statut . ' de l\'API : ' . $url);
    }
    return json_decode($corps, true, 512, JSON_THROW_ON_ERROR);
}

function e(mixed $valeur): string
{
    return htmlspecialchars((string) ($valeur ?? ''), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function date_fr(?string $date, bool $avecHeure = false): string
{
    if ($date === null || $date === '') {
        return '';
    }
    return (new DateTimeImmutable($date))->format($avecHeure ? 'd/m/Y H:i' : 'd/m/Y');
}

function nombre(mixed $valeur): string
{
    return $valeur === null ? '' : rtrim(rtrim(number_format((float) $valeur, 1, ',', ' '), '0'), ',');
}

function entete(string $titre): void
{
    echo '<!DOCTYPE html><html lang="fr"><head><meta charset="UTF-8">'
        . '<meta name="viewport" content="width=device-width, initial-scale=1">'
        . '<title>' . e($titre) . ' | Fiche patient</title>'
        . '<link rel="stylesheet" href="/style.css"></head><body><main>';
}

function pied(): void
{
    echo '</main></body></html>';
}
