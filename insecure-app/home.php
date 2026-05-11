<?php

session_start();

if(!isset($_SESSION['username'])){
    header("Location: index.php");
}

?>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Home</title>

  <style>

    body{
      margin:0;
      height:100vh;
      display:flex;
      justify-content:center;
      align-items:center;
      background:#f3f5f9;
      font-family:Arial;
    }

    .home-container{
      background:white;
      padding:50px;
      border-radius:25px;
      text-align:center;
      box-shadow:0 10px 30px rgba(0,0,0,0.08);
    }

    h1{
      margin-bottom:10px;
    }

    p{
      font-size:20px;
      margin-bottom:30px;
    }

    button{
      padding:15px 30px;
      border:none;
      border-radius:30px;
      background:black;
      color:white;
      cursor:pointer;
      font-size:16px;
    }

  </style>

</head>
<body>

  <div class="home-container">

    <h1>Welcome to the App</h1>

    <p>
      Hello,
      <?php echo $_SESSION['username']; ?>
    </p>

    <form action="logout.php" method="POST">
      <button type="submit">
        Logout
      </button>
    </form>

  </div>

</body>
</html>