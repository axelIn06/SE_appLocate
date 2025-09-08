<?php
header("Access-Control-Allow-Origin: *");

if (!isset($_GET['user']) || !isset($_GET['lat']) || !isset($_GET['lon'])) {
    die("Faltan parámetros");
}

$user = $_GET['user'];
$lat = $_GET['lat'];
$lon = $_GET['lon'];

$file = "coords.json";

if (file_exists($file)) {
    $data = json_decode(file_get_contents($file), true);
    if ($data === null) $data = [];
} else {
    $data = [];
}

$data[$user] = ["lat" => floatval($lat), "lon" => floatval($lon)];

file_put_contents($file, json_encode($data));
echo "OK";
?>
