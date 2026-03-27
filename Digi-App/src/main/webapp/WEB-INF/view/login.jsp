<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Login Page</title>
        <link rel="stylesheet" href="./css/login.css">
        <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com">
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Public+Sans:ital,wght@0,100..900;1,100..900&display=swap"
            rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

    </head>

    <body class="Public-sans" style="background-color: #f8f8f8;">

        <div class="container d-flex justify-content-center align-items-center min-vh-100">
            <div class="row" style="max-width: 900px;">
                <div class="col-md-6" style="padding-right: 0; padding-left: 0;">
                    <div class="card h-100 d-flex justify-content-center align-items-center">
                        <img src="./img/loginImage.jpg" alt="Login Image" class="img-fluid"
                            style="border-radius: 8px;">
                    </div>
                </div>

                <div class="col-md-6" style="padding-left: 0;">
                    <div class="card h-100 p-4">
                        <div class="p-5" style="width: 100%;">
                            <h4 class="text-center mb-2 loginHead">Login to Digi-Rakshak</h4>
                            <form id="loginForm" class="mt-3">
                                <div class="form-group">
                                    <label for="username">Email</label>
                                    <input type="email" class="form-control" id="username" name="username" required
                                        placeholder="Enter your email"
                                        pattern="^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"
                                        title="Please enter a valid email address" aria-describedby="emailHelp">
                                    <small id="emailHelp" class="form-text text-muted">We'll never share your email with
                                        anyone else.</small>
                                    <div class="invalid-feedback">Please provide a valid email address.</div>
                                </div>

                                <div class="form-group">
                                    <label for="password">Password</label>
                                    <input type="password" class="form-control" id="password" name="password" required
                                        placeholder="Enter your password" minlength="4"
                                        title="Password must be at least 4 characters long"
                                        aria-describedby="passwordHelp">
                                    <div class="invalid-feedback">Password must be at least 4 characters long.</div>
                                </div>


                                <a href="#" class="d-block mb-2" data-toggle="modal" data-target="#forgotPasswordModal"
                                    style="color: gray;">Forgot Password?</a>

                                <button type="button" class="button btn float-right text-white"
                                    id="loginButton">Login</button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="forgotPasswordModal" tabindex="-1" role="dialog"
            aria-labelledby="forgotPasswordModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="forgotPasswordModalLabel">Forgot Password</h5>
                        <button type="button" style="padding: 5px 10px 5px 10px;" data-dismiss="modal"
                            aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <form id="forgotPasswordForm">
                            <div class="form-group">
                                <label for="emailInput">Enter Email ID</label>
                                <input type="email" class="form-control" id="emailInput" placeholder="Enter your email"
                                    required>
                            </div>
                            <button type="button" class="button btn-sm float-right"
                                id="submitEmailButton">Submit</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="otpModal" tabindex="-1" role="dialog" aria-labelledby="otpModalLabel"
            aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="otpModalLabel">Enter OTP</h5>
                        <button type="button" style="padding: 5px 10px 5px 10px;" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <form id="otpForm">
                            <div class="d-flex justify-content-between">
                                <input type="text" class="form-control otp-input text-center mx-1" maxlength="1"
                                    required>
                                <input type="text" class="form-control otp-input text-center mx-1" maxlength="1"
                                    required>
                                <input type="text" class="form-control otp-input text-center mx-1" maxlength="1"
                                    required>
                                <input type="text" class="form-control otp-input text-center mx-1" maxlength="1"
                                    required>
                            </div>
                            <button type="button" class="button btn float-right mt-3" id="submitOtpButton">Submit
                                OTP</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="resetPasswordModal" tabindex="-1" role="dialog"
            aria-labelledby="resetPasswordModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="resetPasswordModalLabel">Reset Password</h5>
                        <button type="button" style="padding: 5px 10px 5px 10px;" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <form id="resetPasswordForm">
                            <div class="form-group">
                                <label for="newPassword">New Password</label>
                                <input type="password" class="form-control" id="newPassword"
                                    placeholder="Enter new password" required>
                            </div>
                            <div class="form-group">
                                <label for="confirmPassword">Confirm Password</label>
                                <input type="password" class="form-control" id="confirmPassword"
                                    placeholder="Enter new password again" required>
                            </div>
                            <button type="button" class="button btn float-right mt-3" id="submitPasswordButton">Update
                                Password</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div id="loader" style="display:none; position:fixed; top:50%; left:50%; transform:translate(-50%, -50%);">
            <img src="https://i.gifer.com/ZZ5H.gif" width="80" height="80">
        </div>

        <div class="footer-logo">
            <h6>Designed and Developed By <a href="http://doritech.in/">Doritech </a>Consultancy & Software Solutions.
            </h6>
        </div>
        <script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.3/dist/umd/popper.min.js"></script>
        <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>

        <script>
            $(document).ready(function () {
                $(".otp-input").on("input", function () {
                    let inputVal = $(this).val();

                    // Allow only one digit
                    if (inputVal.length > 1) {
                        $(this).val(inputVal.charAt(0));
                    }

                    // Move to next input automatically
                    if (inputVal.length === 1) {
                        $(this).next(".otp-input").focus();
                    }
                });

                $(".otp-input").on("keydown", function (e) {
                    let key = e.which || e.keyCode;

                    // Move to previous input on Backspace
                    if (key === 8 && $(this).val() === "") {
                        $(this).prev(".otp-input").focus();
                    }
                });

                $(".otp-input").on("paste", function (e) {
                    e.preventDefault();
                    let pastedData = (e.originalEvent || e).clipboardData.getData("text").trim();

                    // Check if pasted data is 4 digits
                    if (/^\d{4}$/.test(pastedData)) {
                        let otpFields = $(".otp-input");
                        otpFields.each(function (index) {
                            $(this).val(pastedData.charAt(index));
                        });
                        otpFields.last().focus(); // Move focus to the last input
                    }
                });
            });

        </script>
        
        <script>

            // Global variable to store the user's email throughout the forgot password flow
            let email = ""; 

            // Function to show SweetAlert loader
            function showLoader() {
                Swal.fire({
                    title: "Processing...",
                    text: "Please wait",
                    allowOutsideClick: false,
                    showConfirmButton: false,
                    willOpen: () => {
                        Swal.showLoading();
                    }
                });
            }

            // Function to hide SweetAlert loader
            function hideLoader() {
                Swal.close();
            }

            // Step 1: Send OTP 
            $("#submitEmailButton").click(function () {
                // Get email from modal input
                email = $("#emailInput").val().trim();

                if (!email) {
                    Swal.fire("Error", "Please enter a valid email", "error");
                    return;
                }

                showLoader();
                $.ajax({
                    url: "./sendOTP",
                    type: "POST",
                    data: { email: email },
                    success: function (response) {
                        hideLoader();
                        if (response.statusCode === 200) {
                            // Fix: Show success alert first, then open the modal
                            Swal.fire({
                                icon: 'success',
                                title: 'Success',
                                text: "OTP sent successfully to " + email,
                            }).then(() => {
                                $("#forgotPasswordModal").modal("hide");
                                $("#otpModal").modal("show");
                            });
                        } else {
                            Swal.fire("Error", response.message || "Failed to send OTP", "error");
                        }
                    },
                    error: function () {
                        hideLoader();
                        Swal.fire("Error", "Something went wrong! Failed to connect to server.", "error");
                    }
                });
            });

            // Step 2: Verify OTP 
            $("#submitOtpButton").click(function () {
                let enteredOtp = $(".otp-input").map(function () {
                    return $(this).val();
                }).get().join("");

                if (enteredOtp.length !== 4) {
                    Swal.fire("Error", "Please enter a 4-digit OTP", "error");
                    return;
                }

                showLoader();

                $.ajax({
                    url: "verifyOtp", // New API endpoint
                    type: "POST",
                    data: {
                        email: email,
                        otp: parseInt(enteredOtp) // OTP sent as integer
                    },
                    success: function (response) {
                        hideLoader();
                        if (response.statusCode === 200) {
                             Swal.fire({
                                icon: 'success',
                                title: 'Success',
                                text: "OTP verified successfully. Please reset your password.",
                            }).then(() => {
                                $("#otpModal").modal("hide");
                                $("#resetPasswordModal").modal("show");
                            });
                        } else {
                            Swal.fire("Error", response.message || "Invalid OTP. Please try again.", "error");
                        }
                    },
                    error: function () {
                        hideLoader();
                        Swal.fire("Error", "Something went wrong during OTP verification!", "error");
                    }
                });
            });

            // Step 3: Update Password
            $("#submitPasswordButton").click(function () {
                let newPassword = $("#newPassword").val().trim();
                let confirmPassword = $("#confirmPassword").val().trim();

                if (!newPassword || !confirmPassword) {
                    Swal.fire("Error", "Please enter a new password", "error");
                    return;
                }

                if (newPassword !== confirmPassword) {
                    Swal.fire("Error", "Passwords do not match", "error");
                    return;
                }

                showLoader();

                $.ajax({
                    url: "./updatePasswordByEmail",
                    type: "PUT",
                    data: {
                        email: email,
                        newPassword: newPassword
                    },
                    success: function (response) {
                        hideLoader();
                        if (response && response.statusCode === 200) {
                            Swal.fire("Success", "Password updated successfully!", "success")
                                .then(() => {
                                    $("#resetPasswordModal").modal("hide");
                                    window.location.href = "./";
                                });
                        } else {
                            Swal.fire("Error", response.message || "Failed to update password", "error");
                        }
                    },
                    error: function (xhr) {
                        hideLoader();
                        Swal.fire("Error", "Something went wrong! " + xhr.responseText, "error");
                    }
                });
            });


        </script>
        
        <script>
            document.getElementById("loginForm").addEventListener("submit", function (event) {
                var form = event.target;
                var username = document.getElementById("username");
                var password = document.getElementById("password");

                // Validate email
                if (!username.validity.valid) {
                    username.classList.add("is-invalid");
                    event.preventDefault(); // Prevent form submission
                } else {
                    username.classList.remove("is-invalid");
                }

                // Validate password
                if (!password.validity.valid) {
                    password.classList.add("is-invalid");
                    event.preventDefault(); // Prevent form submission
                } else {
                    password.classList.remove("is-invalid");
                }
            });
        </script>


        <script>
            document.getElementById('loginButton').addEventListener('click', function () {

                const emailValue = document.getElementById('username').value;
                const password = document.getElementById('password').value;
                const empRole = "admin";

                const requestData = {
                    email: emailValue,
                    password: password,
                    empRole: empRole
                };

                fetch('./employeeLogin', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(requestData)
                })
                    .then(response => response.json())
                    .then(data => {

                        if (data && data.statusCode == 200) {
                            sessionStorage.setItem('userData', JSON.stringify(data.payload));
                            Swal.fire({
                                icon: 'success',
                                title: 'Login Successful!',
                                text: 'Redirecting to dashboard...',
                                timer: 1000,
                                timerProgressBar: true,
                                showConfirmButton: false
                            }).then(() => {
                                window.location.href = './welcome';
                            });
                        } else {
                            // Check for the specific required password change message
                            const requiredMessage = "Please change your password before logging in.";

                            if (data.message === requiredMessage) {
                                
                                // 1. Set the global email variable for the Forgot Password flow
                                email = emailValue; 

                                // 2. Show the error message and then open the modal
                                Swal.fire({
                                    icon: 'warning',
                                    title: 'Password Change Required',
                                    text: data.message,
                                }).then(() => {
                                    // 3. Pre-fill the email and open the Forgot Password modal
                                    document.getElementById('emailInput').value = emailValue; 
                                    $('#forgotPasswordModal').modal('show'); 
                                });

                            } else {
                                // Standard login failure
                                Swal.fire({
                                    icon: 'error',
                                    title: 'Login Failed',
                                    text: data.message || 'Invalid credentials',
                                });
                            }
                        }
                    })
                    .catch(error => {
                        Swal.fire({
                            icon: 'error',
                            title: 'An Error Occurred',
                            text: 'Please try again later.',
                        });
                    });

            });

        </script>

    </body>

    </html>