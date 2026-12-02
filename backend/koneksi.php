<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try {
    $c = new mysqli("localhost", "root", "", "nmp_music");
    $c->set_charset("utf8mb4");
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
    die();
}
?>