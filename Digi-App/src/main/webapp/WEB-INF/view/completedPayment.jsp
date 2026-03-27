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
rotate(
360deg
);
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

.btn-warning {
	/* Re-using btn-warning for expense, customize if needed */
	color: #343a40 !important;
	border: none;
}

.btn-warning:hover, .btn-warning:focus {
	color: #343a40 !important;
	box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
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
					<h4 class="card-title mb-0">Daily Visits</h4>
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
						</div>
					</div>
					<div style="overflow-x: scroll;">
						<table id="dailyVisitsTable"
							class="table table-striped table-bordered table-hover">
							<thead class="bg-info-gradient text-white">
								<tr>
									<th class="num-col">Sr. No.</th>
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
					<!-- Custom Pagination Bar -->
					<div id="customPagination" class="d-flex justify-content-end align-items-center mt-2"></div>
				</div>
			</div>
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
        populateEmployeeDropdown().then(() => {
            // Initial load without createdBy, startDate, or endDate parameters
            loadDailyVisits('', '', '');
        });

        document.getElementById('employeeDropdown').addEventListener('change', function() {
            const createdBy = this.value;
            const startDate = document.getElementById('fromDateFilter').value;
            const endDate = document.getElementById('toDateFilter').value;
            console.log("Employee dropdown changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
            loadDailyVisits(createdBy, startDate, endDate, 0, pageSize);
        });

        document.getElementById('fromDateFilter').addEventListener('change', function() {
            const createdBy = document.getElementById('employeeDropdown').value;
            const startDate = this.value;
            const endDate = document.getElementById('toDateFilter').value;
            console.log("From Date changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
            loadDailyVisits(createdBy, startDate, endDate, 0, pageSize);
        });

        document.getElementById('toDateFilter').addEventListener('change', function() {
            const createdBy = document.getElementById('employeeDropdown').value;
            const startDate = document.getElementById('fromDateFilter').value;
            const endDate = this.value;
            console.log("To Date changed. Calling loadDailyVisits with:", { createdBy, startDate, endDate });
            loadDailyVisits(createdBy, startDate, endDate, 0, pageSize);
        });

        document.getElementById('clearFilterBtn').addEventListener('click', function() {
            document.getElementById('employeeDropdown').value = '';
            document.getElementById('fromDateFilter').value = '';
            document.getElementById('toDateFilter').value = '';
            console.log("Clear Filter button clicked. Calling loadDailyVisits with empty filters.");
            loadDailyVisits('', '', '', 0, pageSize);
        });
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

    function renderCustomPagination() {
        var container = document.getElementById('customPagination');
        if (!container) return;
        container.innerHTML = '';

        // Don't show pagination if only one page
        if (totalPages <= 1) return;

        var html = '<nav><ul class="pagination pagination-sm mb-0">';

        // Previous button
        html += '<li class="page-item' + (currentPage === 0 ? ' disabled' : '') + '">';
        html += '<button class="page-link" onclick="gotoPage(' + (currentPage - 1) + ')" ' + (currentPage === 0 ? 'tabindex="-1" aria-disabled="true"' : '') + '>Previous</button></li>';

        // Calculate start and end page numbers (max 5)
        var startPage = Math.max(0, Math.min(currentPage - 2, totalPages - 5));
        var endPage = Math.min(totalPages, startPage + 5);

        for (var i = startPage; i < endPage; i++) {
            html += '<li class="page-item' + (i === currentPage ? ' active' : '') + '">';
            html += '<button class="page-link" onclick="gotoPage(' + i + ')">' + (i + 1) + '</button></li>';
        }

        // Next button
        html += '<li class="page-item' + (currentPage === totalPages - 1 ? ' disabled' : '') + '">';
        html += '<button class="page-link" onclick="gotoPage(' + (currentPage + 1) + ')" ' + (currentPage === totalPages - 1 ? 'tabindex="-1" aria-disabled="true"' : '') + '>Next</button></li>';

        html += '</ul></nav>';
        container.innerHTML = html;
    }

    function gotoPage(page) {
        if (page < 0 || page >= totalPages || page === currentPage) return;
        currentPage = page;
        // Use current filters
        var createdBy = document.getElementById('employeeDropdown').value;
        var startDate = document.getElementById('fromDateFilter').value;
        var endDate = document.getElementById('toDateFilter').value;
        loadDailyVisits(createdBy, startDate, endDate, currentPage, pageSize);
    }

    // Modified loadDailyVisits to accept page and size
    function loadDailyVisits(createdBy, startDate, endDate, page, size) {
        if (typeof page === 'undefined') page = 0;
        if (typeof size === 'undefined') size = pageSize;
        currentPage = page;
        pageSize = size;

        showLoader();

        var apiUrl = 'getVisitsByExpenseStatus?';
        var params = [];
        params.push('page=' + encodeURIComponent(page));
        params.push('size=' + encodeURIComponent(size));
        if (createdBy) params.push('createdBy=' + encodeURIComponent(createdBy));
        if (startDate) params.push('startDate=' + encodeURIComponent(startDate));
        if (endDate) params.push('endDate=' + encodeURIComponent(endDate));
        apiUrl += params.join('&');

        fetch(apiUrl)
            .then(function(response) {
                if (!response.ok) {
                    var contentType = response.headers.get("content-type");
                    if (contentType && contentType.indexOf("application/json") !== -1) {
                        return response.json().then(function(errorData) {
                            throw new Error(errorData.message || 'HTTP error! status: ' + response.status);
                        });
                    } else {
                        return response.text().then(function(text) {
                            throw new Error('HTTP error! status: ' + response.status + ', Details: ' + text);
                        });
                    }
                }
                return response.json();
            })
            .then(function(data) {
                var visits = data.payload && Array.isArray(data.payload.visits) ? data.payload.visits : [];
                totalPages = data.payload && typeof data.payload.totalPages === 'number' ? data.payload.totalPages : 1;
                currentPage = data.payload && typeof data.payload.currentPage === 'number' ? data.payload.currentPage : 0;

                var tbody = document.getElementById('visitsTableBody');
                tbody.innerHTML = '';

                if (data.statusCode !== 200) {
                    tbody.innerHTML = '<tr><td colspan="29" class="text-center">Error fetching data.</td></tr>';
                    renderCustomPagination();
                    hideLoader();
                    return;
                }
                if (visits.length === 0) {
                    tbody.innerHTML = '<tr><td colspan="29" class="text-center">No daily visits found for the selected criteria.</td></tr>';
                    renderCustomPagination();
                    hideLoader();
                    return;
                }

                // Render table rows (avoid template literals)
                for (var index = 0; index < visits.length; index++) {
                    var visit = visits[index];
                    var products = Array.isArray(visit.productsDiscussed)
                        ? visit.productsDiscussed.map(escapeHtml).join(', ')
                        : '';
                    var row = document.createElement('tr');
                    var html = '';
                    html += '<td class="num-col">' + (index + 1 + (currentPage * pageSize)) + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.tourVisitId || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.salesperson || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.visitType || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.orgName || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.zoneName || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.contactPerson || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.clientType || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.purpose || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.location || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.outcome || '') + '</td>';
                    html += '<td class="str-col">' + products + '</td>';
                    html += '<td class="str-col">' + (visit.estimateGiven ? 'Yes' : 'No') + '</td>';
                    html += '<td class="str-col">' + (visit.orderBooked ? 'Yes' : 'No') + '</td>';
                    html += '<td class="num-col">' + (visit.orderValue != null ? visit.orderValue : 0) + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.tasks || '') + '</td>';
                    html += '<td class="str-col">' + formatDate(visit.visitTime) + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.createdBy || '') + '</td>';
                    html += '<td class="num-col">' + formatDate(visit.createdAt) + '</td>';
                    html += '<td class="str-col">' + (visit.closingLocation ? escapeHtml(visit.closingLocation) : 'NA') + '</td>';
                    html += '<td class="num-col">' + (visit.closingDistance ? escapeHtml(visit.closingDistance) : 'NA') + '</td>';
                    html += '<td class="num-col">' + (visit.totalDistance ? escapeHtml(visit.totalDistance) : 'NA') + '</td>';
                    html += '<td class="num-col">' + (visit.onwardRouteCost == 0.0 ? 'NA' : escapeHtml(visit.onwardRouteCost)) + '</td>';
                    html += '<td class="num-col">' + (visit.returnRouteCost == 0.0 ? 'NA' : escapeHtml(visit.returnRouteCost)) + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.journeyType || '') + '</td>';
                    html += '<td class="str-col">' + escapeHtml(visit.status || '') + '</td>';
                    html += '<td class="str-col">' +
                        '<button class="btn btn-sm btn-action btn-selfie" onclick="showSelfieImages(' + visit.id + ')">' +
                        '<i class="fas fa-eye"></i> <span class="btn-label">View Selfie</span>' +
                        '</button>' +
                        '</td>';
                    html += '<td class="str-col">' +
                        '<button class="btn btn-sm btn-action btn-visitfile" onclick="showVisitFile(' + visit.id + ')">' +
                        '<i class="fas fa-file-alt"></i> <span class="btn-label">View Visit File</span>' +
                        '</button>' +
                        '</td>';
                    html += '<td class="str-col">' +
                        '<button class="btn btn-sm btn-action btn-warning" onclick="showExpense(\'' + escapeHtml(visit.tourVisitId || '') + '\')">' +
                        '<i class="fas fa-rupee-sign"></i> <span class="btn-label">View Expense</span>' +
                        '</button>' +
                        '</td>';
                    row.innerHTML = html;
                    tbody.appendChild(row);
                }

                renderCustomPagination();
                hideLoader();
            })
            .catch(function(err) {
                hideLoader();
                var tbody = document.getElementById('visitsTableBody');
                tbody.innerHTML = '<tr><td colspan="29" class="text-center">Unable to fetch daily visits: ' + escapeHtml(err.message) + '</td></tr>';
                renderCustomPagination();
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
      return day + '-' + month + '-' + year;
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
            var type = img.imageType || 'image/jpeg';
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
            modalBody.innerHTML = '<p>File format not supported. <a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-sm btn-primary">Download File</a></p>';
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
        var modalFooter = document.getElementById('expenseModalFooter');
        // Store current content of modalBody before loading new content
        window._expenseModalPrevContent = modalBody.innerHTML;
        modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading expense...</div>';
        modalFooter.innerHTML = '<button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>'; // Ensure close button is always there

        function escapeHtml(text) {
            if (text === null || text === undefined) return '';
            text = text.toString();
            var map = {
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                '"': '&quot;',
                "'": '&#039;'
            };
            return text.replace(/[&<>"']/g, function(m) { return map[m]; });
        }

        function formatDate(isoString) {
            if (!isoString) return '';
            let d = new Date(isoString);
            if (isNaN(d)) return isoString;
            return d.toLocaleString('en-IN', {
                day: '2-digit', month: 'short', year: 'numeric',
                hour: '2-digit', minute: '2-digit', hour12: true
            });
        }

        // Convert camelCase or PascalCase keys to spaced Title Case words
        function formatKey(key) {
            // Insert a space before all caps and capitalize first letters
            let result = key
                // Add space before uppercase letters that are preceded by lowercase or number
                .replace(/([a-z0-9])([A-Z])/g, '$1 $2')
                // Add space before sequences of capitals followed by lowercase (for acronyms)
                .replace(/([A-Z])([A-Z][a-z])/g, '$1 $2')
                .toLowerCase();

            // Capitalize first letter of each word
            result = result.replace(/\b\w/g, char => char.toUpperCase());

            return result;
        }

        function fetchEmployeeName(empId) {
            if (!empId) return Promise.resolve('');
            return fetch('getEmployeeNameByEmpId?empId=' + encodeURIComponent(empId))
                .then(res => {
                    if (!res.ok) throw new Error(`Employee API error: ${res.status}`);
                    return res.json();
                })
                .then(data => {
                    if (data.statusCode === 200 && data.payload) {
                        return data.payload;
                    } else {
                        return empId; // Return original ID if name not found
                    }
                })
                .catch(() => empId); // Return original ID on error
        }

        fetch('getExpenseForAdminOrManager?tourVisitId=' + encodeURIComponent(tourVisitId))
            .then(function (res) {
                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`);
                }
                return res.json();
            })
            .then(async function (data) {
                if (data.statusCode !== 200 || !data.payload) {
                    modalBody.innerHTML = '<p>No expense data found.</p>';
                    return;
                }
                var expense = Array.isArray(data.payload) ? data.payload[0] : data.payload;
                if (!expense) {
                    modalBody.innerHTML = '<p>No expense found for this visit.</p>';
                    return;
                }

                var otherExpenses = Array.isArray(expense.otherExpenses) ? expense.otherExpenses.map(function (oe) {
                    var oeCopy = Object.assign({}, oe);
                    // FIX: Do NOT delete oeCopy.id here. This ID is crucial for viewOtherExpenseBillFile.
                    // delete oeCopy.id; // COMMENTED OUT THIS LINE
                    return oeCopy;
                }) : [];
                expense.otherExpenses = otherExpenses;

                // Fetch employee names for createdBy and paymentDoneBy
                const [createdByName, paymentDoneByName] = await Promise.all([
                    fetchEmployeeName(expense.createdBy),
                    fetchEmployeeName(expense.paymentDoneBy)
                ]);

                var html = '<div class="card mb-2"><div class="card-body p-2">';
                html += '<table class="table table-sm table-borderless mb-2">';

                // --- Expense Status at the very top ---
                if (expense.expenseStatus) {
                    html += '<tr><td class="fw-bold" style="width:180px;">Expense Status</td><td><span class="badge badge-gradient-primary fs-6">' + escapeHtml(expense.expenseStatus) + '</span></td></tr>';
                }
                // --- End of Expense Status at top ---

                var insertedTravelFileRow = false;

          // Keys to explicitly skip from the main expense display table
          const skipKeys = ['id', 'reference', 'referenceNumber', 'otherExpenses', 'paymentDoneBy', 'paymentDoneAt', 'expenseStatus', 'travelExpenseBillFileName', 'travelExpenseBillFilePath', 'travelExpenseBillFileType', 'travelExpenseBillFileData', 'journeyType'];

                Object.keys(expense).forEach(function (key) {
                    if (skipKeys.includes(key)) return; // Skip keys explicitly listed

                    let value = expense[key];

                    if (key === 'createdBy') {
                        value = createdByName || value; // Use fetched name or original ID
                    }

            // Handle specific display cases
            if (key === 'totalExpense' || key === 'travelExpense' || key === 'totalDistanceKm') {
              html += '<tr><td class="fw-bold" style="width:180px;">' + formatKey(key) + '</td><td><span class="badge bg-success fs-6">' +
                (value == null ? '0' : Number(value).toFixed(2)) + // Ensure 0 for null/undefined numeric values
                '</span></td></tr>';
            } else if (key === 'createdAt') {
              html += '<tr><td class="fw-bold" style="width:180px;">' + formatKey(key) + '</td><td>' + (value == null ? '' : formatDateOnly(value)) + '</td></tr>';
            } else {
              html += '<tr><td class="fw-bold" style="width:180px;">' + formatKey(key) + '</td><td>' + (value == null ? '' : escapeHtml(value)) + '</td></tr>';
            }
                });
          // Helper for dd-mm-yyyy format
          function formatDateOnly(isoString) {
            if (!isoString) return '';
            var d = new Date(isoString);
            if (isNaN(d)) return isoString;
            var day = ('0' + d.getDate()).slice(-2);
            var month = ('0' + (d.getMonth() + 1)).slice(-2);
            var year = d.getFullYear();
            return day + '-' + month + '-' + year;
          }

                // Add Travel Expense Bill button if fileName exists and id is available
                if (expense.travelExpenseBillFileName && expense.id) {
                    html += '<tr><td class="fw-bold">Travel Expense Bill</td><td>' +
                        '<button class="btn btn-sm btn-outline-primary" onclick="viewExpenseBillFile(' + expense.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                        '</td></tr>';
                    insertedTravelFileRow = true;
                }
                
                html += '</table>';
                html += '</div></div>';

                // Other Expenses Card
                html += '<div class="card mt-2"><div class="card-body p-2">';
                html += '<h6 class="mb-3 text-primary"><i class="fas fa-receipt"></i> Other Expenses</h6>';
                if (otherExpenses.length === 0) {
                    html += '<div class="text-muted">No other expenses.</div>';
                } else {
                    otherExpenses.forEach(function (oe, idx) {
                        html += '<div class="mb-2 border rounded p-2">';
                        html += '<div class="mb-1 fw-bold text-secondary">Other Expense #' + (idx + 1) + '</div>';
                        html += '<table class="table table-sm table-borderless mb-0">';
                        // Keys to skip from other expense display, but ensure 'id' is available for the button
                        const otherExpenseSkipKeys = ['id', 'reference', 'referenceNumber', 'otherExpenseBillFileName', 'otherExpenseBillFilePath', 'otherExpenseBillFileType', 'otherExpenseBillFileData'];

                        Object.keys(oe).forEach(function (oekey) {
                            if (otherExpenseSkipKeys.includes(oekey)) return;

                            html += '<tr><td class="fw-bold" style="width:150px;">' + formatKey(oekey) + '</td><td>' + (oe[oekey] == null ? '' : escapeHtml(oe[oekey])) + '</td></tr>';
                        });

                        // Add Other Expense Bill button if fileName exists and id is available
                        if (oe.otherExpenseBillFileName && oe.id) {
                            html += '<tr><td class="fw-bold" style="width:150px;">Other Expense Bill</td><td>' +
                                '<button class="btn btn-sm btn-outline-primary" onclick="viewOtherExpenseBillFile(' + oe.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                                '</td></tr>';
                        }
                        html += '</table></div>';
                    });
                }
                html += '</div></div>';

                // Expense Completion Details Card
                html += '<div class="card mt-2"><div class="card-body p-2">';
                html += '<h6 class="mb-3 text-primary"><i class="fas fa-info-circle"></i> Expense Completion Details</h6>';
                html += '<table class="table table-sm table-borderless mb-0">';
                html += '<tr><td class="fw-bold">Expense Completed By</td><td>' + (paymentDoneByName ? escapeHtml(paymentDoneByName) : '') + '</td></tr>';
                html += '<tr><td class="fw-bold">Expense Completed At</td><td>' + (expense.paymentDoneAt == null ? '' : formatDate(expense.paymentDoneAt)) + '</td></tr>';
                html += '</table>';
                html += '</div></div>';

                modalBody.innerHTML = html;

            })
            .catch(function (error) {
                modalBody.innerHTML = '<p>Error loading expense data.</p>';
                console.error("Error fetching expense:", error);
            });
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
          } else if (fileType === 'application/octet-stream' || !fileType) { // Fallback for generic binary or unknown types
            var ext = (fileName.split('.').pop() || '').toLowerCase();
            if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)) {
              modalBody.innerHTML = '<img src="data:image/' + ext + ';base64,' + fileData + '" class="img-fluid" alt="Travel Expense Bill" />';
            } else if (ext === 'pdf') {
              modalBody.innerHTML = '<iframe src="data:application/pdf;base64,' + fileData + '" width="100%" height="500px"></iframe>';
            } else {
              modalBody.innerHTML = '<p>File type not directly displayable. <a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-sm btn-success">Download File</a></p>';
            }
          } else {
            // For other known file types not directly displayable (e.g., Word, Excel)
            modalBody.innerHTML = '<p>File type not directly displayable. <a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-sm btn-success">Download File</a></p>';
          }
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file.</p>';
          console.error("Error fetching travel expense file:", error);
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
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
              modalBody.innerHTML = '<p>File type not directly displayable. <a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-sm btn-success">Download File</a></p>';
            }
          } else {
              modalBody.innerHTML = '<p>File type not directly displayable. <a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-sm btn-success">Download File</a></p>';
          }
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file.</p>';
          console.error("Error fetching other expense file:", error);
          modalBody.innerHTML += '<div class="mt-3 text-center">' + // Ensure button is added even on error
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        });
    }

    function restoreExpenseModalContent() {
        var modalBody = document.getElementById('expenseModalBody');
        if (window._expenseModalPrevContent) {
            modalBody.innerHTML = window._expenseModalPrevContent;
            window._expenseModalPrevContent = null; // Clear the stored content after restoring
        } else {
            // Fallback: If for some reason _expenseModalPrevContent is empty,
            // perhaps reload the expense details using the tourVisitId if available
            // For now, just a message or close.
            modalBody.innerHTML = '<p>Previous expense details could not be restored.</p>';
            // You might consider closing the modal if restoration isn't possible
            // or re-fetching the expense details if you stored tourVisitId globally.
        }
    }
  </script>
</body>

</html>