<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json");

include "db.php";

// Base URL for images - Change this to your server URL
// For dev tunnel: https://k1zsv0c4-80.inc1.devtunnels.ms/Rentingmanagement/uploads/
// For localhost: http://localhost/rentingmanagement/uploads/
$base_url = "https://k1zsv0c4-80.inc1.devtunnels.ms/Rentingmanagement/uploads/";

// Fetch all equipments
$sql = "SELECT * FROM equipments ORDER BY id DESC";
$result = $conn->query($sql);

$equipments = [];

if ($result->num_rows > 0) {

    while ($row = $result->fetch_assoc()) {

        // Add full URL for image
        $image_url = "";
        if (!empty($row["image"])) {
            $image_url = $base_url . $row["image"];
        }
        
        // Map fields to match Android EquipmentData model
        $equipments[] = [
            "id" => strval($row["id"]),
            "name" => $row["equipment_name"],  // Map equipment_name to name
            "equipment_name" => $row["equipment_name"],
            "price_per_hour" => $row["price_per_hour"],
            "availability" => $row["availability"],
            "image_url" => $image_url,
            "specification" => $row["specification"],
            "type" => $row["type"],
            "year" => $row["year"],
            "model" => $row["model"],
            "fuel_type" => $row["fuel_type"],
            "power" => $row["power"],
            "insurance" => $row["insurance"],
            "description" => $row["description"]
        ];
    }

    echo json_encode([
        "status" => "success",
        "message" => "Data fetched successfully",
        "data" => $equipments
    ]);

} else {
    echo json_encode([
        "status" => "error",
        "message" => "No equipments found"
    ]);
}

$conn->close();
?>

