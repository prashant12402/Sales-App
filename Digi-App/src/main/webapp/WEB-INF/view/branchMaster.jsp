<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="en">

<head>
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<title>Branch Master -DIGI RAKSHAK</title>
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
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/select2/4.0.13/css/select2.min.css" />

<script src="./js/plugin/webfont/webfont.min.js"></script>
<script>
	WebFont.load({
		google : {
			families : [ "Public Sans:300,400,500,600,700" ]
		},
		custom : {
			families : [ "Font Awesome 5 Solid", "Font Awesome 5 Regular",
					"Font Awesome 5 Brands", "simple-line-icons", ],
			urls : [ "../assets/css/fonts.min.css" ],
		},
		active : function() {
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
/* Ensure text-align styles apply to DataTables cells */
#branchMaster td, #branchMaster th {    white-space:nowrap;
	/* Prevent text wrapping */
	
}

.text-left-align {    text-align:left!important;
	
}

.text-right-align {    text-align:right!important;
	
}

/* Loader Styles */
.loader-overlay {    position:fixed;    top:0;    left:0;    width:100%; 
	  height:100%;    background:rgba(255, 255, 255, 0.8);    display:flex; 
	  justify-content:center;    align-items:center;    z-index:10000;   
	display:none; /* Hidden by default */
	
}

.loader {    border:8pxsolid#f3f3f3;    border-top:8pxsolid#3498db;   
	border-radius:50%;    width:60px;    height:60px;    animation:spin2slinearinfinite;
	
}

@
keyframes spin {    0% { transform:rotate(0deg);
	
}

 







 







 







 







100







 







%
{
transform














:







 







rotate














(














360deg














)














;
}
}

/* Custom CSS for DataTables buttons repositioning */
#custom-dt-buttons .dt-buttons {
	display: flex; /* Ensure buttons are in a row */
	padding: 10px 0; /* Padding above and below the buttons */
}

#custom-dt-buttons .dt-button i {
	font-size: 20px;
}
</style>
<link rel="stylesheet" href="./css/plugins.min.css" />
<link rel="stylesheet" href="./css/kaiadmin.min.css" />

<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

</head>

