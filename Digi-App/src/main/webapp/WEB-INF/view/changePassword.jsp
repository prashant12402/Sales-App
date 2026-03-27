<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Change Password</title>
    <link rel="stylesheet" href="./css/login.css">
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com">
    <link
        href="https://fonts.googleapis.com/css2?family=Poppins:ital,wght@0,100;0,200;0,300;0,400;0,500;0,600;0,700;0,800;0,900;1,100;1,200;1,300;1,400;1,500;1,600;1,700;1,800;1,900&family=Ubuntu+Sans:ital,wght@0,100..800;1,100..800&display=swap"
        rel="stylesheet">
    <script src="./externalJS/sweetalert2.all.min.js"></script>
    <script>
    
    const loginStatus = localStorage.getItem('loginStatus');

    if (!loginStatus || loginStatus !== 'loggedIn') {
     
        window.location.href = '/login';
    }

    </script>

</head>



<body class="ubuntu-sans-poopins" style="background-color: #f8f8f8;">

    <div class="container d-flex justify-content-center align-items-center min-vh-100">
        <div class="row" style="max-width: 900px;">
            <!-- Image Card -->
            <div class="col-md-6" style="padding-right: 0; padding-left: 0;">
                <div class="card h-100 d-flex justify-content-center align-items-center">
                    <img src="./img/changePwd.png" alt="Change Password Image" class="img-fluid" style="border-radius: 8px;">
                </div>
            </div>

            <!-- Login Card -->
            <div class="col-md-6" style="padding-left: 0;">
                <div class="card h-100 p-4">
                    <div class="p-5" style="width: 100%;">
                        <h3 class="text-center">Change Password</h3>
                        <form>
                            <div class="form-group">
                                <label for="newPassword">New Password</label>
                                <input type="newPassword" class="form-control" id="newPassword" name="newPassword" required>
                            </div>
                            <div class="form-group">
                                <label for="confirmPassword">Confirm Password</label>
                                <input type="confirmPassword" class="form-control" id="confirmPassword" name="confirmPassword" required>
                            </div>
                            <button type="button" class=" button btn-sm float-right"
                                id="changePwdBtn">Submit</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>


    <div class="footer-logo">
        <h6>Designed and Developed By <a href="http://doritech.in/">Doritech </a>Consultancy & Software Solutions.</h6>
    </div>
    <script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.3/dist/umd/popper.min.js"></script>
    <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>

</body>

</html>