<?php
require_once("koneksi.php");

$id = (int) ($_GET["id"] ?? 0);
if ($id <= 0) {
    echo json_encode(["result" => "ERROR", "message" => "User ID tidak valid"]);
    exit;
}

try {
    $stmt = $c->prepare("SELECT id, name, email, bio FROM users WHERE id = ?");
    $stmt->bind_param("i", $id);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();

    if ($user) {
        echo json_encode(["result" => "SUCCESS", "data" => $user]);
    } else {
        echo json_encode(["result" => "ERROR", "message" => "User tidak ditemukan"]);
    }
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>