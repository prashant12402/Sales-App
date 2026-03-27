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
/* Custom Scrollbars */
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

/* Container padding */
.container {
	padding-top: 20px;
	padding-bottom: 20px;
}
.badge-gradient-primary {
    background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
    color: white !important;
    padding: 0.3em 0.6em;
    border-radius: 0.25rem;
    font-weight: 600;
}

/* Table Header Gradient & Text */
thead.bg-info-gradient {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: white !important;
	font-size: 1.05rem;
	font-weight: 600;
	letter-spacing: 0.5px;
}

/* Table styling for professional look */
#dailyVisitsTable {
	border-radius: 12px;
	overflow: hidden;
	box-shadow: 0 2px 16px rgba(10, 90, 151, 0.07), 0 1.5px 6px
		rgba(72, 171, 247, 0.09);
	background: #fff;
	font-size: 0.92rem; /* Reduced font size for compact look */
}

#dailyVisitsTable th, #dailyVisitsTable td {
	vertical-align: middle;
	border-bottom: 1px solid #e9ecef;
	padding: 0.18rem 0.55rem;
	/* Reduced vertical padding for less row height */
	font-size: 0.92rem;
}

#dailyVisitsTable tbody tr:nth-child(even) {
	background-color: #f8fafcf7;
}

#dailyVisitsTable tbody tr:nth-child(odd) {
	background-color: #fbf8f8;
}

#dailyVisitsTable tbody tr:hover {
	background-color: #f3f3f3;
	transition: background 0.2s;
}

/* Right align for number columns */
#dailyVisitsTable th.num-col, #dailyVisitsTable td.num-col {
	text-align: right !important;
}

/* Left align for string columns */
#dailyVisitsTable th.str-col, #dailyVisitsTable td.str-col {
	text-align: left !important;
}

/* DataTables controls area styling */
.dataTables_wrapper .dataTables_length,
.dataTables_wrapper .dataTables_filter {
    display: none; /* This will hide "Show X entries" and "Search:" */
}


/* DataTables Button styling */
.dt-buttons .btn {
	margin-right: 5px;
	border-radius: 4px;
}

/* Modal image styling */
#imageModalBody img {
	max-width: 100%;
	border-radius: 5px;
	box-shadow: 0 0 8px rgba(0, 0, 0, 0.1);
}

/* Button icon spacing */
.btn i.fas {
	margin-right: 5px;
}

/* Loader overlay styles */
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

/* DataTables search bar positioning */

/* Table row colors to match employeeMaster.jsp */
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

/* Button improvements to match test2.jsp */
.btn-action {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff !important;
	border: none;
	border-radius: 4px;
	box-shadow: 0 2px 6px rgba(10, 90, 151, 0.08);
	font-weight: 500;
	padding: 0.28rem 0.6rem;
	font-size: 0.92rem; /* Smaller button text */
	transition: background 0.2s, box-shadow 0.2s;
	position: relative;
	overflow: hidden;
}

