<?php
require_once("koneksi.php");

if (isset($_POST["id"])) {
    $id = (int) $_POST["id"];
    try {
        $stmt = $c->prepare("UPDATE playlists SET num_likes = num_likes + 1 WHERE id = ?");
        $stmt->bind_param("i", $id);
        $stmt->execute();
        echo json_encode(["result" => "SUCCESS", "message" => "likes updated"]);
    } catch (Exception $e) {
        echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
    }
} else {
    echo json_encode(["result" => "ERROR", "message" => "id is required"]);
}
?>