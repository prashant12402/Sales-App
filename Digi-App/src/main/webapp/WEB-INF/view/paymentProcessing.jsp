<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="en">

<head>
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<title>Daily Visits - FMS</title>

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css"
	rel="stylesheet" />
<link
	href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css"
	rel="stylesheet" />
<link
	href="https://cdn.datatables.net/buttons/2.3.6/css/buttons.dataTables.min.css"
	rel="stylesheet" />
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" />
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<style>
/* Scrollbar Styling */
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

/* Container Padding */
.container {
	padding-top: 20px;
	padding-bottom: 20px;
}

/* Table Header Styling */
thead.bg-info-gradient {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: white !important;
	font-size: 1.05rem;
	font-weight: 600;
	letter-spacing: 0.5px;
}

/* Table General Styling */
#dailyVisitsTable {
	border-radius: 12px;
	overflow: hidden;
	box-shadow: 0 2px 16px rgba(10, 90, 151, 0.07), 0 1.5px 6px
		rgba(72, 171, 247, 0.09);
	background: #fff;
	font-size: 0.92rem;
}

#dailyVisitsTable th, #dailyVisitsTable td {
	vertical-align: middle;
	border-bottom: 1px solid #e9ecef;
	padding: 0.18rem 0.55rem;
	font-size: 0.92rem;
}

/* Table Row Striping and Hover */
.table-striped>tbody>tr:nth-of-type(odd) {
	background-color: #fbf8f8 !important;
}

.table-striped>tbody>tr:nth-of-type(even) {
	background-color: #f8fafcf7 !important;
}

.table-striped>tbody>tr:hover {
	background-color: #f3f3f3 !important;
	transition: background 0.2s;
}

/* Column Alignment */
#dailyVisitsTable th.num-col, #dailyVisitsTable td.num-col {
	text-align: right !important;
}

#dailyVisitsTable th.str-col, #dailyVisitsTable td.str-col {
	text-align: left !important;
}

/* DataTables UI Elements (Hidden) */
.dataTables_wrapper .dataTables_length, .dataTables_wrapper .dataTables_filter
	{
	display: none;
	/* Hide both the length (entries) and filter (search bar) */
}

/* Modal Styling */
#imageModalBody img {
	max-width: 100%;
	border-radius: 5px;
	box-shadow: 0 0 8px rgba(0, 0, 0, 0.1);
}

/* Button Icon Spacing */
.btn i.fas {
	margin-right: 5px;
}

/* Loader Overlay */
#loaderOverlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(255, 255, 255, 0.8);
	z-index: 2000;
	display: flex;
	align-items: center;
	justify-content: center;
}

#loaderSpinner {
	border: 8px solid #f3f3f3;
	border-top: 8px solid #17a2b8;
	border-radius: 50%;
	width: 60px;
	height: 60px;
	animation: spin 1s linear infinite;
}

