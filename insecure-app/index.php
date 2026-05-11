<?php

session_start();

include("db.php");

if($_SERVER["REQUEST_METHOD"] == "POST"){

    $username = $_POST['username'];
    $email = $_POST['email'];
    $password = $_POST['password'];

    $sql = "INSERT INTO users(username, email, password)
    VALUES('$username', '$email', '$password')";

    mysqli_query($conn, $sql);

    $_SESSION['username'] = $username;

    header("Location: home.php");
    exit();
}

?>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Register</title>

  <style>

    *{
      margin:0;
      padding:0;
      box-sizing:border-box;
      font-family:Arial, Helvetica, sans-serif;
    }

    body{
      height:100vh;
      display:flex;
      justify-content:center;
      align-items:center;
      background:#f3f5f9;
    }

    .auth-container{
      width:400px;
      background:white;
      border-radius:30px;
      padding:40px 35px;
      box-shadow:0 10px 30px rgba(0,0,0,0.08);
    }

    .auth-title{
      text-align:center;
      margin-bottom:30px;
      font-size:28px;
      font-weight:bold;
      color:#111;
    }

    .input-group{
      margin-bottom:18px;
    }

    .input-group input{
      width:100%;
      padding:18px 20px;
      border:none;
      border-radius:18px;
      background:#f1f1f1;
      font-size:16px;
      outline:none;
    }

    .create-btn{
      width:100%;
      padding:18px;
      border:none;
      border-radius:40px;
      background:black;
      color:white;
      font-size:17px;
      font-weight:bold;
      cursor:pointer;
      margin-top:10px;
    }

    .login-section{
      margin-top:35px;
      text-align:center;
      font-size:16px;
      color:#555;
    }

    .login-section a{
      color:black;
      font-weight:bold;
      text-decoration:underline;
    }

  </style>
</head>

<body>

  <div class="auth-container">

    <h1 class="auth-title">Create Account</h1>

    <!-- FORMULARIO -->
    <form action="index.php" method="POST">

      <div class="input-group">
        <input 
          type="text"
          name="username"
          placeholder="Username"
          required
        >
      </div>

      <div class="input-group">
        <input 
          type="email"
          name="email"
          placeholder="Email"
          required
        >
      </div>

      <div class="input-group">
        <input 
          type="password"
          name="password"
          placeholder="Password"
          required
        >
      </div>

      <button type="submit" class="create-btn">
        Create account
      </button>

    </form>

    <div class="login-section">
      <span>Have an account?</span>
      <a href="login.php">Log in here</a>
    </div>

  </div>

</body>
</html>