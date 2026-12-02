<?php
require_once("koneksi.php");

try {
    $q = trim($_GET["q"] ?? "");
    if ($q !== "") {
        $like = "%$q%";
        $stmt = $c->prepare("SELECT * FROM songs WHERE song_name LIKE ? OR artist LIKE ? OR album LIKE ? ORDER BY id ASC");
        $stmt->bind_param("sss", $like, $like, $like);
    } else {
        $stmt = $c->prepare("SELECT * FROM songs ORDER BY id ASC");
    }
    $stmt->execute();
    $result = $stmt->get_result();

    $data = $result->fetch_all(MYSQLI_ASSOC);
    echo json_encode(["result" => "SUCCESS", "data" => $data]);
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>