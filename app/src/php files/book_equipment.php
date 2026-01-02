<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include "db.php";

$equipment_id = $_POST["equipment_id"] ?? "";
$user_id      = $_POST["user_id"] ?? "";
$start_date   = $_POST["start_date"] ?? "";
$end_date     = $_POST["end_date"] ?? "";
$total_price  = $_POST["total_price"] ?? "";
$operator_id  = isset($_POST["operator_id"]) && $_POST["operator_id"] != "" ? intval($_POST["operator_id"]) : null;

// Required validation
if ($equipment_id == "" || $user_id == "" || $start_date == "" || $end_date == "") {
    echo json_encode([
        "status" => "error",
        "message" => "equipment_id, user_id, start_date, end_date are required"
    ]);
    exit;
}

// Convert datetime to date format for the database (DATE columns)
// Android sends: "2025-12-30 8:00 AM" but database expects "2025-01-10"
$start_date_only = date('Y-m-d', strtotime($start_date));
$end_date_only = date('Y-m-d', strtotime($end_date));

// Convert total_price to string since database column is VARCHAR
$total_price_str = strval($total_price);

// Insert booking
if ($operator_id !== null) {
    $stmt = $conn->prepare("
        INSERT INTO bookings (equipment_id, user_id, operator_id, start_date, end_date, total_price, booking_status)
        VALUES (?, ?, ?, ?, ?, ?, 'Pending')
    ");
    $stmt->bind_param("iiisss", $equipment_id, $user_id, $operator_id, $start_date_only, $end_date_only, $total_price_str);
} else {
    $stmt = $conn->prepare("
        INSERT INTO bookings (equipment_id, user_id, start_date, end_date, total_price, booking_status)
        VALUES (?, ?, ?, ?, ?, 'Pending')
    ");
    $stmt->bind_param("iisss", $equipment_id, $user_id, $start_date_only, $end_date_only, $total_price_str);
}

if ($stmt->execute()) {
    echo json_encode([
        "status" => "success",
        "message" => "Equipment booked successfully",
        "booking_id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "status" => "error",
        "message" => "Booking failed: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>