.btn-action:hover, .btn-action:focus {
	background: linear-gradient(-45deg, #48abf7, #0a5a97) !important;
	color: #fff !important;
	box-shadow: 0 4px 12px rgba(10, 90, 151, 0.13);
}
/* Selfie button: blue gradient */
.btn-selfie {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff !important;
}

.btn-selfie:hover, .btn-selfie:focus {
	background: linear-gradient(-45deg, #48abf7, #0a5a97) !important;
	color: #fff !important;
}
/* Visit file button: green gradient */
.btn-visitfile {
	background: linear-gradient(-45deg, #1e7e34, #51d88a) !important;
	color: #fff !important;
}

.btn-visitfile:hover, .btn-visitfile:focus {
	background: linear-gradient(-45deg, #51d88a, #1e7e34) !important;
	color: #fff !important;
}
/* Verify button: purple gradient */
.btn-verify {
	background: linear-gradient(-45deg, #6f42c1, #a787ed) !important;
	/* A shade of purple */
	color: #fff !important;
}

.btn-verify:hover, .btn-verify:focus {
	background: linear-gradient(-45deg, #a787ed, #6f42c1) !important;
	color: #fff !important;
}

/* Tooltip-like label for button hover */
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

/* Overlay for modal focus */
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
					<h4 class="card-title mb-0">Visit Status</h4>
				</div>
				<div class="card-body">
					<div class="mb-3 d-flex justify-content-end align-items-center">
						<label for="statusFilter" class="form-label me-2 mb-0">Filter
							by Status:</label> <select class="form-select w-auto" id="statusFilter">
							<option value="" selected>All</option>
							<option value="Pending">Pending</option>
							<option value="Approved">Approved</option>
							<option value="Rejected">Rejected</option>
							<option value="Completed">Completed</option>
						</select>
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
                                    <th class="str-col">Journey Type</th>
                                    <th class="str-col">Status</th>
                                    <th class="str-col">View Selfie</th>
                                    <th class="str-col">Visit File</th>
                                    <th class="str-col">Verify</th>
                                    <th class="str-col">View Expense</th>
								</tr>
							</thead>

							<tbody id="visitsTableBody">
							</tbody>
						</table>
					</div>
					<div id="paginationControls" class="d-flex justify-content-end align-items-center mt-2"></div>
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
			</div>
		</div>
	</div>

	<div class="modal fade" id="verifyStatusModal" tabindex="-1"
		aria-labelledby="verifyStatusModalLabel" aria-hidden="true">
		<div class="modal-dialog">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title" id="verifyStatusModalLabel">Verify
						Visit Status</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close"></button>
				</div>
				<div class="modal-body">
					<form id="verifyStatusForm">
						<input type="hidden" id="verifyTourVisitId">
						<div class="mb-3">
							<label for="statusSelect" class="form-label">Status</label> <select
								class="form-select" id="statusSelect">
								<option value="Approved" selected>Approve</option>
								<option value="Rejected">Reject</option>
							</select>

						</div>
						<div class="mb-3" id="remarkField" style="display: none;">
							<label for="remarkInput" class="form-label">Remark</label>
							<textarea class="form-control" id="remarkInput" rows="3"></textarea>
						</div>
					</form>
				</div>
				<div class="modal-footer">
					<button type="button" class="btn btn-secondary"
						data-bs-dismiss="modal">Cancel</button>
					<button type="button" class="btn btn-primary"
						id="submitVerifyStatus">Save Changes</button>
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
    let currentPage = 0; // Updated to 0-based
    let pageSize = 10; // Default page size
    let totalPages = 1;

    document.addEventListener('DOMContentLoaded', function () {
        loadDailyVisits('All', currentPage, pageSize);

        document.getElementById('statusFilter').addEventListener('change', function() {
            currentPage = 0; // Reset to first page (0) on filter change
            loadDailyVisits(this.value, currentPage, pageSize);
        });

        // Event listener for status select to toggle remark field
        document.getElementById('statusSelect').addEventListener('change', function() {
            const remarkField = document.getElementById('remarkField');
            if (this.value === 'Rejected') {
                remarkField.style.display = 'block';
            } else {
                remarkField.style.display = 'none';
                document.getElementById('remarkInput').value = ''; // Clear remark if hidden
            }
        });

        // Event listener for "Save Changes" button in the verify status modal (for Visit Status)  
        document.getElementById('submitVerifyStatus').addEventListener('click', function() {
            const tourVisitId = document.getElementById('verifyTourVisitId').value;
            const status = document.getElementById('statusSelect').value;
            const remark = document.getElementById('remarkInput').value;

            // Basic validation
            if (status === 'Rejected' && remark.trim() === '') {
                Swal.fire('Warning', 'Remark is required when status is Rejected.', 'warning');
                return;
            }

            updateDailyVisitStatus(tourVisitId, status, remark);
        });
    });

    function showLoader() {
        document.getElementById('loaderOverlay').style.display = 'flex';
    }

    function hideLoader() {
        document.getElementById('loaderOverlay').style.display = 'none';
    }

    function loadDailyVisits(statusFilter, page = 0, size = 10) { // Updated default page to 0
        showLoader();

        let apiUrl = 'getAllDailyVisits?page=' + page + '&size=' + size;
        if (statusFilter && statusFilter !== 'All') {
            apiUrl += '&status=' + encodeURIComponent(statusFilter);
        }

        fetch(apiUrl)
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.statusCode !== 200 || !data.payload || !Array.isArray(data.payload.visits)) {
                    Swal.fire('Error', 'Failed to fetch visits', 'error');
                    return;
                }

                let visits = data.payload.visits;
                // If backend doesn't strictly filter, filter here
                if (statusFilter && statusFilter !== 'All') {
                    visits = visits.filter(v => v.status === statusFilter);
                }

                // Pagination info from backend
                totalPages = data.payload.totalPages || 1;
                currentPage = data.payload.currentPage || page;

                if (dailyVisitsDataTable) {
                    dailyVisitsDataTable.destroy();
                }

                const tbody = document.getElementById('visitsTableBody');
                tbody.innerHTML = '';

                visits.forEach((visit, index) => {
                    const products = Array.isArray(visit.productsDiscussed)
                        ? visit.productsDiscussed.map(escapeHtml).join(', ')
                        : '';

                    let verifyButtonHtml = '';
                    if (visit.status === 'Pending') {
                        verifyButtonHtml =
                            '<button class="btn btn-sm btn-action btn-verify" style="display:flex; justify-content:center; align-items:center;" onclick="openVerifyStatusModal(\'' + escapeHtml(visit.tourVisitId || '') + '\')">' +
                            '<i class="fas fa-check-circle"></i> <span class="btn-label">Verify</span>' +
                            '</button>';
                    } else if (visit.status === 'Rejected') {
                        verifyButtonHtml =
                            '<button class="btn btn-sm btn-danger" style="display:flex; justify-content:center; align-items:center;" disabled>' +
                            '<i class="fas fa-times"></i>' +
                            '</button>';
                    } else {
                        verifyButtonHtml =
                            '<button class="btn btn-sm btn-success" style="display:flex; justify-content:center; align-items:center;" disabled>' +
                            '<i class="fas fa-check"></i>' +
                            '</button>';
                    }
                    
                    const row = document.createElement('tr');
                    row.innerHTML =
                      '<td class="num-col">' + (index + 1 + (currentPage * pageSize)) + '</td>' + // Corrected Sr. No. calculation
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
                      '<td class="str-col">' + (visit.closingLocation ? escapeHtml(visit.closingLocation) : 'NA') + '</td>' +
                      '<td class="num-col">' + (visit.closingDistance ? escapeHtml(visit.closingDistance) : 'NA') + '</td>' +
                      '<td class="num-col">' + (visit.totalDistance ? escapeHtml(visit.totalDistance) : 'NA') + '</td>' +
                      '<td class="num-col">' + (visit.onwardRouteCost == 0.0 ? 'NA' : escapeHtml(visit.onwardRouteCost)) + '</td>' +
                      '<td class="num-col">' + (visit.returnRouteCost == 0.0 ? 'NA' : escapeHtml(visit.returnRouteCost)) + '</td>' +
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
                      '<td class="str-col">' + verifyButtonHtml + '</td>' +
                      '<td class="str-col">' +
                      '<button class="btn btn-sm btn-action btn-warning" onclick="showExpense(\'' + escapeHtml(visit.tourVisitId || '') + '\')">' +
                      '<i class="fas fa-rupee-sign"></i> <span class="btn-label">View Expense</span>' +
                      '</button>' +
                      '</td>';

                    tbody.appendChild(row);
                });

                dailyVisitsDataTable = $('#dailyVisitsTable').DataTable({
                    scrollX: false,
                    columnDefs: [{ targets: 0, visible: true }],
                    destroy: true,
                    lengthChange: false,
                    searching: false,
                    paging: false // Disable DataTables paging, use custom
                });

                renderPaginationControls();
                hideLoader();
            })
            .catch(err => {
                hideLoader();
                console.error('Fetch error:', err);
                Swal.fire('Error', `Unable to fetch daily visits: ${err.message}`, 'error');
            });
    }

    function renderPaginationControls() {
        var container = document.getElementById('paginationControls');
        container.innerHTML = '';

        if (totalPages <= 1) return;

        var html = '<nav><ul class="pagination pagination-sm mb-0">';

        // Previous button
        html += '<li class="page-item' + (currentPage === 0 ? ' disabled' : '') + '">';
        html += '<a class="page-link" href="#" onclick="gotoPage(' + (currentPage - 1) + ');return false;">Previous</a></li>';

        var maxPagesToShow = 5;
        var start = Math.max(0, currentPage - Math.floor(maxPagesToShow / 2));
        var end = start + maxPagesToShow - 1;

        if (end >= totalPages) {
            end = totalPages - 1;
            start = Math.max(0, end - maxPagesToShow + 1);
        }

        if (start > 0) {
            html += '<li class="page-item"><a class="page-link" href="#" onclick="gotoPage(0);return false;">1</a></li>';
            if (start > 1) {
                html += '<li class="page-item disabled"><span class="page-link">...</span></li>';
            }
        }

        for (var i = start; i <= end; i++) {
            html += '<li class="page-item' + (i === currentPage ? ' active' : '') + '">';
            html += '<a class="page-link" href="#" onclick="gotoPage(' + i + ');return false;">' + (i + 1) + '</a></li>';
        }

        if (end < totalPages - 1) {
            if (end < totalPages - 2) {
                html += '<li class="page-item disabled"><span class="page-link">...</span></li>';
            }
            html += '<li class="page-item"><a class="page-link" href="#" onclick="gotoPage(' + (totalPages - 1) + ');return false;">' + totalPages + '</a></li>';
        }

        // Next button
        html += '<li class="page-item' + (currentPage === totalPages - 1 ? ' disabled' : '') + '">';
        html += '<a class="page-link" href="#" onclick="gotoPage(' + (currentPage + 1) + ');return false;">Next</a></li>';

        html += '</ul></nav>';

        container.innerHTML = html;
    }


    window.gotoPage = function(page) {
        if (page < 0 || page >= totalPages || page === currentPage) return;
        const statusFilter = document.getElementById('statusFilter').value;
        loadDailyVisits(statusFilter, page, pageSize);
    };

    function formatDateTime(iso) {
      if (!iso) return '';
      var date = new Date(iso);
      var day = ('0' + date.getDate()).slice(-2);
      var month = ('0' + (date.getMonth() + 1)).slice(-2);
      var year = date.getFullYear();
      // hours and minutes are calculated but not used in the return string
      // var hours = ('0' + date.getHours()).slice(-2);
      // var minutes = ('0' + date.getMinutes()).slice(-2);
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
      fetch('visit-selfie/' + visitId) // Added full path
        .then(function (res) {
            if (!res.ok) { throw new Error(`HTTP error! status: ${res.status}`); } // Re-added error check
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

    function showExpense(tourVisitId) {
    	  var modalBody = document.getElementById('expenseModalBody');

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
    	    const year = String(date.getFullYear()).slice(-2); // Get last two digits of year

    	    return day + '-' + month + '-' + year;
    	  }

          // Use the getExpenseForAdminOrManager API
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

    	      // The payload is an array, get the first item as the main expense object
    	      var expense = Array.isArray(data.payload) ? data.payload[0] : data.payload;
    	      if (!expense) {
    	        modalBody.innerHTML = '<p>No expense found for this visit.</p>';
    	        return;
    	      }

    	      let currentExpenseStatus = expense.expenseStatus;
    	      console.log('Expense Status for TourVisitId ' + tourVisitId + ':', currentExpenseStatus);

    	      // Remove unnecessary data for display
    	      delete expense.travelExpenseBillFileData;
    	      delete expense.travelExpenseBillFilePath;
    	      delete expense.travelExpenseBillFileType;

    	      var otherExpenses = Array.isArray(expense.otherExpenses) ? expense.otherExpenses.map(function (oe) {
    	        var oeCopy = Object.assign({}, oe);
    	        delete oeCopy.travelExpenseBillFileName; // These are from parent expense, not otherExpense
    	        delete oeCopy.travelExpenseBillFilePath;
    	        delete oeCopy.travelExpenseBillFileType;
    	        delete oeCopy.travelExpenseBillFileData;
    	        delete oeCopy.referenceNumber;
    	        delete oeCopy.otherExpenseBillFileData;
    	        delete oeCopy.otherExpenseBillFilePath;
    	        delete oeCopy.otherExpenseBillFileType;
    	        delete oeCopy.id; // It's better to keep oe.id for the button logic, but remove from direct display
    	        return oeCopy;
    	      }) : [];
              // Do NOT reassign expense.otherExpenses here if you want to use oe.id in the loop below
              // expense.otherExpenses = otherExpenses; // This line was problematic if oe.id was removed above.

    	      var html = '<div class="card mb-2"><div class="card-body p-2">';
    	      html += '<table class="table table-sm table-borderless mb-2">';
    	      var insertedTravelFileRow = false;

              // Display Expense Status first
               if (expense.expenseStatus) {
                    // Changed class to badge-gradient-primary
                    html += '<tr><td class="fw-bold" style="width:180px;">Expense Status</td><td><span class="badge badge-gradient-primary fs-6">' + escapeHtml(expense.expenseStatus) + '</span></td></tr>';
                }


              Object.keys(expense).forEach(function (key) {
                if (
                  key === 'id' ||
                  key === 'reference' ||
                  key === 'referenceNumber' ||
                  key === 'otherExpenses' ||
                  key === 'expenseStatus' || // Already displayed above, so exclude here
                  key === 'paymentDoneBy' ||
                  key.toLowerCase() === 'createdby' ||
                  key.toLowerCase() === 'paymentdoneat' ||
                  key === 'journeyType' // Remove journeyType from expense card
                ) return;

    	        const label = formatKeyName(key);
    	        let valueToDisplay = expense[key];

    	        // Format date fields
    	        if (
    	          key.toLowerCase().includes('date') ||
    	          key.toLowerCase().includes('createdat')
    	        ) {
    	          valueToDisplay = formatDateToDDMMYY(valueToDisplay);
    	        }

    	        if (key === 'location') {
    	          html += '<tr><td class="fw-bold" style="width:180px;">' + label + '</td><td>' + (valueToDisplay == null ? '' : escapeHtml(valueToDisplay)) + '</td></tr>';
    	          if (expense.travelExpenseBillFileName && expense.id) {
    	            html += '<tr><td class="fw-bold">Travel Expense Bill</td><td>' +
    	              '<button class="btn btn-sm btn-outline-primary" onclick="viewExpenseBillFile(' + expense.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
    	              '</td></tr>';
    	            insertedTravelFileRow = true;
    	          }
    	        } else if (key === 'travelExpenseBillFileName') {
    	          // skip
    	        } else if (key === 'totalExpense' || key === 'travelExpense' || key === 'totalDistanceKm') {
    	          html += '<tr><td class="fw-bold">' + label + '</td><td><span class="badge bg-success fs-6">' +
    	            (valueToDisplay == null ? '' : Number(valueToDisplay).toFixed(2)) +
    	            '</span></td></tr>';
    	        } else {
    	          html += '<tr><td class="fw-bold">' + label + '</td><td>' + (valueToDisplay == null ? '' : escapeHtml(valueToDisplay)) + '</td></tr>';
    	        }
    	      });

    	      if (!insertedTravelFileRow && expense.travelExpenseBillFileName && expense.id) {
    	        html += '<tr><td class="fw-bold">Bill File</td><td>' +
    	          '<button class="btn btn-sm btn-outline-primary" onclick="viewExpenseBillFile(' + expense.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
    	          '</td></tr>';
    	      }

    	      html += '</table>';
    	      html += '</div></div>';

    	      // Other Expenses Section - Use the original 'data.payload' for otherExpenses
    	      html += '<div class="card"><div class="card-body p-2">';
    	      html += '<h6 class="mb-3 text-primary"><i class="fas fa-receipt"></i> Other Expenses</h6>';
    	      if (!Array.isArray(data.payload[0].otherExpenses) || data.payload[0].otherExpenses.length === 0) { // Check original otherExpenses
    	        html += '<div class="text-muted">No other expenses.</div>';
    	      } else {
    	        data.payload[0].otherExpenses.forEach(function (oe, idx) { // Loop over original otherExpenses to get oe.id
    	          html += '<div class="mb-2 border rounded p-2">';
    	          html += '<div class="mb-1 fw-bold text-secondary">Other Expense #' + (idx + 1) + '</div>';
    	          html += '<table class="table table-sm table-borderless mb-0">';
    	          Object.keys(oe).forEach(function (oekey) {
    	            const label = formatKeyName(oekey);
    	            let oeValue = oe[oekey];

    	            // Format date fields
    	            if (
    	              oekey.toLowerCase().includes('date') ||
    	              oekey.toLowerCase().includes('createdat')
    	            ) {
    	              oeValue = formatDateToDDMMYY(oeValue);
    	            }

                    // --- FIX FOR UNDEFINED ID ---
    	            if (oekey === 'otherExpenseBillFileName' && oe[oekey]) {
                        if (oe.id != null && !isNaN(oe.id)) { // Ensure ID exists and is a number
                            html += '<tr><td class="fw-bold" style="width:150px;">Other Expense Bill</td><td>' +
                                '<button class="btn btn-sm btn-outline-primary" onclick="viewOtherExpenseBillFile(' + oe.id + ')"><i class="fas fa-file-invoice"></i> View Bill</button>' +
                                '</td></tr>';
                        } else {
                            html += '<tr><td class="fw-bold" style="width:150px;">Other Expense Bill</td><td>File not available (ID missing).</td></tr>';
                        }
    	            }
                    // --- END FIX ---
                    else if (
    	              oekey !== 'id' && // Do not display id as a regular field
    	              oekey !== 'reference' &&
    	              oekey !== 'referenceNumber' &&
    	              oekey !== 'otherExpenseBillFileName' &&
                          oekey !== 'otherExpenseBillFileData' && // Exclude actual file data
                          oekey !== 'otherExpenseBillFilePath' && // Exclude actual file path
                          oekey !== 'otherExpenseBillFileType' // Exclude actual file type
    	            ) {
    	              html += '<tr><td class="fw-bold" style="width:150px;">' + label + '</td><td>' + (oeValue == null ? '' : escapeHtml(oeValue)) + '</td></tr>';
    	            }
    	          });
    	          html += '</table></div>';
    	        });
    	      }
    	      html += '</div></div>';

    	      modalBody.innerHTML = html;
    	    })
    	    .catch(function (error) {
    	      modalBody.innerHTML = '<p>Error loading expense data: ' + error.message + '</p>';
    	      console.error("Error fetching expense:", error);
    	    });

    	  new bootstrap.Modal(document.getElementById('expenseModal')).show();
    	}


    // Show travel expense bill file
    function viewExpenseBillFile(expenseId) {
      var modalBody = document.getElementById('expenseModalBody');
      // Store previous content
      window._expenseModalPrevContent = modalBody.innerHTML;
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
      fetch('expensesTravelFile/' + encodeURIComponent(expenseId)) // Full path to your Spring API
        .then(function (res) {
          if (!res.ok) { // Re-added error check
            throw new Error(`HTTP error! status: ${res.status}`);
          }
          return res.json();
        })
        .then(function (data) {
          var fileType = data?.payload?.fileType;
          var fileData = data?.payload?.fileData || data?.payload?.fileContent;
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
              modalBody.innerHTML = '<a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-success">Download File</a>';
            }
          } else {
            modalBody.innerHTML = '<a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-success">Download File</a>';
          }
          // Add a back button
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file: ' + error.message + '</p>' + // Display specific error
                                '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>'; // Still allow going back
          console.error("Error fetching travel expense file:", error);
        });
        // No need to show modal here, it's already open
    }

    // Show other expense bill file
    function viewOtherExpenseBillFile(otherExpenseId) {
      var modalBody = document.getElementById('expenseModalBody');
      // Store previous content
      window._expenseModalPrevContent = modalBody.innerHTML;
      modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
      fetch('OtherExpensesFile/' + encodeURIComponent(otherExpenseId)) // Full path to your Spring API
        .then(function (res) {
          if (!res.ok) { // Re-added error check
            throw new Error(`HTTP error! status: ${res.status}`);
          }
          return res.json();
        })
        .then(function (data) {
          var fileType = data?.payload?.fileType;
          var fileData = data?.payload?.fileData || data?.payload?.fileContent;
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
              modalBody.innerHTML = '<a download="' + fileName + '" href="data:application/octet-stream;base64,' + fileData + '" class="btn btn-success">Download File</a>';
            }
          } else {
            modalBody.innerHTML = '<a download="' + fileName + '" href="data:' + fileType + ';base64,' + fileData + '" class="btn btn-success">Download File</a>';
          }
          // Add a back button
          modalBody.innerHTML += '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>';
        })
        .catch(function (error) {
          modalBody.innerHTML = '<p>Error loading file: ' + error.message + '</p>' + // Display specific error
                                '<div class="mt-3 text-center">' +
                                '<button class="btn btn-secondary" onclick="restoreExpenseModalContent()">Back to Expense Details</button>' +
                                '</div>'; // Still allow going back
          console.error("Error fetching other expense file:", error);
        });
        // No need to show modal here, it's already open
    }

    // Function to restore expense modal content after viewing a bill
    function restoreExpenseModalContent() {
        if (window._expenseModalPrevContent) {
            document.getElementById('expenseModalBody').innerHTML = window._expenseModalPrevContent;
            window._expenseModalPrevContent = null; // Clear the stored content after restoring
        }
    }


    // New functions for Verify Visit Status
    function openVerifyStatusModal(tourVisitId) {
        document.getElementById('verifyTourVisitId').value = tourVisitId;
        // Reset modal state
        document.getElementById('statusSelect').value = 'Approved'; // Default to Approved
        document.getElementById('remarkField').style.display = 'none';
        document.getElementById('remarkInput').value = '';

        new bootstrap.Modal(document.getElementById('verifyStatusModal')).show();
    }

    function updateDailyVisitStatus(tourVisitId, status, remark) {
        showLoader(); // Show loader

        // Note: Your backend uses @RequestParam for POST, so sending as query parameters is acceptable
        // Using standard string concatenation for URL to avoid any EL parsing issues.
        var url = 'updateDailyVisitStatusByTourVisitId?tourVisitId=' + encodeURIComponent(tourVisitId) + '&status=' + encodeURIComponent(status) + '&rejectedRemark=' + encodeURIComponent(remark);

        fetch(url, {
            method: 'POST', // As per your API, it's a POST request
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded' // Expected by @RequestParam for POST
            }
        })
        .then(response => {
             if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            hideLoader(); // Hide loader
            if (data.statusCode === 200) {
                Swal.fire('Success', 'Visit status updated successfully!', 'success')
                    .then(() => {
                        // After successful update, reload data for the *current* filter
                        const currentStatusFilter = document.getElementById('statusFilter').value;
                        loadDailyVisits(currentStatusFilter, currentPage); // Pass the current page
                        // Close the modal
                        const modalElement = document.getElementById('verifyStatusModal');
                        const modalInstance = bootstrap.Modal.getInstance(modalElement);
                        if (modalInstance) {
                            modalInstance.hide();
                        }
                    });
            } else {
                Swal.fire('Error', data.message || 'Failed to update visit status.', 'error');
            }
        })
        .catch(error => {
            hideLoader(); // Hide loader
            console.error('Error updating visit status:', error);
            Swal.fire('Error', 'An error occurred while updating visit status.', 'error');
        })
        .finally(() => {
            // Ensure the modal is closed on error as well
            const modalElement = document.getElementById('verifyStatusModal');
            const modalInstance = bootstrap.Modal.getInstance(modalElement);
            if (modalInstance) {
                modalInstance.hide();
            }
        });
    }
    
    function showVisitFile(visitId) {
        var modalBody = document.getElementById('visitFileModalBody');
        modalBody.innerHTML = '<div style="text-align:center"><div class="spinner-border text-info" role="status"></div><br/>Loading file...</div>';
        fetch('visit-file/' + visitId) // Added full path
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
            modalBody.innerHTML = '<p>Error loading file: ' + error.message + '</p>'; // Display specific error
            console.error("Error fetching visit file:", error);
          });

        new bootstrap.Modal(document.getElementById('visitFileModal')).show();
      }
  </script>
</body>

</html>