<?php
// 1. Activer l'affichage des erreurs pour voir ce qui cloche
ini_set('display_errors', 1);
error_reporting(E_ALL);

header('Content-Type: application/json; charset=utf-8');

// 2. Vérifier si le fichier service existe
$servicePath = __DIR__ . '/service/PositionService.php';
if (!file_exists($servicePath)) {
    die(json_encode(["error" => "Fichier introuvable : " . $servicePath]));
}

include_once $servicePath;

try {
    $cs = new PositionService();
    $positions = $cs->getAll();
    // 3. Toujours renvoyer un objet JSON
    echo json_encode(["positions" => $positions]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["error" => $e->getMessage()]);
}
