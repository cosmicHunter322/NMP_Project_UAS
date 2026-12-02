<?php
require_once("koneksi.php");

$id = (int) ($_POST["id"] ?? 0);
$name = trim($_POST["name"] ?? "");
$bio = trim($_POST["bio"] ?? "");

if ($id <= 0 || $name === "") {
    echo json_encode(["result" => "ERROR", "message" => "Data tidak lengkap"]);
    exit;
}

try {
    $stmt = $c->prepare("UPDATE users SET name = ?, bio = ? WHERE id = ?");
    $stmt->bind_param("ssi", $name, $bio, $id);
    $stmt->execute();
    echo json_encode(["result" => "SUCCESS", "message" => "Profil diperbarui"]);
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>