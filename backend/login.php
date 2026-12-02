<?php
require_once("koneksi.php");

$email = trim($_POST["email"] ?? "");
$password = $_POST["password"] ?? "";

if ($email === "" || $password === "") {
    echo json_encode(["result" => "ERROR", "message" => "Email dan password wajib diisi"]);
    exit;
}

try {
    $stmt = $c->prepare("SELECT id, name, email, password, bio FROM users WHERE email = ?");
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($row = $result->fetch_assoc()) {
        if ($password === $row["password"]) {
            unset($row["password"]);
            echo json_encode(["result" => "SUCCESS", "data" => $row]);
        } else {
            echo json_encode(["result" => "ERROR", "message" => "Password salah"]);
        }
    } else {
        echo json_encode(["result" => "ERROR", "message" => "Email tidak ditemukan"]);
    }
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>