<?php
session_start();
include("db.php");

$error_message = ""; // Initialize error message variable

if ($_SERVER['REQUEST_METHOD'] == "POST") {

    $name = $_POST['name'];
    $email = $_POST['email'];
    $phone = $_POST['phone'];
    $password = $_POST['password'];

    // Check if the email is already registered
    $email_query = "SELECT * FROM users WHERE email='$email'";
    $email_result = mysqli_query($conn, $email_query);
    if (mysqli_num_rows($email_result) > 0) {
        $error_message = "Email address is already registered. Please use a different email.";
    }

    // Validate the phone number (must be exactly 10 digits)
    if (!preg_match('/^\d{10}$/', $phone)) {
        $error_message = "Please enter a 10-digit phone number";
    }

    if (!empty($email) && !empty($password) && !is_numeric($email) && empty($error_message)) {
        $query = "INSERT INTO users (name, email, phone, password) VALUES ('$name', '$email', '$phone', '$password')";
        mysqli_query($conn, $query);
        $_SESSION['success_message'] = "Registration successful. Please login.";
        header("Location: login.php");
        die;
    }
}
?>



<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Document</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">
 
  <!-- css link -->
<link rel="stylesheet" href="index.css">
<style>
  .error-message{
    font-size:1.5rem;
  }
  </style>

</head>
<body>
<div class="login-form-container signup-form-container">
  <a href="index.php"><span class="fas fa-times" id="close-login-form"></span></a>
  <form action="signup.php" method="post">
    <h3>SIGNUP</h3>
 
    <input type="text" name="name" placeholder="Name" class="box" required>
    <input type="email" name="email"  placeholder="Email" class="box" required>
    <input type="number" name="phone" placeholder="Phone No" class="box" required>
    <input type="password" name="password" placeholder="Create Password" class="box" required>
    <!-- <input type="password" name="confirm" placeholder="Confirm Password" class="box" required > -->
    
    <?php if (!empty($error_message)) : ?>
      <div class="error-message"><?php echo $error_message; ?></div>
    <?php endif; ?>
    <input type="submit" value="signup" class="btn">
    <p>Already an customer?<a class="login-btn" href="login.php">Login</a></p>
    </form>
</div>
  

  
</body>
</html>