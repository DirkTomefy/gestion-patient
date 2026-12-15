<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/lib.php';

$chemin = parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH) ?: '/';

if (PHP_SAPI === 'cli-server' && !str_ends_with($chemin, '.php') && is_file(__DIR__ . $chemin)) {
    return false;
}

if ($chemin === '/' || $chemin === '/index.php') {
    require dirname(__DIR__) . '/pages/liste.php';
} elseif (preg_match('#^/patient/([1-9][0-9]{0,17})/?$#', $chemin, $m)) {
    $id = (int) $m[1];
    require dirname(__DIR__) . '/pages/patient.php';
} else {
    http_response_code(404);
    entete('Page introuvable');
    echo '<p><a href="/">&larr; Patients</a></p><h1>Page introuvable</h1>';
    pied();
}
