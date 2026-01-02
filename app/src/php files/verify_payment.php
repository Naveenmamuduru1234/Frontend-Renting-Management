<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require "db.php";

// Razorpay API credentials - replace with your actual keys
$razorpay_key_id = "rzp_test_YOUR_KEY_ID";
$razorpay_key_secret = "YOUR_KEY_SECRET";

$razorpay_payment_id = isset($_POST['razorpay_payment_id']) ? trim($_POST['razorpay_payment_id']) : "";
$razorpay_order_id = isset($_POST['razorpay_order_id']) ? trim($_POST['razorpay_order_id']) : "";
$razorpay_signature = isset($_POST['razorpay_signature']) ? trim($_POST['razorpay_signature']) : "";
$booking_id = isset($_POST['booking_id']) ? intval($_POST['booking_id']) : 0;
$user_id = isset($_POST['user_id']) ? intval($_POST['user_id']) : 0;
$amount = isset($_POST['amount']) ? floatval($_POST['amount']) : 0;

// Validation
if (empty($razorpay_payment_id)) {
    echo json_encode([
        "status" => "error",
        "message" => "Payment ID is required"
    ]);
    exit;
}

// Verify signature (if order_id and signature are provided)
if (!empty($razorpay_order_id) && !empty($razorpay_signature)) {
    $generated_signature = hash_hmac('sha256', $razorpay_order_id . "|" . $razorpay_payment_id, $razorpay_key_secret);
    
    if ($generated_signature !== $razorpay_signature) {
        echo json_encode([
            "status" => "error",
            "message" => "Invalid payment signature"
        ]);
        exit;
    }
}

// Store payment record
$stmt = $conn->prepare("INSERT INTO payments (booking_id, user_id, razorpay_payment_id, razorpay_order_id, amount, status, created_at) VALUES (?, ?, ?, ?, ?, 'success', NOW())");
$stmt->bind_param("iissd", $booking_id, $user_id, $razorpay_payment_id, $razorpay_order_id, $amount);

if ($stmt->execute()) {
    $payment_id = $conn->insert_id;

    // Update booking payment status
    if ($booking_id > 0) {
        $updateBooking = $conn->prepare("UPDATE bookings SET payment_status = 'paid', payment_id = ? WHERE id = ?");
        $updateBooking->bind_param("ii", $payment_id, $booking_id);
        $updateBooking->execute();
        $updateBooking->close();
    }

    // Add to wallet/transactions (credit to owner)
    if ($booking_id > 0) {
        // Get equipment owner
        $getOwner = $conn->prepare("
            SELECT e.user_id 
            FROM bookings b 
            JOIN equipments e ON b.equipment_id = e.id 
            WHERE b.id = ?
        ");
        $getOwner->bind_param("i", $booking_id);
        $getOwner->execute();
        $ownerResult = $getOwner->get_result();
        
        if ($ownerRow = $ownerResult->fetch_assoc()) {
            $owner_id = $ownerRow['user_id'];
            
            // Add transaction for owner
            $ownerAmount = $amount * 0.85; // 85% to owner, 15% platform fee
            $transStmt = $conn->prepare("INSERT INTO transactions (user_id, type, amount, description, reference_id, created_at) VALUES (?, 'credit', ?, 'Equipment rental payment', ?, NOW())");
            $transStmt->bind_param("ids", $owner_id, $ownerAmount, $razorpay_payment_id);
            $transStmt->execute();
            $transStmt->close();

            // Update owner wallet
            $updateWallet = $conn->prepare("
                INSERT INTO wallet (user_id, balance) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE balance = balance + ?
            ");
            $updateWallet->bind_param("idd", $owner_id, $ownerAmount, $ownerAmount);
            $updateWallet->execute();
            $updateWallet->close();
        }
        $getOwner->close();
    }

    echo json_encode([
        "status" => "success",
        "message" => "Payment verified and recorded successfully",
        "payment_id" => $payment_id
    ]);
} else {
    echo json_encode([
        "status" => "error",
        "message" => "Failed to record payment"
    ]);
}

$stmt->close();
$conn->close();
?>
