<%@ page language="java" contentType="text/html; charset=UTF-8"
   pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="en">
   <head>
      <meta charset="UTF-8">
      <meta http-equiv="X-UA-Compatible" content="IE=edge">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <title>Employee Master - Admin Dashboard</title>
      <link
         href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css"
         rel="stylesheet">
      <link
         href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css"
         rel="stylesheet">
      <link
         href="https://cdn.datatables.net/buttons/2.3.6/css/buttons.dataTables.min.css"
         rel="stylesheet">
      <link rel="stylesheet"
         href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
      <script src="./js/plugin/webfont/webfont.min.js"></script>
      <script>
         WebFont.load({
           google: { families: ["Public Sans:300,400,500,600,700"] },
           custom: {
             families: [
               "Font Awesome 5 Solid",
               "Font Awesome 5 Regular",
               "Font Awesome 5 Brands",
               "simple-line-icons",
             ],
             urls: ["../assets/css/fonts.min.css"],
           },
           active: function () {
             sessionStorage.fonts = true;
           },
         });
      </script>
      <style>
       ::-webkit-scrollbar {
                    width: 1px;
                    height: 1px;
                }

                ::-webkit-scrollbar-thumb {
                    background-color: #888;
                    border-radius: 10px;
                }

                ::-webkit-scrollbar-track {
                    background-color: #f1f1f1;
                }

                * {
                    scrollbar-width: thin;
                    scrollbar-color: #888 #f1f1f1;
                }

         .spinner-border {
         display: inline-block;
         width: 3rem;
         height: 3rem;
         vertical-align: text-bottom;
         border: 0.25em solid currentColor;
         border-right-color: transparent;
         border-radius: 50%;
         animation: spinner-border 0.75s linear infinite;
         }
         @keyframes spinner-border { 100% {
         transform: rotate(360deg);
         }
         }

         /* FIX: Apply horizontal scroll only to the table/data area */
         .table-container-scroll {
             overflow-x: auto; /* Changed from scroll to auto */
         }
      </style>
      <link rel="stylesheet" href="./css/plugins.min.css" />
      <link rel="stylesheet" href="./css/kaiadmin.min.css" />
      <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
   </head>
   <body >
      <div class="row m-1 mt-4">
         <div class="col-12">
            <div class="card shadow-sm" style="border: 1px solid #ced4da;">
               <div class="card-header">
                  <h4 class="card-title mb-0" style="font-size: 16px;">Employee
                     Master Info
                  </h4>
                  <button class="btn btn-sm bg-info-gradient text-white"
                     data-bs-toggle="modal" data-bs-target="#remarkModal"
                     data-bs-placement="top" title="Add a new employee to the system" onclick="clearEmployeeForm()">Add
                  Employee</button>
                  <input type="file" id="fileInput"
                     class="btn btn-xs bg-info-gradient text-white col-2"
                     accept=".xls,.xlsx" />
                  <button class="btn btn-sm bg-info-gradient text-white "
                     data-bs-toggle="tooltip" data-bs-placement="top"
                     title="Import details of multiple employees" id="importButton">Import</button>

                      <a href="./excelDocs/employeeMasterExcel.xlsx" download> <button class="btn btn-sm bg-info-gradient text-white "
                     data-bs-toggle="tooltip" data-bs-placement="top"
                     title="Download Format of Employee Saving Excel">Download Format in Excel</button> </a>
               </div>

               <div class="card-body">
                   <div class="table-container-scroll">
                      <table class="table table-striped table-bordered table-hover"
                         id="employeeMaster">
                         <thead class="bg-info-gradient text-white">
                            <tr>
                               <th style = "text-align: center;">Sr. No.</th>
                               <th>Name</th>
                               <th>Role</th>
                               <th style = "text-align: right;">Mobile Number</th>
                               <th style = "text-align: left;">Postal Address</th>
                               <th style = "text-align: left;">Grade</th>
                               <th style = "text-align: right;">Pincode</th>
                               <th>View Attendance</th>
                               <th>Edit</th>
                               <th>Delete</th>
                            </tr>
                         </thead>
                         <tbody>
                            <c:forEach var="employee" items="${employeeList}" varStatus="loop">
                               <tr>
                                  <td style = "text-align: center;">${loop.index + 1}</td>
                                  <td>${employee.empName}</td>
                                  <td>${employee.empRole}</td>
                                  <td style = "text-align: right;">${employee.mobile}</td>
                                  <td style = "text-align: left; white-space: pre-wrap;">${employee.postalAddress}</td>
                                  <td style = "text-align: left;">${employee.grade}</td>
                                  <td style = "text-align: right;">${employee.pin}</td>
                                  <td>
                                     <button class="btn btn-sm btn-info view-attendance-btn" data-emp-id="${employee.empId}">
                                     <i class="fas fa-eye"></i> View
                                     </button>
                                  </td>
                                  <td>
                                     <button class="btn btn-sm btn-success edit-employee-btn" data-emp-id="${employee.empId}">
                                     <i class="fas fa-edit"></i>
                                     </button>
                                  </td>
                                  <td>
                                     <button class="btn btn-sm btn-danger delete-employee-btn" data-emp-id="${employee.empId}">
                                     <i class="fas fa-trash"></i>
                                     </button>
                                  </td>
                               </tr>
                            </c:forEach>
                         </tbody>
                      </table>
                  </div>
               </div>
            </div>
         </div>
      </div>

      <div class="modal fade" id="remarkModal" tabindex="-1"
         aria-labelledby="remarkModalLabel" aria-hidden="true">
         <div class="modal-dialog modal-lg">
            <div class="modal-content">
               <div class="modal-header">
                  <h5 class="modal-title" id="remarkModalLabel">Add Employee
                     Information
                  </h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal"
                     aria-label="Close"></button>
               </div>
               <div class="modal-body" style="max-height: 72vh; overflow-y: auto;">
                  <form id="empForm" name="empForm">
                     <div class="p-3">
                        <b class="d-block mb-2 text-primary">Employee Details</b>
                        <div class="row mb-3">
                           <div class="col-md-3">
                              <div class="form-group form-group-default">
                                 <label for="empId">Employee ID</label>
                                 <input type="text" class="form-control form-control-sm" id="empId" value="${empId}" readonly />
                              </div>
                           </div>
                           <div class="col-md-5">
                              <div class="form-group form-group-default">
                                 <label for="empName">Employee Name</label>
                                 <input type="text" class="form-control form-control-sm" id="empName" oninput="validateName()" />
                                 <span id="nameError" class="text-danger" style="display:none;">Name cannot contain numbers</span>
                              </div>
                           </div>
                           <div class="col-md-4">
                              <div class="form-group form-group-default">
                                 <label for="empRole">Employee Role</label>
                                 <select class="form-control form-control-sm" name="empRole" id="empRole">
                                    <option value="">Select Role</option>
                                    <option value="admin">Admin</option>
                                    <option value="super admin">Super Admin</option>
                                    <option value="employee">Employee</option>
                                 </select>
                              </div>
                           </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-6">
                               <div class="form-group form-group-default">
                                  <label for="grade">Grade</label>
                                  <select class="form-control form-control-sm" name="grade" id="grade">
                                    <option value="">Select Grade</option>
                                    <c:forEach var="gradeOption" items="${gradeList}">
                                       <option value="${gradeOption}">${gradeOption}</option>
                                    </c:forEach>
                                  </select>
                               </div>
                           </div>
                        </div>
                           <div class="row mb-3">
                             <div class="col-md-6">
                               <div class="form-group form-group-default">
                                  <label for="empPan">PAN</label>
                                  <input type="text" class="form-control form-control-sm" maxlength="10" id="empPan" oninput="validatePan()" />
                                  <span id="panError" class="text-danger" style="display:none;">PAN should be 10 characters long and valid format</span>
                               </div>
                           </div>
                           <div class="col-md-6">
                              <div class="form-group form-group-default">
                                 <label for="mobile">Mobile</label>
                                 <input type="number" class="form-control form-control-sm" maxlength="10" id="mobile" oninput="validateMobile()" />
                                 <span id="mobileError" class="text-danger" style="display:none;">Mobile number must be 10 digits</span>
                              </div>
                           </div>
                       </div>
                        <div class="row mb-3">
                            <div class="col-md-12">
                               <div class="form-group form-group-default">
                                  <label for="email">E-mail</label>
                                  <input type="email" class="form-control form-control-sm" id="email" oninput="validateEmail()" />
                                  <span id="emailError" class="text-danger" style="display:none;">Enter a valid email address</span>
                               </div>
                           </div>
                        </div>
                     </div>
                     <div class="mt-1"></div>
                     <div class="p-3">
                        <b class="d-block mb-2 text-primary">Address Details</b>
                        <div class="row mb-3">
                           <div class="col-md-12">
                              <div class="form-group form-group-default">
                                 <label for="address">Assign Branch Office</label>
                                 <input type="text" class="form-control form-control-sm" id="address" />
                              </div>
                           </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-12">
                                <div class="form-group form-group-default">
                                    <label for="baseAddress">Base Address</label>
                                    <input type="text" class="form-control form-control-sm" id="baseAddress" />
                                </div>
                            </div>
                        </div>
                        <div class="row mb-3">
                           <div class="col-md-12">
                               <div class="form-group form-group-default">
                                   <label for="postalAddress">Postal Address</label>
                                   <textarea class="form-control form-control-sm" id="postalAddress" rows="3"></textarea>
                               </div>
                           </div>
                       </div>
                        <div class="row mb-3">
                           <div class="col-md-6">
                              <div class="form-group form-group-default">
                                 <label for="pin">Pincode</label>
                                 <input type="text" class="form-control form-control-sm" id="pin" oninput="validatePin()" />
                                 <span id="pinError" class="text-danger" style="display:none;">Pincode must be a 6-digit number</span>
                              </div>
                           </div>
                           <div class="col-md-6">
                              <div class="form-group form-group-default">
                                 <label for="country">Country</label>
                                 <input type="text" class="form-control form-control-sm" id="country" oninput="validateCountry()" />
                                 <span id="countryError" class="text-danger" style="display:none;">Country cannot contain numbers</span>
                              </div>
                           </div>
                        </div>
                     </div>
                  </form>
               </div>
               <div class="modal-footer">
                  <button class="btn btn-sm btn-success" onclick="saveEmployee()" id="submitButton">Submit</button>
                  <button class="btn btn-sm btn-success" id="updateButton" style="display: none;" onclick="updateEmployee()">Update</button>
                  <button class="btn btn-sm btn-danger" data-bs-dismiss="modal">Close</button>
               </div>
            </div>
         </div>
      </div>

      <div class="modal fade" id="attendanceModal" tabindex="-1"
         aria-labelledby="attendanceModalLabel" aria-hidden="true">
         <div class="modal-dialog modal-lg">
            <div class="modal-content">
               <div class="modal-header">
                  <h5 class="modal-title" id="attendanceModalLabel">Attendance Details for <span id="attendanceEmployeeName"></span></h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal"
                     aria-label="Close"></button>
               </div>
               <div class="modal-body">
                  <div class="row mb-3">
                     <div class="col-md-6">
                        <label for="attendanceDateFilter" class="form-label">Select Date:</label>
                        <input type="date" class="form-control" id="attendanceDateFilter">
                     </div>
                  </div>
                  <div class="table-responsive">
                     <table class="table table-bordered table-striped" id="attendanceTable">
                        <thead>
                           <tr>
                              <th>Status</th>
                              <th>Location</th>
                              <th>Time</th>
                           </tr>
                        </thead>
                        <tbody>
                           </tbody>
                     </table>
                  </div>
               </div>
               <div class="modal-footer">
                  <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
               </div>
            </div>
         </div>
      </div>

      <script>
         function validateName() {
             const name = document.getElementById("empName").value;
             const nameError = document.getElementById("nameError");
             const regex = /\d/; // Regular expression to check for numbers
             if (regex.test(name)) {
                 nameError.style.display = 'block';
             } else {
                 nameError.style.display = 'none';
             }
         }

         // Validate PAN (10 characters, valid format)
         function validatePan() {
             const pan = document.getElementById("empPan").value;
             const panError = document.getElementById("panError");
             const regex = /^[A-Z]{5}[0-9]{4}[A-Z]{1}$/; // Regular expression for valid PAN format
             if (!regex.test(pan)) {
                 panError.style.display = 'block';
             } else {
                 panError.style.display = 'none';
             }
         }

         // Validate Email (Valid email format)
         function validateEmail() {
             const email = document.getElementById("email").value;
             const emailError = document.getElementById("emailError");
             const regex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/; // Valid email regex
             if (!regex.test(email)) {
                 emailError.style.display = 'block';
             } else {
                 emailError.style.display = 'none';
             }
         }

         // Validate Country (No Numbers allowed)
         function validateCountry() {
             const country = document.getElementById("country").value;
             const countryError = document.getElementById("countryError");
             const regex = /\d/; // Regular expression to check for numbers
             if (regex.test(country)) {
                 countryError.style.display = 'block';
             } else {
                 countryError.style.display = 'none';
             }
         }

         // Validate Pincode (6-digit number)
         function validatePin() {
             const pin = document.getElementById("pin").value;
             const pinError = document.getElementById("pinError");
             const regex = /^[0-9]{6}$/; // Only 6 digits allowed
             if (!regex.test(pin)) {
                 pinError.style.display = 'block';
             } else {
                 pinError.style.display = 'none';
             }
         }

         // Validate Mobile (10-digit number)
         function validateMobile() {
             const mobile = document.getElementById("mobile").value;
             const mobileError = document.getElementById("mobileError");
             if (mobile.length !== 10) {
                 mobileError.style.display = 'block';
             } else {
                 mobileError.style.display = 'none';
             }
         }
      </script>

      <script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
      <script
         src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
      <script
         src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>
      <script
         src="https://cdn.datatables.net/buttons/2.3.6/js/dataTables.buttons.min.js"></script>
      <script
         src="https://cdn.datatables.net/buttons/2.3.6/js/buttons.html5.min.js"></script>
      <script
         src="https://cdn.datatables.net/buttons/2.3.6/js/buttons.print.min.js"></script>
      <script
         src="https://cdnjs.cloudflare.com/ajax/libs/jszip/3.10.1/jszip.min.js"></script>
      <script
         src="https://cdnjs.cloudflare.com/ajax/libs/pdfmake/0.2.7/pdfmake.min.js"></script>
      <script
         src="https://cdnjs.cloudflare.com/ajax/libs/pdfmake/0.2.7/vfs_fonts.js"></script>
      <script src="./js/core/bootstrap.min.js"></script>
      <script src="./js/employeeMaster.js"></script>
   </body>
</html>