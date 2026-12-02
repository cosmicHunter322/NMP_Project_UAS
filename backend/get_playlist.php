<?php
require_once("koneksi.php");

try {
    $stmt = $c->prepare("SELECT * FROM playlists ORDER BY id ASC");
    $stmt->execute();
    $result = $stmt->get_result();

    $array = array();
    while ($row = $result->fetch_assoc()) {
        $id = $row["id"];
        $stmt2 = $c->prepare("SELECT s.* FROM playlists_songs AS ps JOIN songs AS s ON ps.songs_id = s.id WHERE ps.playlists_id = ?");
        $stmt2->bind_param("i", $id);
        $stmt2->execute();
        $row["songs"] = $stmt2->get_result()->fetch_all(MYSQLI_ASSOC);
        $array[] = $row;
    }
    echo json_encode(["result" => "SUCCESS", "data" => $array]);
} catch (Exception $e) {
    echo json_encode(["result" => "ERROR", "message" => $e->getMessage()]);
}
?>