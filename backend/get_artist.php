<?php
require_once("koneksi.php");

try {
    $name = trim($_GET["name"] ?? "");
    if ($name !== "") {
        $stmt = $c->prepare("SELECT * FROM artists WHERE name = ?");
        $stmt->bind_param("s", $name);
        $stmt->execute();
        $artist = $stmt->get_result()->fetch_assoc();

        if ($artist) {
            $stmtSongs = $c->prepare("SELECT * FROM songs WHERE artist = ?");
            $stmtSongs->bind_param("s", $name);
            $stmtSongs->execute();
            $artist["songs"] = $stmtSongs->get_result()->fetch_all(MYSQLI_ASSOC);
            echo json_encode(["result" => "SUCCESS", "data" => $artist]);
        } else {
            echo json_encode(["result" => "ERROR", "message" => "Artis tidak ditemukan"]);
        }
    } else {
        $stmt = $c->prepare("SELECT * FROM artists ORDER BY id ASC");
        $stmt->execute();
        echo json_encode(["result" => "SUCCESS", "data" => $stmt->get_result()->fetch_all(MYSQLI_ASSOC)]);
    }
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>