@
keyframes spin { 0% {
	transform: rotate(0deg);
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

/* Card Styling */
.card {
	border-radius: 12px;
	box-shadow: 0 2px 16px rgba(10, 90, 151, 0.07), 0 1.5px 6px
		rgba(72, 171, 247, 0.09);
	background: #fff;
}

.card-header {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff;
	border-radius: 12px 12px 0 0;
	padding: 1rem 1.25rem;
}

.card-title {
	font-size: 16px;
	margin-bottom: 0;
}

.btn-primary, .btn-secondary {
	border-radius: 4px;
}

/* Action Buttons */
.btn-action {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff !important;
	border: none;
	border-radius: 4px;
	box-shadow: 0 2px 6px rgba(10, 90, 151, 0.08);
	font-weight: 500;
	padding: 0.28rem 0.6rem;
	font-size: 0.92rem;
	transition: background 0.2s, box-shadow 0.2s;
	position: relative;
	overflow: hidden;
}

.btn-action:hover, .btn-action:focus {
	background: linear-gradient(-45deg, #48abf7, #0a5a97) !important;
	color: #fff !important;
	box-shadow: 0 4px 12px rgba(10, 90, 151, 0.13);
}

.btn-selfie {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff !important;
}

.btn-selfie:hover, .btn-selfie:focus {
	background: linear-gradient(-45deg, #48abf7, #0a5a97) !important;
	color: #fff !important;
}

.btn-visitfile {
	background: linear-gradient(-45deg, #1e7e34, #51d88a) !important;
	color: #fff !important;
}

.btn-visitfile:hover, .btn-visitfile:focus {
	background: linear-gradient(-45deg, #51d88a, #1e7e34) !important;
	color: #fff !important;
}

.btn-verify {
	background: linear-gradient(-45deg, #6f42c1, #a787ed) !important;
	color: #fff !important;
}

.btn-verify:hover, .btn-verify:focus {
	background: linear-gradient(-45deg, #a787ed, #6f42c1) !important;
	color: #fff !important;
}

.btn-action .btn-label {
	display: none;
	position: absolute;
	left: 100%;
	top: 50%;
	transform: translateY(-50%);
	white-space: nowrap;
	background: rgba(0, 0, 0, 0.85);
	color: #fff;
	padding: 2px 10px;
	border-radius: 4px;
	font-size: 0.92rem;
	margin-left: 8px;
	z-index: 10;
	pointer-events: none;
	opacity: 0;
	transition: opacity 0.2s;
}

.btn-action:hover .btn-label, .btn-action:focus .btn-label {
	display: block;
	opacity: 1;
}

#dailyVisitsTable th:first-child, #dailyVisitsTable td:first-child {
	display: table-cell;
}

#modalOverlay {
	display: none;
	position: fixed;
	z-index: 1050;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.45);
	transition: opacity 0.2s;
}

.modal.show ~ #modalOverlay {
	display: block;
}

#expenseStatusDropdown {
	width: auto;
	margin-right: 10px;
}

/* Custom style for the expense status badge */
.badge-gradient-primary {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	/* Example gradient matching header */
	color: white !important;
	padding: 0.35em 0.65em;
	border-radius: 0.25rem;
	font-weight: 700;
	line-height: 1;
	text-align: center;
	white-space: nowrap;
	vertical-align: baseline;
	display: inline-block;
}

/* Ensure custom pagination is visible and not hidden */
#customPagination {
	visibility: visible !important;
}
</style>
</head>

<body>
	<div id="loaderOverlay">
		<div id="loaderSpinner"></div>
	</div>

	<div class="row m-3">
		<div class="col-12">
			<div class="card shadow-sm">
				<div class="card-header">
					<h4 class="card-title mb-0">Payment Status</h4>
				</div>
				<div class="card-body">
					<div class="row mb-3 align-items-end">
						<div class="col-md-3">
							<label for="employeeDropdown" class="form-label">Employee
								Name:</label> <select class="form-select" id="employeeDropdown">
								<option value="">-- Select Employee --</option>
							</select>
						</div>
						<div class="col-md-3">
							<label for="fromDateFilter" class="form-label">From Date:</label>
							<input type="date" class="form-control" id="fromDateFilter">
						</div>
						<div class="col-md-3">
							<label for="toDateFilter" class="form-label">To Date:</label> <input
								type="date" class="form-control" id="toDateFilter">
						</div>
						<div class="col-md-3">
							<button class="btn btn-secondary ms-2" id="clearFilterBtn">Clear
								Filter</button>
							<button class="btn btn-success ms-2" id="paymentDoneBtn">Payment
								Done</button>
						</div>
					</div>
					<div style="overflow-x: scroll;">
						<table id="dailyVisitsTable"
							class="table table-striped table-bordered table-hover">
							<thead class="bg-info-gradient text-white">
								<tr>
									<th class="num-col">Sr. No.</th>
									<th class="text-center"><input type="checkbox"
										id="selectAllCheckboxes"></th>
									<th class="str-col">Tour Visit ID</th>
									<th class="str-col">Salesperson</th>
									<th class="str-col">Visit Type</th>
									<th class="str-col">Organization Name</th>
									<th class="str-col">Zone Name</th>
									<th class="str-col">Contact Person</th>
									<th class="str-col">Client Type</th>
									<th class="str-col">Purpose</th>
									<th class="str-col">Location</th>
									<th class="str-col">Outcome</th>
									<th class="str-col">Products Discussed</th>
									<th class="str-col">Estimate Given</th>
									<th class="str-col">Order Booked</th>
									<th class="num-col">Order Value</th>
									<th class="str-col">Tasks</th>
									<th class="str-col">Visit Date</th>
									<th class="str-col">Created By</th>
									<th class="num-col">Completed At</th>
									<th class="str-col">Closing Location</th>
									<th class="num-col">Closing Distance</th>
									<th class="num-col">Total Distance</th>
									<th class="num-col">Onward Route Cost</th>
									<th class="num-col">Return Route Cost</th>
									<th class="num-col">Journey Type</th>
									<th class="str-col">Status</th>
									<th class="str-col">View Selfie</th>
									<th class="str-col">Visit File</th>
									<th class="str-col">View Expense</th>

								</tr>
							</thead>

							<tbody id="visitsTableBody">
							</tbody>
						</table>
					</div>
					<!-- Remove custom pagination from here -->
				</div>
			</div>
		</div>
		<!-- Move custom pagination bar OUTSIDE the card-body for visibility -->
		<div class="d-flex justify-content-end mt-2">
			<nav>
				<ul class="pagination pagination-sm mb-0" id="customPagination">
					<!-- Pagination buttons will be injected here -->
				</ul>
			</nav>
		</div>
	</div>

	<div class="modal fade" id="imageModal" tabindex="-1"
		aria-labelledby="imageModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg modal-dialog-scrollable">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title">Visit Images</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close"></button>
				</div>
				<div class="modal-body" id="imageModalBody"></div>
			</div>
		</div>
	</div>

	<div class="modal fade" id="visitFileModal" tabindex="-1"
		aria-labelledby="visitFileModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg modal-dialog-scrollable">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title">Visit File</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close"></button>
				</div>
				<div class="modal-body" id="visitFileModalBody"></div>
			</div>
		</div>
	</div>

	<div class="modal fade" id="expenseModal" tabindex="-1"
		aria-labelledby="expenseModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg modal-dialog-scrollable">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title">Expense Details</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close"></button>
				</div>
				<div class="modal-body" id="expenseModalBody"></div>
				<div class="modal-footer" id="expenseModalFooter">
					<button type="button" class="btn btn-secondary"
						data-bs-dismiss="modal">Close</button>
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

	<script>
let dailyVisitsDataTable;
let _expenseModalPrevContent = '';
// Pagination state
let currentPage = 0;
let totalPages = 1;
let pageSize = 10; // Default page size

document.addEventListener('DOMContentLoaded', function () {
	const today = new Date();
	const year = today.getFullYear();
	const month = String(today.getMonth() + 1).padStart(2, '0');
	const day = String(today.getDate()).padStart(2, '0');
	const defaultDate = `${year}-${month}-${day}`;

	// Set default dates for the input fields, but don't use them for the initial load
	document.getElementById('fromDateFilter').value = defaultDate;
	document.getElementById('toDateFilter').value = defaultDate;

	// Populate employee dropdown, then load visits without date filters initially
	populateEmployeeDropdown().then(function() {
		// Initial load: always call with page=0
		loadDailyVisits('', '', '', 0);
	});

	document.getElementById('employeeDropdown').addEventListener('change', function() {
		const createdBy = this.value;
		const startDate = document.getElementById('fromDateFilter').value;
		const endDate = document.getElementById('toDateFilter').value;
		console.log("Employee dropdown changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});

	document.getElementById('fromDateFilter').addEventListener('change', function() {
		const createdBy = document.getElementById('employeeDropdown').value;
		const startDate = this.value;
		const endDate = document.getElementById('toDateFilter').value;
		console.log("From Date changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});

	document.getElementById('toDateFilter').addEventListener('change', function() {
		const createdBy = document.getElementById('employeeDropdown').value;
		const startDate = document.getElementById('fromDateFilter').value;
		const endDate = this.value;
		console.log("To Date changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});

	document.getElementById('clearFilterBtn').addEventListener('click', function() {
		document.getElementById('employeeDropdown').value = '';
		document.getElementById('fromDateFilter').value = '';
		document.getElementById('toDateFilter').value = '';
		console.log("Clear Filter button clicked. Calling loadDailyVisits with empty filters.");
		loadDailyVisits('', '', '', 0);
	});

	document.getElementById('selectAllCheckboxes').addEventListener('change', function() {
		const isChecked = this.checked;
		// Use DataTable's internal data for checkbox interaction if DataTable is active
		if (dailyVisitsDataTable) {
			dailyVisitsDataTable.rows().nodes().to$().find('input[type="checkbox"]').prop('checked', isChecked);
		} else {
			// Fallback if DataTable isn't initialized or destroyed
			$('#dailyVisitsTable tbody input[type="checkbox"]').each(function() {
				this.checked = isChecked;
			});
		}
	});

	// New: Event listener for the "Payment Done" button
	document.getElementById('paymentDoneBtn').addEventListener('click', function() {
		handlePaymentDone();
	});

	// Remove DataTables' pagination UI
	$.fn.DataTable.ext.pager.numbers_length = 5;
});

function showLoader() {
	document.getElementById('loaderOverlay').style.display = 'flex';
}

function hideLoader() {
	document.getElementById('loaderOverlay').style.display = 'none';
}

function populateEmployeeDropdown() {
	return fetch('getEmployeesWithRoleEmployee')
		.then(response => {
			if (!response.ok) {
				throw new Error(`HTTP error! status: ${response.status}`);
			}
			return response.json();
		})
		.then(employees => {
			const dropdown = document.getElementById('employeeDropdown');
			dropdown.innerHTML = '<option value="">-- Select Employee --</option>';
			employees.forEach(employee => {
				const option = document.createElement('option');
				option.value = employee.empId;
				option.textContent = employee.empName + ' (' + employee.empId + ')';
				dropdown.appendChild(option);
			});
		})
		.catch(error => {
			console.error('Error fetching employees:', error);
			Swal.fire('Error', 'Failed to load employee list. ' + error.message, 'error');
		});
}

function loadDailyVisits(createdBy, startDate, endDate, page) {
	console.log("loadDailyVisits called with (for backend):", { createdBy, startDate, endDate, page });
	showLoader();

	let apiUrl = 'getAllDailyVisitsBasedOnExpenseWithDateRangeAndEmpID?';
	const params = [];

	// Pagination params
	page = typeof page === 'number' ? page : 0;
	params.push('page=' + page);
	params.push('size=' + pageSize);

	if (createdBy) params.push('createdBy=' + encodeURIComponent(createdBy));
	if (startDate) params.push('startDate=' + encodeURIComponent(startDate));
	if (endDate) params.push('endDate=' + encodeURIComponent(endDate));

	apiUrl += params.join('&');

	console.log("Fetching data from URL:", apiUrl);

	fetch(apiUrl)
		.then(response => {
			console.log("Raw response from API:", response);
			if (!response.ok) {
				const contentType = response.headers.get("content-type");
				if (contentType && contentType.indexOf("application/json") !== -1) {
					return response.json().then(errorData => {
						console.error("Error data from API (JSON):", errorData);
						throw new Error(errorData.message || `HTTP error! status: ${response.status}`);
					});
				} else {
					return response.text().then(text => {
						console.error("Error data from API (Text):", text);
						throw new Error(`HTTP error! status: ${response.status}, Details: ${text}`);
					});
				}
			}
			return response.json();
		})
		.then(data => {
			console.log("Parsed API Response Data:", data);

			console.log("Data.payload:", data.payload);
			console.log("Data.payload.visits:", data.payload?.visits); // Using optional chaining for safety
			console.log("Is data.payload.visits an array?", Array.isArray(data.payload?.visits));

			// Correctly handle the structure: visits might be directly in payload if not nested under 'visits'
			const visits = data.payload && Array.isArray(data.payload.visits) ? data.payload.visits : (Array.isArray(data.payload) ? data.payload : []);

			// --- Pagination state update ---
			currentPage = data.payload && typeof data.payload.currentPage === 'number' ? data.payload.currentPage : 0;
			totalPages = data.payload && typeof data.payload.totalPages === 'number' ? data.payload.totalPages : 1;

			console.log("Extracted 'visits' array:", visits);

			if (data.statusCode !== 200) {
				Swal.fire('Error', data.message || 'An error occurred while fetching daily visits.', 'error');
				if (dailyVisitsDataTable) {
					dailyVisitsDataTable.clear().destroy();
					dailyVisitsDataTable = null;
				}
				document.getElementById('visitsTableBody').innerHTML = '<tr><td colspan="30" class="text-center">Error fetching data.</td></tr>'; // Updated colspan
				hideLoader();
				return;
			}

			if (visits.length === 0) {
				if (dailyVisitsDataTable) {
					dailyVisitsDataTable.clear().destroy();
					dailyVisitsDataTable = null;
				}
				document.getElementById('visitsTableBody').innerHTML = '<tr><td colspan="30" class="text-center">No daily visits found for the selected criteria.</td></tr>'; // Updated colspan
				hideLoader();
				return;
			}

			if (dailyVisitsDataTable) {
				dailyVisitsDataTable.destroy();
				dailyVisitsDataTable = null;
			}
			const tbody = document.getElementById('visitsTableBody');
			tbody.innerHTML = '';

			visits.forEach((visit, index) => {
				const products = Array.isArray(visit.productsDiscussed)
					? visit.productsDiscussed.map(escapeHtml).join(', ')
					: '';

				const row = document.createElement('tr');
				row.innerHTML =
					'<td class="num-col">' + (index + 1) + '</td>' +
					'<td class="text-center"><input type="checkbox" data-tour-visit-id="' + escapeHtml(visit.tourVisitId || '') + '"></td>' +
					'<td class="str-col">' + escapeHtml(visit.tourVisitId || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.salesperson || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.visitType || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.orgName || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.zoneName || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.contactPerson || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.clientType || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.purpose || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.location || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.outcome || '') + '</td>' +
					'<td class="str-col">' + products + '</td>' +
					'<td class="str-col">' + (visit.estimateGiven ? 'Yes' : 'No') + '</td>' +
					'<td class="str-col">' + (visit.orderBooked ? 'Yes' : 'No') + '</td>' +
					'<td class="num-col">' + (visit.orderValue != null ? visit.orderValue : 0) + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.tasks || '') + '</td>' +
					'<td class="str-col">' + formatDate(visit.visitTime) + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.createdBy || '') + '</td>' +
					'<td class="num-col">' + formatDate(visit.createdAt) + '</td>' +
					// Added new table cells for the new data fields
					'<td class="str-col">' + (visit.closingLocation ? escapeHtml(visit.closingLocation) : 'NA') + '</td>' +
  '<td class="num-col">' + (visit.closingDistance ? escapeHtml(visit.closingDistance) : 'NA') + '</td>' +
  '<td class="num-col">' + (visit.totalDistance ? escapeHtml(visit.totalDistance) : 'NA') + '</td>' +
  '<td class="num-col">' + (visit.onwardRouteCost == 0.0 ? 'NA' : escapeHtml(visit.onwardRouteCost)) + '</td>' +
  '<td class="num-col">' + (visit.returnRouteCost == 0.0 ? 'NA' : escapeHtml(visit.returnRouteCost)) + '</td>' +  // End of new cells
  '<td class="str-col">' + escapeHtml(visit.journeyType || '') + '</td>' +
					'<td class="str-col">' + escapeHtml(visit.status || '') + '</td>' +
					'<td class="str-col">' +
					'<button class="btn btn-sm btn-action btn-selfie" onclick="showSelfieImages(' + visit.id + ')">' +
					'<i class="fas fa-eye"></i> <span class="btn-label">View Selfie</span>' +
					'</button>' +
					'</td>' +
					'<td class="str-col">' +
					'<button class="btn btn-sm btn-action btn-visitfile" onclick="showVisitFile(' + visit.id + ')">' +
					'<i class="fas fa-file-alt"></i> <span class="btn-label">View Visit File</span>' +
					'</button>' +
					'</td>' +
					'<td class="str-col">' +
					'<button class="btn btn-sm btn-action btn-warning" onclick="showExpense(\'' + escapeHtml(visit.tourVisitId || '') + '\')">' +
					'<i class="fas fa-rupee-sign"></i> <span class="btn-label">View Expense</span>' +
					'</button>' +
					'</td>';

				tbody.appendChild(row);
			});

			// Remove DataTables' pagination, searching, length UI
			dailyVisitsDataTable = $('#dailyVisitsTable').DataTable({
				scrollX: false,
				columnDefs: [
					{ targets: 0, orderable: true },
					{ targets: 1, orderable: false }
				],
				order: [[0, 'asc']],
				destroy: true,
				searching: false,
				lengthChange: false,
				paging: false, // Disable DataTables' own paging
				info: false
			});
			// --- Render custom pagination ---
			renderCustomPagination();
			hideLoader();
		})
		.catch(err => {
			hideLoader();
			// Always render pagination on error as well
			renderCustomPagination();
			console.error('Fetch error:', err);
			Swal.fire('Error', `Unable to fetch daily visits: ${err.message}`, 'error');
		});
}

// --- Custom Pagination Rendering ---
function renderCustomPagination() {
	var pagination = document.getElementById('customPagination');
	if (!pagination) return;
	pagination.innerHTML = '';

	if (totalPages <= 1) return; // No pagination needed

	// Previous button
	var prevDisabled = currentPage === 0 ? ' disabled' : '';
	pagination.innerHTML += '<li class="page-item' + prevDisabled + '"><a class="page-link" href="#" onclick="gotoPage(' + (currentPage - 1) + ');return false;">Previous</a></li>';

	// Page numbers (max 5)
	var maxPagesToShow = 5;
	var startPage = Math.max(0, Math.min(currentPage - 2, totalPages - maxPagesToShow));
	var endPage = Math.min(totalPages, startPage + maxPagesToShow);

	for (var i = startPage; i < endPage; i++) {
		var active = i === currentPage ? ' active' : '';
		pagination.innerHTML += '<li class="page-item' + active + '"><a class="page-link" href="#" onclick="gotoPage(' + i + ');return false;">' + (i + 1) + '</a></li>';
	}

	// Next button
	var nextDisabled = currentPage >= totalPages - 1 ? ' disabled' : '';
	pagination.innerHTML += '<li class="page-item' + nextDisabled + '"><a class="page-link" href="#" onclick="gotoPage(' + (currentPage + 1) + ');return false;">Next</a></li>';
}

// --- Pagination navigation handler ---
function gotoPage(page) {
	if (page < 0 || page >= totalPages || page === currentPage) return;
	const createdBy = document.getElementById('employeeDropdown').value;
	const startDate = document.getElementById('fromDateFilter').value;
	const endDate = document.getElementById('toDateFilter').value;
	loadDailyVisits(createdBy, startDate, endDate, page);
}

// --- Update all loadDailyVisits calls to include page param ---
document.addEventListener('DOMContentLoaded', function () {
	// ...existing code...
	document.getElementById('employeeDropdown').addEventListener('change', function() {
		const createdBy = this.value;
		const startDate = document.getElementById('fromDateFilter').value;
		const endDate = document.getElementById('toDateFilter').value;
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});
	document.getElementById('fromDateFilter').addEventListener('change', function() {
		const createdBy = document.getElementById('employeeDropdown').value;
		const startDate = this.value;
		const endDate = document.getElementById('toDateFilter').value;
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});
	document.getElementById('toDateFilter').addEventListener('change', function() {
		const createdBy = document.getElementById('employeeDropdown').value;
		const startDate = document.getElementById('fromDateFilter').value;
		const endDate = this.value;
		loadDailyVisits(createdBy, startDate, endDate, 0);
	});
	document.getElementById('clearFilterBtn').addEventListener('click', function() {
		document.getElementById('employeeDropdown').value = '';
		document.getElementById('fromDateFilter').value = '';
		document.getElementById('toDateFilter').value = '';
		loadDailyVisits('', '', '', 0);
	});
	// ...existing code...
});

function handlePaymentDone() {
        const selectedTourVisitIds = [];
        // Iterate over DataTable rows to get checked checkboxes
        if (dailyVisitsDataTable) {
            dailyVisitsDataTable.rows().every(function() {
                const row = this.node();
                const checkbox = $(row).find('input[type="checkbox"][data-tour-visit-id]');
                if (checkbox.is(':checked')) {
                    selectedTourVisitIds.push(checkbox.data('tour-visit-id'));
                }
            });
        } else {
            // Fallback if DataTable is not initialized (e.g., no initial data)
            $('#dailyVisitsTable tbody input[type="checkbox"][data-tour-visit-id]:checked').each(function() {
                selectedTourVisitIds.push($(this).data('tour-visit-id'));
            });
        }

        if (selectedTourVisitIds.length === 0) {
            Swal.fire('Info', 'Please select at least one daily visit to mark as "Payment Done".', 'info');
            return;
        }

        Swal.fire({
            title: 'Confirm Payment',
            text: `Are you sure you want to mark ${selectedTourVisitIds.length} selected expenses as "Payment Done"?`,
            icon: 'warning',
            showCancelButton: true,
            confirmButtonColor: '#3085d6',
            cancelButtonColor: '#d33',
            confirmButtonText: 'Yes, proceed!'
        }).then((result) => {
            if (result.isConfirmed) {
                showLoader();
                const params = new URLSearchParams();
                selectedTourVisitIds.forEach(id => {
                    params.append('tourVisitIdList', id);
                });

                fetch('updateExpenseStatusForPaymentByTourVisitId?' + params.toString(), {
                    method: 'POST', // Use POST as per your curl command
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded', // This is typical for query parameters in POST
                    },
                    // No body is needed for x-www-form-urlencoded with params in URL
                })
                .then(response => {
                    if (!response.ok) {
                        const contentType = response.headers.get("content-type");
                        if (contentType && contentType.indexOf("application/json") !== -1) {
                            return response.json().then(errorData => {
                                throw new Error(errorData.message || `HTTP error! Status: ${response.status}`);
                            });
                        } else {
                            return response.text().then(text => {
                                throw new Error(`HTTP error! Status: ${response.status}, Details: ${text}`);
                            });
                        }
                    }
                    return response.json();
                })
                .then(data => {
                    hideLoader();
                    if (data.statusCode === 200) {
                        Swal.fire(
                            'Success!',
                            data.message || 'Expense status updated successfully!',
                            'success'
                        ).then(() => {
                            // Reload the table to reflect the updated statuses
                            const createdBy = document.getElementById('employeeDropdown').value;
                            const startDate = document.getElementById('fromDateFilter').value;
                            const endDate = document.getElementById('toDateFilter').value;
                            loadDailyVisits(createdBy, startDate, endDate);
                        });
                    } else {
                        Swal.fire(
                            'Error!',
                            data.message || 'Failed to update expense status.',
                            'error'
                        );
                    }
                })
                .catch(error => {
                    hideLoader();
                    console.error('API Error:', error);
                    Swal.fire('Error!', `Failed to update expense status: ${error.message}`, 'error');
                });
            }
        });
    }

    function formatDateTime(iso) {
      if (!iso) return '';
      var date = new Date(iso);
      var day = ('0' + date.getDate()).slice(-2);
      var month = ('0' + (date.getMonth() + 1)).slice(-2);
      var year = date.getFullYear();
      var hours = ('0' + date.getHours()).slice(-2);
      var minutes = ('0' + date.getMinutes()).slice(-2);
      return day + '-' + month + '-' + year; // Only returns date
    }

    function formatDate(isoDate) {
      if (!isoDate) return '';
      var date = new Date(isoDate);
      var day = ('0' + date.getDate()).slice(-2);
      var month = ('0' + (date.getMonth() + 1)).slice(-2);
      var year = date.getFullYear();
      return day + '-' + month + '-' + year;
    }

    function escapeHtml(text) {
      if (!text) return '';
      var map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
      };
      return String(text).replace(/[&<>"']/g, function(s) {
        return map[s];
      });
    }

    function showSelfieImages(visitId) {
      var modalBody = document.getElementById('imageModalBody');
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading images...</div>';
      fetch('visit-selfie/' + visitId)
        .then(function (res) {
            if (!res.ok) { throw new Error(`HTTP error! status: ${res.status}`); }
            return res.json();
        })
        .then(function (data) {
          if (data.statusCode !== 200 || !Array.isArray(data.payload) || data.payload.length === 0) {
            modalBody.innerHTML = '<p>No images available.</p>';
            return;
          }
          modalBody.innerHTML = data.payload.map(function (img) {
            var type = img.imageType || 'jpeg';
            return '<img src="data:' + type + ';base64,' + img.imageData + '" class="img-fluid mb-3" alt="' + escapeHtml(img.imageName || 'Image') + '" />';
          }).join('');
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading images.</p>';
          console.error("Error fetching selfie images:", error);
        });
      new bootstrap.Modal(document.getElementById('imageModal')).show();
    }

    function showVisitFile(visitId) {
      var modalBody = document.getElementById('visitFileModalBody');
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
      fetch('visit-file/' + visitId)
        .then(function (res) {
            if (!res.ok) { throw new Error(`HTTP error! status: ${res.status}`); }
            return res.json();
        })
        .then(function (data) {
          if (data.statusCode !== 200 || !data.payload || !data.payload.fileData) {
            modalBody.innerHTML = '<p>File not found or not available.</p>';
            return;
          }
          var fileData = data.payload.fileData;
          var fileName = data.payload.fileName || '';
          var fileType = data.payload.fileType || '';
          var extension = (fileName.split('.').pop() || '').toLowerCase();

          if (fileType.startsWith('image/')) {
            modalBody.innerHTML = '<img src="data:' + fileType + ';base64,' + fileData + '" class="img-fluid" alt="Visit File" />';
          } else if (fileType.startsWith('audio/')) {
            modalBody.innerHTML = '<audio controls style="width:100%"><source src="data:' + fileType + ';base64,' + fileData + '" /></audio>';
          } else if (fileType === 'application/pdf' || extension === 'pdf') {
            modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
          } else if (fileType.startsWith('video/')) {
            modalBody.innerHTML = '<video controls style="width:100%"><source src="data:' + fileType + ';base64,' + fileData + '" /></video>';
          } else {
            modalBody.innerHTML = '<p>File format not supported.</p>';
          }
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file.</p>';
          console.error("Error fetching visit file:", error);
        });

      new bootstrap.Modal(document.getElementById('visitFileModal')).show();
    }

    function showExpense(tourVisitId) {
        var modalBody = document.getElementById('expenseModalBody');
        // Store the current content before loading new data
        _expenseModalPrevContent = modalBody.innerHTML;

        modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading expense...</div>';

        // Utility: Convert camelCase or snake_case to Pascal Case
        function formatKeyName(key) {
            return key
                .replace(/([a-z])([A-Z])/g, '$1 $2')
                .replace(/_/g, ' ')
                .replace(/\b\w/g, function (char) {
                    return char.toUpperCase();
                });
        }

        // Utility: Convert ISO date with microseconds to dd-mm-yy
        function formatDateToDDMMYY(dateStr) {
            if (!dateStr) return '';

            const cleanedDateStr = dateStr.split('.')[0].replace('T', ' ');
            const date = new Date(cleanedDateStr);
            if (isNaN(date)) return dateStr;

            const day = ('0' + date.getDate()).slice(-2);
            const month = ('0' + (date.getMonth() + 1)).slice(-2);
            const year = String(date.getFullYear()).slice(-2);

            return day + '-' + month + '-' + year;
        }

        // Fetch expense data for admin/manager
        fetch('getExpenseForAdminOrManager?tourVisitId=' + encodeURIComponent(tourVisitId))
            .then(function (res) {
                if (!res.ok) throw new Error('HTTP error! status: ' + res.status);
                return res.json();
            })
            .then(function (data) {
                if (data.statusCode !== 200 || !data.payload) {
                    modalBody.innerHTML = '<p>No expense data found.</p>';
                    return;
                }

                // The payload is an array with a single object in your example, so take the first element.
                var expense = Array.isArray(data.payload) ? data.payload[0] : data.payload;
                if (!expense) {
                    modalBody.innerHTML = '<p>No expense found for this visit.</p>';
                    return;
                }

                // Log current expense status for debugging
                let currentExpenseStatus = expense.expenseStatus;
                console.log('Expense Status for TourVisitId ' + tourVisitId + ':', currentExpenseStatus);

                // Clean up unnecessary fields before displaying
                // These fields contain raw file data/paths and are handled by separate view functions
                delete expense.travelExpenseBillFileData;
                delete expense.travelExpenseBillFilePath;
                delete expense.journeyType;
                delete expense.travelExpenseBillFileType;

                // Process other expenses to remove their raw file data/paths
                var otherExpenses = Array.isArray(expense.otherExpenses) ? expense.otherExpenses.map(function (oe) {
                    var oeCopy = Object.assign({}, oe); // Create a copy to avoid modifying original object
                    delete oeCopy.travelExpenseBillFileName; // These are usually associated with main expense
                    delete oeCopy.travelExpenseBillFilePath;
                    delete oeCopy.travelExpenseBillFileType;
                    delete oeCopy.travelExpenseBillFileData;
                    delete oeCopy.referenceNumber;
                    delete oeCopy.otherExpenseBillFileData; // Raw data of other expense bill
                    delete oeCopy.otherExpenseBillFilePath;
                    delete oeCopy.otherExpenseBillFileType;
                    // Note: oeCopy.id is needed for viewOtherExpenseBillFile, so don't delete it here
                    return oeCopy;
                }) : [];
                expense.otherExpenses = otherExpenses; // Update the otherExpenses property with the cleaned array

                var html = '<div class="card mb-2"><div class="card-body p-2">';
                html += '<table class="table table-sm table-borderless mb-2">';

                // --- Explicitly display Expense Status at the top ---
                if (expense.expenseStatus) {
                    html += '<tr><td class="fw-bold" style="width:180px;">Expense Status</td><td><span class="badge badge-gradient-primary fs-6">' + escapeHtml(expense.expenseStatus) + '</span></td></tr>';
                }

                var insertedTravelFileRow = false; // Flag to check if travel expense bill row was inserted

                // Loop through all other keys in the expense object
                Object.keys(expense).forEach(function (key) {
                    // Skip keys that are handled separately or not meant for direct display
                    if (
                        key === 'id' ||                 // Handled internally by other functions, not for display
                        key === 'reference' ||          // Not in your example, but often a similar concept to referenceNumber
                        key === 'referenceNumber' ||    // Not typically displayed in details
                        key === 'otherExpenses' ||      // Handled in a separate section below
                        key === 'expenseStatus' ||      // Already handled explicitly at the top
                        key === 'paymentDoneBy' ||      // You explicitly wanted this removed from display
                        key.toLowerCase() === 'createdby' || // You explicitly wanted this removed from display
                        key.toLowerCase() === 'paymentdoneat' || // You explicitly wanted this removed from display
                        // Also explicitly skip bill file names as we have a view button for them
                        key === 'travelExpenseBillFileName'
                    ) {
                        return; // Skip this key and continue to the next
                    }

                    const label = formatKeyName(key); // Format key to a human-readable label
                    let valueToDisplay = expense[key];

                    // Format date fields to dd-mm-yy
                    if (
                        key.toLowerCase().includes('date') ||
                        key.toLowerCase().includes('createdat')
                    ) {
                        valueToDisplay = formatDateToDDMMYY(valueToDisplay);
                    }

                    // Special handling for 'location' to insert the travel bill button right after it
                    if (key === 'location') {
                        html += '<tr><td class="fw-bold" style="width:180px;">' + label + '</td><td>' + (valueToDisplay == null ? '' : escapeHtml(valueToDisplay)) + '</td></tr>';
                        // If a travel expense bill file exists, add a button to view it
                        if (expense.travelExpenseBillFileName && expense.id) {
                            html += '<tr><td class="fw-bold">Travel Expense Bill</td><td>' +
                                '<button class="btn btn-sm btn-outline-primary" onclick="viewExpenseBillFile(' + expense.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                                '</td></tr>';
                            insertedTravelFileRow = true; // Set flag
                        }
                    }
                    // Special handling for numeric fields like total expenses/distance to format them
                    else if (key === 'totalExpense' || key === 'travelExpense' || key === 'totalDistanceKm') {
                        html += '<tr><td class="fw-bold">' + label + '</td><td><span class="badge bg-success fs-6">' +
                            (valueToDisplay == null ? '' : Number(valueToDisplay).toFixed(2)) + // Format to 2 decimal places
                            '</span></td></tr>';
                    }
                    // Default handling for all other fields
                    else {
                        html += '<tr><td class="fw-bold">' + label + '</td><td>' + (valueToDisplay == null ? '' : escapeHtml(valueToDisplay)) + '</td></tr>';
                    }
                });

                // Fallback for travel expense bill if 'location' logic didn't trigger it (e.g., location is null)
                if (!insertedTravelFileRow && expense.travelExpenseBillFileName && expense.id) {
                    html += '<tr><td class="fw-bold">Bill File</td><td>' +
                        '<button class="btn btn-sm btn-outline-primary" onclick="viewExpenseBillFile(' + expense.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                        '</td></tr>';
                }

                html += '</table>';
                html += '</div></div>';

                // --- Other Expenses Section ---
                html += '<div class="card mt-3"><div class="card-body p-2">'; // Added mt-3 for spacing
                html += '<h6 class="mb-3 text-primary"><i class="fas fa-receipt"></i> Other Expenses</h6>';
                if (otherExpenses.length === 0) {
                    html += '<div class="text-muted">No other expenses.</div>';
                } else {
                    otherExpenses.forEach(function (oe, idx) {
                        html += '<div class="mb-2 border rounded p-2">';
                        html += '<div class="mb-1 fw-bold text-secondary">Other Expense #' + (idx + 1) + '</div>';
                        html += '<table class="table table-sm table-borderless mb-0">';
                        Object.keys(oe).forEach(function (oekey) {
                            const label = formatKeyName(oekey);
                            let oeValue = oe[oekey];

                            // Format date fields for other expenses
                            if (
                                oekey.toLowerCase().includes('date') ||
                                oekey.toLowerCase().includes('createdat')
                            ) {
                                oeValue = formatDateToDDMMYY(oeValue);
                            }
                            // Special handling for other expense bill file
                            // IMPORTANT: Ensure oe.id is valid before using it in the onclick
                            if (oekey === 'otherExpenseBillFileName' && oe[oekey] && oe.id !== undefined && oe.id !== null) {
                                html += '<tr><td class="fw-bold" style="width:150px;">Other Expense Bill</td><td>' +
                                    '<button class="btn btn-sm btn-outline-primary" onclick="viewOtherExpenseBillFile(' + oe.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                                    '</td></tr>';
                            }
                            // Exclude specific fields from direct display in other expenses
                            else if (
                                oekey !== 'id' && // Do not display ID directly
                                oekey !== 'reference' &&
                                oekey !== 'referenceNumber' &&
                                oekey !== 'otherExpenseBillFileName' // Already handled by the button
                            ) {
                                html += '<tr><td class="fw-bold" style="width:150px;">' + label + '</td><td>' + (oeValue == null ? '' : escapeHtml(oeValue)) + '</td></tr>';
                            }
                        });
                        html += '</table></div>';
                    });
                }
                html += '</div></div>';

                modalBody.innerHTML = html; // Set the generated HTML to the modal body
            })
            .catch(function (error) {
                modalBody.innerHTML = '<p>Error loading expense data.</p>';
                console.error("Error fetching expense:", error);
            });

        // Show the modal after the content is loaded or an error occurs
        new bootstrap.Modal(document.getElementById('expenseModal')).show();
    }

    function viewExpenseBillFile(expenseId) {
      var modalBody = document.getElementById('expenseModalBody');
      window._expenseModalPrevContent = modalBody.innerHTML; // Store current content
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
      fetch('expensesTravelFile/' + encodeURIComponent(expenseId))
        .then(function (res) {
          if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
          }
          return res.json();
        })
        .then(function (data) {
          var fileType = data?.payload?.fileType;
          var fileData = data?.payload?.fileData || data?.payload?.fileContent; // Handle both potential field names
          var fileName = data?.payload?.fileName || 'file';
          if (!data || data.statusCode !== 200 || !fileData) {
            modalBody.innerHTML = '<p>File not found or not available.</p>';
            return;
          }
          if (fileType && fileType.startsWith('image/')) {
            modalBody.innerHTML = '<img src="data:' + fileType + ';base64,' + fileData + '" class="img-fluid" alt="Travel Expense Bill" />';
          } else if (fileType === 'application/pdf') {
            modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
          } else if (fileType === 'application/octet-stream' || !fileType) {
            var ext = (fileName.split('.').pop() || '').toLowerCase();
            if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)) {
              modalBody.innerHTML = '<img src="data:image/' + ext + ';base64,' + fileData + '" class="img-fluid" alt="Travel Expense Bill" />';
            } else if (ext === 'pdf') {
              modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
            } else {
              modalBody.innerHTML = '<a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-success">Download File</a><p class="mt-2">File type not directly displayable.</p>';
            }
          } else {
            modalBody.innerHTML = '<a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-success">Download File</a><p class="mt-2">File type not directly displayable.</p>';
          }
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file.</p>';
          console.error("Error fetching travel expense file:", error);
        });
    }

    function viewOtherExpenseBillFile(otherExpenseId) {
      var modalBody = document.getElementById('expenseModalBody');
      window._expenseModalPrevContent = modalBody.innerHTML; // Store current content
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
      fetch('OtherExpensesFile/' + encodeURIComponent(otherExpenseId))
        .then(function (res) {
          if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
          }
          return res.json();
        })
        .then(function (data) {
          var fileType = data?.payload?.fileType;
          var fileData = data?.payload?.fileData || data?.payload?.fileContent; // Handle both potential field names
          var fileName = data?.payload?.fileName || 'file';
          if (!data || data.statusCode !== 200 || !fileData) {
            modalBody.innerHTML = '<p>File not found or not available.</p>';
            return;
          }
          if (fileType && fileType.startsWith('image/')) {
            modalBody.innerHTML = '<img src="data:' + fileType + ';base64,' + fileData + '" class="img-fluid" alt="Other Expense Bill" />';
          } else if (fileType === 'application/pdf') {
            modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
          } else if (fileType === 'application/octet-stream' || !fileType) {
            var ext = (fileName.split('.').pop() || '').toLowerCase();
            if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)) {
              modalBody.innerHTML = '<img src="data:image/' + ext + ';base64,' + fileData + '" class="img-fluid" alt="Other Expense Bill" />';
            } else if (ext === 'pdf') {
              modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
            } else {
              modalBody.innerHTML = '<a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-success">Download File</a><p class="mt-2">File type not directly displayable.</p>';
            }
          } else {
              modalBody.innerHTML = '<a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-success">Download File</a><p class="mt-2">File type not directly displayable.</p>';
          }
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file.</p>';
          console.error("Error fetching other expense file:", error);
        });
    }

    function restoreExpenseModalContent() {
        if (window._expenseModalPrevContent) {
            document.getElementById('expenseModalBody').innerHTML = window._expenseModalPrevContent;
            window._expenseModalPrevContent = ''; // Clear the stored content after restoring
        }
    }
  </script>
</body>

</html>