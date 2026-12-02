<?php
require_once("koneksi.php");

$name = trim($_POST["name"] ?? "");
$email = trim($_POST["email"] ?? "");
$password = $_POST["password"] ?? "";

if ($name === "" || $email === "" || $password === "") {
    echo json_encode(["result" => "ERROR", "message" => "Semua field wajib diisi"]);
    exit;
}

try {
    $cek = $c->prepare("SELECT id FROM users WHERE email = ?");
    $cek->bind_param("s", $email);
    $cek->execute();
    if ($cek->get_result()->num_rows > 0) {
        echo json_encode(["result" => "ERROR", "message" => "Email sudah terdaftar"]);
        exit;
    }

    $stmt = $c->prepare("INSERT INTO users (name, email, password) VALUES (?, ?, ?)");
    $stmt->bind_param("sss", $name, $email, $password);
    $stmt->execute();

    echo json_encode(["result" => "SUCCESS", "user_id" => $c->insert_id]);
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>