<body>

	   
	<div class="loader-overlay" id="loaderOverlay">
		       
		<div class="loader"></div>
		   
	</div>

	<div class="row m-1 mt-4">
		<div class="col-12">
			<div class="card shadow-sm" style="border: 1px solid #ced4da;">
				<div class="card-header d-flex align-items-center flex-wrap">

					<div class="d-flex align-items-center flex-grow-1 flex-wrap">
						<h4 class="card-title mb-2 me-3 w-100" style="font-size: 16px;">Branch
							Master Info</h4>

						<button class="btn btn-sm bg-info-gradient text-white me-2 mb-1"
							data-bs-toggle="modal" data-bs-target="#remarkModal"
							data-bs-placement="top" title="Add a new branch to the system"
							onclick="resetForm();">Add Branch</button>

						<input type="file" id="fileInput"
							class="btn btn-xs bg-info-gradient text-white me-2 mb-1"
							accept=".xls,.xlsx" />
						<button class="btn btn-sm bg-info-gradient text-white me-2 mb-1"
							data-bs-toggle="tooltip" data-bs-placement="top"
							title="Import details of multiple branches" id="importButton">Import</button>

						<a href="./excelDocs/branchMasterExcel.xlsx" download>
							<button class="btn btn-sm bg-info-gradient text-white mb-1"
								data-bs-toggle="tooltip" data-bs-placement="top"
								title="Download Format of Branch Saving Excel">Download
								Format in Excel</button>
						</a>

					</div>

					<div class="ms-auto col-auto p-0">
						<select class="form-control form-control-sm" id="branchFilter"
							style="width: 100%;">
							<option value="">Select or Search Branch Name</option>
						</select>
					</div>
				</div>

				<div class="card-body pt-0">
					<div id="custom-dt-buttons" class="mb-2"></div>

					<div class="table-responsive">
						<table class="table table-striped table-bordered table-hover"
							id="branchMaster">
							<thead class="bg-info-gradient text-white">
								<tr>
									<th class="text-left-align">Sr No</th>
									<th class="text-left-align d-none">Branch Code</th>
									<%-- Hidden Branch Code --%>
									<th class="text-left-align">Branch Name</th>
									<th class="text-left-align">Office Branch</th>
									<%-- Added Office Branch --%>
									<th class="text-left-align">Address</th>
									<th class="text-left-align">Client Type</th>
									<th class="text-left-align">Zone Name</th>
									<th class="text-left-align">Controlling Office</th>
									<th class="text-left-align">City</th>
									<th class="text-right-align">Pin Code</th>
									<th class="text-left-align">State</th>
									<th class="text-left-align">Status</th>
									<th class="text-left-align">Employee Name</th>
									<th class="text-left-align">Edit</th>
									<th class="text-left-align">Delete</th>
								</tr>
							</thead>
							<tbody>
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
					<h5 class="modal-title" id="remarkModalLabel">Add Branch
						Information</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close"></button>
				</div>

				<div class="modal-body" style="max-height: 72vh; overflow-y: auto;">
					<form id="branchForm" name="branchForm">
						<div class="p-3">
							<b class="d-block mb-2 text-primary">Branch Details</b>

							<div class="row mb-3">
								<!-- ✅ Branch Code (readonly + design same) -->
								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="branchCode" class="form-label">Branch Code</label>
										<input type="text" class="form-control form-control-sm"
											id="branchCode" placeholder="$BranchCode" disabled
											style="background-color: white; color: black; opacity: 1; cursor: not-allowed;" />
									</div>
								</div>

								<!-- Branch Name -->
								<div class="col-md-8">
									<div class="form-group form-group-default">
										<label for="branchName" class="form-label">Branch Name</label>
										<input type="text" class="form-control form-control-sm"
											id="branchName" placeholder="Enter Branch Name"
											oninput="validateBranchName()" /> <span id="branchNameError"
											class="text-danger" style="display: none;"> Branch
											name cannot contain numbers or be empty </span>
									</div>
								</div>
							</div>

							<!-- City / Pin / State -->
							<div class="row mb-3">
								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="city" class="form-label">City</label> <input
											type="text" class="form-control form-control-sm" id="city"
											placeholder="Enter City" oninput="validateCity()" /> <span
											id="cityError" class="text-danger" style="display: none;">
											City cannot contain numbers or be empty </span>
									</div>
								</div>
								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="pin" class="form-label">Pin Code</label> <input
											type="text" class="form-control form-control-sm" id="pin"
											placeholder="Enter Pin Code or NIL" oninput="validatePin()" />
										<span id="pinError" class="text-danger" style="display: none;">
											Pin code must be 6 digits or 'NIL' </span>
									</div>
								</div>
								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="state" class="form-label">State</label> <input
											type="text" class="form-control form-control-sm" id="state"
											placeholder="Enter State" oninput="validateState()" /> <span
											id="stateError" class="text-danger" style="display: none;">
											State cannot contain numbers or be empty </span>
									</div>
								</div>
							</div>

							<!-- Employee / Office Branch -->
							<div class="row mb-3">
								<div class="col-md-6">
									<div class="form-group form-group-default">
										<label for="employeeName" class="form-label">Employee
											Name</label> <input type="text" class="form-control form-control-sm"
											id="employeeName" placeholder="Enter Employee Name"
											oninput="validateEmployeeName()" /> <span
											id="employeeNameError" class="text-danger"
											style="display: none;"> Employee name cannot contain
											numbers or be empty </span>
									</div>
								</div>
								<div class="col-md-6">
									<div class="form-group form-group-default">
										<label for="officeBranch" class="form-label">Office
											Branch</label> <input type="text"
											class="form-control form-control-sm" id="officeBranch"
											placeholder="Enter Office Branch"
											oninput="validateOfficeBranch()" /> <span
											id="officeBranchError" class="text-danger"
											style="display: none;"> Office Branch cannot be empty
										</span>
									</div>
								</div>
							</div>
						</div>

						<div class="p-3">
							<b class="d-block mb-2 text-primary">Other Details</b>

							<div class="row mb-3">
								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="clientType" class="form-label">Client Type</label>
										<input type="text" class="form-control form-control-sm"
											id="clientType" placeholder="Enter Client Type"
											oninput="validateClientType()" /> <span id="clientTypeError"
											class="text-danger" style="display: none;"> Client
											type cannot be empty </span>
									</div>
								</div>

								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="status" class="form-label">Status</label> <select
											class="form-control form-control-sm" id="status"
											onchange="validateStatus()">
											<option value="">Select Status</option>
											<option value="ACTIVE">ACTIVE</option>
											<option value="INACTIVE">INACTIVE</option>
										</select> <span id="statusError" class="text-danger"
											style="display: none;"> Status cannot be empty </span>
									</div>
								</div>

								<div class="col-md-4">
									<div class="form-group form-group-default">
										<label for="zoneName" class="form-label">Zone Name</label> <input
											type="text" class="form-control form-control-sm"
											id="zoneName" placeholder="Enter Zone Name"
											oninput="validateZoneName()" /> <span id="zoneNameError"
											class="text-danger" style="display: none;"> Zone name
											cannot be empty </span>
									</div>
								</div>
							</div>

							<div class="row mb-3">
								<div class="col-md-6">
									<div class="form-group form-group-default">
										<label for="controllingOffice" class="form-label">Controlling
											Office</label> <input type="text"
											class="form-control form-control-sm" id="controllingOffice"
											placeholder="Enter Controlling Office"
											oninput="validateControllingOffice()" /> <span
											id="controllingOfficeError" class="text-danger"
											style="display: none;"> Controlling office cannot be
											empty </span>
									</div>
								</div>
							</div>
						</div>
					</form>
				</div>

				<div class="modal-footer">
					<button type="button" class="btn btn-sm btn-success"
						onclick="saveBranch();">Submit</button>
					<button type="button" class="btn btn-sm btn-success"
						onclick="updateBranch();" style="display: none;">Update</button>
					<button type="button" class="btn btn-sm btn-danger"
						onclick="resetForm();">Reset</button>
				</div>
			</div>
		</div>
	</div>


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
	<script
		src="https://cdnjs.cloudflare.com/ajax/libs/select2/4.0.13/js/select2.min.js"></script>
	<script src="./js/branchMaster.js"></script>

	<script>
        $(document).ready(function() {
            // **New:** DataTables Buttons Repositioning
            // Wait for branchMaster.js to run and initialize DataTables
            // This ensures the buttons are moved after the table is created.
            setTimeout(() => {
                const dtButtons = $('#branchMaster_wrapper .dt-buttons');
                if (dtButtons.length) {
                    // Move the buttons to the desired location below the header
                    $('#custom-dt-buttons').append(dtButtons);
                }
            }, 500); // Small delay to ensure DataTable is ready.
        });
        
        // Helper function for error message display
        function toggleErrorMessage(elementId, show) {
            document.getElementById(elementId).style.display = show ? 'block' : 'none';
        }

		// --- Existing Validation Functions (Unchanged) ---
		/* function validateBranchCode() {
			const branchCode = document.getElementById("branchCode").value;
			const isValid = branchCode.trim() !== "";
			toggleErrorMessage("branchCodeError", !isValid);
			return isValid;
		} */

		function validateBranchName() {
			const branchName = document.getElementById("branchName").value;
			const regex = /\d/; // Contains numbers
			const isValid = branchName.trim() !== "" && !regex.test(branchName);
			toggleErrorMessage("branchNameError", !isValid);
			return isValid;
		}

		function validateCity() {
			const city = document.getElementById("city").value;
			const regex = /\d/; // Contains numbers
			const isValid = city.trim() !== "" && !regex.test(city);
			toggleErrorMessage("cityError", !isValid);
			return isValid;
		}

		function validatePin() {
			const pin = document.getElementById("pin").value.trim();
			const regexSixDigits = /^\d{6}$/;
			const isNilCaseSensitive = pin === 'NIL'; 
			const isValid = regexSixDigits.test(pin) || isNilCaseSensitive;
			toggleErrorMessage("pinError", !isValid);
			return isValid;
		}

		function validateState() {
			const state = document.getElementById("state").value;
			const regex = /\d/; // Contains numbers
			const isValid = state.trim() !== "" && !regex.test(state);
			toggleErrorMessage("stateError", !isValid);
			return isValid;
		}

		function validateEmployeeName() {
			const employeeName = document.getElementById("employeeName").value;
			const regex = /\d/; // Contains numbers
			const isValid = employeeName.trim() !== "" && !regex.test(employeeName);
			toggleErrorMessage("employeeNameError", !isValid);
			return isValid;
		}

        function validateOfficeBranch() {
            const officeBranch = document.getElementById("officeBranch").value;
            const isValid = officeBranch.trim() !== "";
            toggleErrorMessage("officeBranchError", !isValid);
            return isValid;
        }

		function validateClientType() {
			const clientType = document.getElementById("clientType").value;
			const isValid = clientType.trim() !== "";
			toggleErrorMessage("clientTypeError", !isValid);
			return isValid;
		}

		function validateStatus() {
			const status = document.getElementById("status").value;
			const isValid = status.trim() !== ""; // Check if a status is selected
			toggleErrorMessage("statusError", !isValid);
			return isValid;
		}

		function validateZoneName() {
			const zoneName = document.getElementById("zoneName").value;
			const isValid = zoneName.trim() !== "";
			toggleErrorMessage("zoneNameError", !isValid);
			return isValid;
		}

		function validateControllingOffice() {
			const controllingOffice = document.getElementById("controllingOffice").value;
			const isValid = controllingOffice.trim() !== "";
			toggleErrorMessage("controllingOfficeError", !isValid);
			return isValid;
		}

		function validateBranchFormData() {
			let isValid = true;
			//isValid = validateBranchCode() && isValid;
			isValid = validateBranchName() && isValid;
			isValid = validateCity() && isValid;
			isValid = validatePin() && isValid;
			isValid = validateState() && isValid;
			isValid = validateEmployeeName() && isValid;
            isValid = validateOfficeBranch() && isValid;
			isValid = validateClientType() && isValid;
			isValid = validateStatus() && isValid;
			isValid = validateZoneName() && isValid;
			isValid = validateControllingOffice() && isValid;
			return isValid;
		}
	</script>
</body>
</html>