<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require "db.php";

$email = isset($_POST['email']) ? trim($_POST['email']) : "";

// Validation
if ($email == "") {
    echo json_encode([
        "status" => "error",
        "message" => "Email is required"
    ]);
    exit;
}

// Validate email format
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode([
        "status" => "error",
        "message" => "Invalid email format"
    ]);
    exit;
}

// Check user exists
$check = $conn->prepare("SELECT id FROM users WHERE email=?");
$check->bind_param("s", $email);
$check->execute();
$check->store_result();

if ($check->num_rows == 0) {
    echo json_encode([
        "status" => "error",
        "message" => "Email not found"
    ]);
    exit;
}

// Generate 6-digit OTP
$otp = sprintf("%06d", mt_rand(0, 999999));

// Set expiry time (10 minutes from now)
$expires_at = date("Y-m-d H:i:s", strtotime("+10 minutes"));

// Delete any existing OTPs for this email
$delete = $conn->prepare("DELETE FROM password_reset_otp WHERE email=?");
$delete->bind_param("s", $email);
$delete->execute();
$delete->close();

// Insert new OTP
$insert = $conn->prepare("INSERT INTO password_reset_otp (email, otp, expires_at) VALUES (?, ?, ?)");
$insert->bind_param("sss", $email, $otp, $expires_at);

if ($insert->execute()) {
    // In production, send email here using PHPMailer or mail()
    // For now, we'll just return success (OTP is stored in DB for verification)
    
    // Uncomment below to send actual email:
    /*
    $subject = "Agro Rent - Password Reset OTP";
    $message = "Your OTP for password reset is: $otp\n\nThis OTP is valid for 10 minutes.";
    $headers = "From: noreply@agrorent.com";
    mail($email, $subject, $message, $headers);
    */
    
    echo json_encode([
        "status" => "success",
        "message" => "OTP sent to your email",
        // Remove this in production - only for testing
        "debug_otp" => $otp
    ]);
} else {
    echo json_encode([
        "status" => "error",
        "message" => "Failed to generate OTP"
    ]);
}

$insert->close();
$check->close();
$conn->close();
?>
