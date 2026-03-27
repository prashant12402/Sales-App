<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Tour Visit Cards</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<style>
/* Card border color by status */
.tour-card-border-pending {
	border-left: 6px solid #ffc107 !important;
}

.tour-card-border-approved {
	border-left: 6px solid #198754 !important;
}

.tour-card-border-rejected {
	border-left: 6px solid #dc3545 !important;
}

.tour-card-hover {
	transition: box-shadow 0.2s;
}

.tour-card-hover:hover {
	box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, .15) !important;
}
/* Responsive: stack details on xs, side-by-side on md+ */
.tour-details-flex {
	display: flex;
	gap: 1.5rem;
	flex-wrap: wrap;
}

.tour-details-flex>div {
	flex: 1 1 0;
	min-width: 0;
}

@media ( max-width : 575.98px) {
	.tour-details-flex {
		display: block;
		gap: 0;
	}
	.tour-details-flex>div {
		width: 100%;
		min-width: 0;
		margin-bottom: 0.5rem;
	}
}
/* Custom gradient for filter card header */
.filter-header-gradient {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff !important;
}
</style>
</head>
<body class="bg-light min-vh-100 py-4">

	<div class="container-fluid">
		<div class="card mb-4">
			<div
				class="card-header d-flex align-items-center justify-content-between filter-header-gradient">
				<h5 class="mb-0">Filters</h5>
			</div>
			<div class="card-body">
				<div class="row g-3">
					<div class="col-md-4">
						<label for="statusFilter" class="form-label">Filter by
							Status</label> <select id="statusFilter" class="form-select"
							onchange="filterTourPlans()">
							<option value="">Select Status</option>
							<option value="Pending">Pending</option>
							<option value="Approved">Approved</option>
							<option value="Rejected">Rejected</option>
							<option value="On Hold">On Hold</option>
							<option value="Partial Completed">Partial Completed</option>
							<option value="Completed">Completed</option> 
						</select>
					</div>
					</div>
			</div>
		</div>

		<div class="card">
			<div
				class="card-header d-flex align-items-center justify-content-between">
				<h5 class="mb-0">Tour Plans</h5>
			</div>
			<div class="card-body p-3">
				<div class="row" id="tourPlansContainer">
					</div>
			</div>
		</div>
	</div>

	<div class="modal fade" id="approvalModal" tabindex="-1"
		aria-labelledby="approvalModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-dialog-centered">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title" id="approvalModalLabel">Update Tour
						Plan Status</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close" onclick="closeModal()"></button>
				</div>
				<div class="modal-body">
					<input type="hidden" id="modalRefNo" />
					<div class="mb-3">
						<label class="form-label">Status</label> <select id="statusSelect"
							class="form-select mb-2">
							<option value="Approved">Approved</option>
							<option value="Rejected">Rejected</option>
						</select>
					</div>
					<div class="mb-3">
						<label class="form-label">Remark</label>
						<textarea id="remarkInput" class="form-control" rows="3"
							placeholder="Enter remark..."></textarea>
					</div>
				</div>
				<div class="modal-footer">
					<button onclick="submitStatus()" class="btn btn-primary">Submit</button>
					<button type="button" class="btn btn-secondary"
						data-bs-dismiss="modal" onclick="closeModal()">Cancel</button>
				</div>
			</div>
		</div>
	</div>

	<div class="modal fade" id="visitApprovalModal" tabindex="-1"
		aria-labelledby="visitApprovalModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-dialog-centered">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title" id="visitApprovalModalLabel">Update
						Visit Status</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"
						aria-label="Close" onclick="closeVisitModal()"></button>
				</div>
				<div class="modal-body">
					<input type="hidden" id="modalVisitRefNo" /> <input type="hidden"
						id="modalTourVisitId" />
					<div class="mb-3">
						<label class="form-label">Status</label> <select
							id="visitStatusSelect" class="form-select mb-2">
							<option value="Approved">Approved</option>
							<option value="Rejected">Rejected</option>
						</select>
					</div>
					<div class="mb-3">
						<label class="form-label">Admin Remark</label>
						<textarea id="visitRemarkInput" class="form-control" rows="3"
							placeholder="Enter admin remark..."></textarea>
					</div>
				</div>
				<div class="modal-footer">
					<button onclick="submitVisitStatus()" class="btn btn-primary">Submit</button>
					<button type="button" class="btn btn-secondary"
						data-bs-dismiss="modal" onclick="closeVisitModal()">Cancel</button>
				</div>
			</div>
		</div>
	</div>


	<script>
                // Define variables for pagination state
                let currentPage = 0; // Start at the first page (0-indexed)
                const pageSize = 10; // Matches your Java default size

                async function loadTourPlans() {
                    try {
                        const status = document.getElementById('statusFilter')?.value;
                        
                        // Construct the URL with status, page, and size parameters
                        let url = './getTourPlansForAdminByStatus?page=' + currentPage + '&size=' + pageSize;
                        if (status && status !== "") {
                            url += '&status=' + encodeURIComponent(status);
                        }

                        const response = await fetch(url);
                        const result = await response.json();
                        
                        // Access the actual data list from the 'data' key within 'payload'
                        const tourPlans = result.payload.data || [];
                        const container = document.getElementById('tourPlansContainer');
                        
                        // Get pagination metadata
                        const totalPages = result.payload.totalPages;
                        
                        // Clear container only if loading the first page
                        if (currentPage === 0) {
                            container.innerHTML = '';
                        }
                        
                        // Remove existing load more button before appending new cards
                        const existingBtn = document.getElementById('loadMoreBtnContainer');
                        if (existingBtn) existingBtn.remove();
                        
                        if (tourPlans.length === 0 && currentPage === 0) {
                            container.innerHTML = `
                                <div class="col-12 text-center text-muted fs-5 my-5">
                                    🗂️ No tour plans available for this filter.
                                </div>
                            `;
                            updatePaginationControls(false); 
                            return;
                        } else if (tourPlans.length === 0 && currentPage > 0) {
                            // No more data on subsequent pages
                            updatePaginationControls(false); 
                            return;
                        }

                        tourPlans.forEach(function (plan) {
                            // Border color by status
                            let borderClass = 'tour-card-border-pending';
                            let badgeClass = 'badge bg-warning text-dark';
                            if (plan.status && plan.status.toLowerCase() === 'approved') {
                                borderClass = 'tour-card-border-approved';
                                badgeClass = 'badge bg-success';
                            } else if (plan.status && plan.status.toLowerCase() === 'rejected') {
                                borderClass = 'tour-card-border-rejected';
                                badgeClass = 'badge bg-danger';
                            }

                            // Status badge
                            var statusLabel = '<span class="' + badgeClass + '">' + plan.status + '</span>';

                            // Use plan.refNo for unique ID to avoid conflicts when appending multiple pages
                            const uniquePlanId = 'plan-' + plan.refNo; 
                            const uniqueToggleId = 'toggleVisitsBtn-' + uniquePlanId;
                            const visitsDivId = 'visits-' + uniquePlanId;


                            // Approve button only if pending
                            const showApproveBtn = (plan.status && plan.status.toLowerCase() === 'pending');
                            const buttonsHtml =
                                (showApproveBtn ? '<button class="btn btn-success btn-sm me-2" onclick="openModal(\'' + plan.refNo + '\')">Approve Plan</button>' : '') +
                                '<button class="btn btn-primary btn-sm" id="' + uniqueToggleId + '" onclick="toggleVisits(\'' + uniquePlanId + '\')">View Visits</button>';

                            // Travel and cost details
                            const travelDetailsHtml =
                                '<div class="fw-semibold text-dark mb-1">Travel Details</div>' +
                                '<div>📅 ' + plan.weekStart + ' – ' + plan.weekEnd + '</div>' +
                                '<div class="text-muted small">' + (
                                    (() => {
                                        const startDate = new Date(plan.weekStart);
                                        const endDate = new Date(plan.weekEnd);
                                        const diffDays = Math.floor((endDate - startDate) / (1000 * 60 * 60 * 24)) + 1;
                                        return '📆 ' + diffDays + ' day' + (diffDays > 1 ? 's' : '');
                                    })()
                                ) + '</div>';

                            const costBreakdownHtml =
                                '<div class="fw-semibold text-dark mb-1 mt-3 mt-md-0">Cost Breakdown</div>' +
                                '<ul class="mb-0 ps-3 small">' +
                                '<li>🚕 Travel: ' + (plan.travel ? 'Yes' : 'No') + '</li>' +
                                '<li>🛏 Hotel Stay: ' + (plan.hotelStay ? 'Yes' : 'No') + '</li>' +
                                '<li>💸 Fund Request: ' + (plan.fundRequest || '-') + '</li>' +
                                '</ul>';

                            // Responsive: single section on xs, two on md+
                            const detailsSectionHtml =
                                '<div class="mb-3 tour-details-flex">' +
                                '<div class="d-block d-md-none">' +
                                travelDetailsHtml +
                                costBreakdownHtml +
                                '</div>' +
                                '<div class="d-none d-md-block">' +
                                travelDetailsHtml +
                                '</div>' +
                                '<div class="d-none d-md-block">' +
                                costBreakdownHtml +
                                '</div>' +
                                '</div>';

                            // Card HTML with grid col
                            const cardHtml =
                                '<div class="col-12 col-md-6 mb-4" id="' + uniquePlanId + '">' + 
                                '<div class="card h-100 shadow-sm ' + borderClass + ' tour-card-hover">' +
                                '<div class="card-body">' +
                                '<div class="d-flex align-items-center mb-3">' +
                                '<div class="flex-grow-1">' +
                                '<div class="fw-bold fs-5 text-dark">' + plan.createdBy + '</div>' +
                                '<div class="small text-muted">Ref: ' + plan.refNo + '</div>' +
                                '</div>' +
                                '<div>' + statusLabel + '</div>' +
                                '</div>' +
                                detailsSectionHtml +
                                '<div class="d-flex justify-content-end gap-2 mt-2">' +
                                buttonsHtml +
                                '</div>' +
                                '<div id="' + visitsDivId + '" class="mt-4 d-none"></div>' +
                                '</div>' +
                                '</div>' +
                                '</div>';

                            container.insertAdjacentHTML('beforeend', cardHtml);
                            // Find the newly inserted card column by its ID and store the data
                            const newCardCol = document.getElementById(uniquePlanId);
                            newCardCol.querySelector('.card').visitsData = plan.visits;
                        });

                        // Update pagination controls after rendering
                        updatePaginationControls(currentPage < totalPages - 1);

                    } catch (error) {
                        console.error('Error loading tour plans:', error);
                        Swal.fire({
                            icon: 'error',
                            title: 'Error',
                            text: 'Failed to load tour plans. Please try again.',
                            confirmButtonColor: '#d33'
                        });
                        updatePaginationControls(false); 
                    }
                }

                // Helper to load the next page
                function loadNextPage() {
                    currentPage++;
                    loadTourPlans();
                }

                // Helper to reset and reload for filtering
                function filterTourPlans() {
                    currentPage = 0; // Reset to the first page when filter changes
                    loadTourPlans();
                }
                
                // Function to update Load More button visibility
                function updatePaginationControls(moreAvailable) {
                     const container = document.getElementById('tourPlansContainer');
                     // Remove existing load more button before adding a new one
                     const existingBtn = document.getElementById('loadMoreBtnContainer');
                     if (existingBtn) existingBtn.remove();
                     
                     if (moreAvailable) {
                         const loadMoreHtml = `
                             <div class="col-12 text-center my-3" id="loadMoreBtnContainer">
                                 <button class="btn btn-outline-primary" onclick="loadNextPage()">Load More Plans</button>
                             </div>
                         `;
                         container.insertAdjacentHTML('beforeend', loadMoreHtml);
                     }
                 }

                function toggleVisits(uniquePlanId) {
                    const visitsDiv = document.getElementById('visits-' + uniquePlanId);
                    const btn = document.getElementById('toggleVisitsBtn-' + uniquePlanId);
                    
                    if (!visitsDiv || !btn) return;

                    if (visitsDiv.classList.contains('d-none')) {
                        if (!visitsDiv.hasChildNodes()) {
                            // Find the plan card's data using the unique ID
                            const planCardCol = document.getElementById(uniquePlanId);
                            const planCard = planCardCol.querySelector('.card');
                            const visits = planCard.visitsData || [];

                            if (visits.length === 0) {
                                visitsDiv.innerHTML = '<p class="text-muted fst-italic">No visits available.</p>';
                            } else {
                                let visitsHtml = '';
                                visits.forEach(function (visit) {
                                    // Visit status badge
                                    let visitBadgeClass = 'badge bg-secondary'; 
                                    if (visit.visitStatus && visit.visitStatus.toLowerCase() === 'approved') {
                                        visitBadgeClass = 'badge bg-success';
                                    } else if (visit.visitStatus && visit.visitStatus.toLowerCase() === 'rejected') {
                                        visitBadgeClass = 'badge bg-danger';
                                    } else if (visit.visitStatus && visit.visitStatus.toLowerCase() === 'pending') {
                                        visitBadgeClass = 'badge bg-warning text-dark';
                                    }
                                    const visitStatusLabel = '<span class="' + visitBadgeClass + '">' + (visit.visitStatus || 'N/A') + '</span>';

                                    // Approve Visit button, only if pending
                                    const showVisitApproveBtn = (visit.visitStatus && visit.visitStatus.toLowerCase() === 'pending');
                                    const visitButtonsHtml = showVisitApproveBtn ?
                                        '<button class="btn btn-success btn-sm" onclick="openVisitStatusModal(\'' + visit.tourPlanRefNo + '\', \'' + visit.tourVisitId + '\')">Approve Visit</button>' : '';

                                    // Admin Remark display condition
                                    let adminRemarkHtml = '';
                                    if (visit.adminRemark && (visit.visitStatus?.toLowerCase() === 'approved' || visit.visitStatus?.toLowerCase() === 'rejected')) {
                                        adminRemarkHtml = '<div>📝 Admin Remark: ' + visit.adminRemark + '</div>';
                                    }

                                    visitsHtml +=
                                        '<div class="card mb-3 border-0 bg-light">' +
                                        '<div class="card-body">' +
                                        '<div class="d-flex justify-content-between align-items-center mb-2">' +
                                        '<div>' +
                                        '<h6 class="fw-semibold text-dark mb-1">' + visit.city + ' - ' + visit.clientName + '</h6>' +
                                        '<div class="text-muted small">' + (visit.purpose || '-') + '</div>' +
                                        '</div>' +
                                        '<div>' + visitStatusLabel + '</div>' +
                                        '</div>' +
                                        '<div class="row">' +
                                        '<div class="col">' +
                                        '<div class="fw-semibold mb-1 text-dark">Visit Details</div>' +
                                        '<div>📅 ' + visit.visitDate + '</div>' +
                                        '<div>📍 ' + visit.city + '</div>' +
                                        '<div>🧭 Type: ' + visit.visitType + '</div>' +
                                        adminRemarkHtml + 
                                        '</div>' +
                                        '</div>' +
                                        '<div class="d-flex justify-content-end mt-2">' +
                                        visitButtonsHtml +
                                        '</div>' +
                                        '</div>' +
                                        '</div>';
                                });
                                visitsDiv.innerHTML = visitsHtml;
                            }
                        }
                        visitsDiv.classList.remove('d-none');
                        if (btn) btn.textContent = 'Hide Visits';
                    } else {
                        visitsDiv.classList.add('d-none');
                        if (btn) btn.textContent = 'View Visits';
                    }
                }

                function openModal(refNo) {
                    document.getElementById('modalRefNo').value = refNo;
                    document.getElementById('statusSelect').value = 'Approved';
                    document.getElementById('remarkInput').value = '';
                    var modal = new bootstrap.Modal(document.getElementById('approvalModal'));
                    modal.show();
                }

                function closeModal() {
                    var modalEl = document.getElementById('approvalModal');
                    var modal = bootstrap.Modal.getInstance(modalEl);
                    if (modal) modal.hide();
                }

                async function submitStatus() {
                    const refNo = document.getElementById('modalRefNo').value;
                    const status = document.getElementById('statusSelect').value;
                    const remark = document.getElementById('remarkInput').value;

                    const dto = {
                        refNo: refNo,
                        status: status,
                        approvalRemark: remark
                    };

                    try {
                        const response = await fetch('./updateTourPlanStatus', {
                            method: 'PUT',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify(dto)
                        });

                        if (response.ok) {
                            Swal.fire({
                                icon: 'success',
                                title: 'Success',
                                text: 'Tour Plan status updated successfully!',
                                confirmButtonColor: '#3085d6'
                            }).then(() => {
                                closeModal();
                                filterTourPlans(); // Reset to page 0 and reload
                            });
                        } else {
                            const errorText = await response.text();
                            Swal.fire({
                                icon: 'error',
                                title: 'Failed',
                                text: 'Failed to update Tour Plan status: ' + errorText,
                                confirmButtonColor: '#d33'
                            });
                        }
                    } catch (error) {
                        console.error("Error updating status:", error);
                        Swal.fire({
                            icon: 'error',
                            title: 'Error',
                            text: 'Something went wrong while updating the status.',
                            confirmButtonColor: '#d33'
                        });
                    }
                }

                // New functions for Tour Visit Status Update
                function openVisitStatusModal(tourPlanRefNo, tourVisitId) {
                    document.getElementById('modalVisitRefNo').value = tourPlanRefNo;
                    document.getElementById('modalTourVisitId').value = tourVisitId;
                    document.getElementById('visitStatusSelect').value = 'Approved'; // Default to Approved
                    document.getElementById('visitRemarkInput').value = '';
                    var modal = new bootstrap.Modal(document.getElementById('visitApprovalModal'));
                    modal.show();
                }

                function closeVisitModal() {
                    var modalEl = document.getElementById('visitApprovalModal');
                    var modal = bootstrap.Modal.getInstance(modalEl);
                    if (modal) modal.hide();
                }

                async function submitVisitStatus() {
                    const tourPlanRefNo = document.getElementById('modalVisitRefNo').value;
                    const tourVisitId = document.getElementById('modalTourVisitId').value;
                    const visitStatus = document.getElementById('visitStatusSelect').value;
                    const adminRemark = document.getElementById('visitRemarkInput').value;

                    const dto = {
                        tourPlanRefNo: tourPlanRefNo,
                        tourVisitId: tourVisitId,
                        visitStatus: visitStatus,
                        adminRemark: adminRemark
                    };

                    try {
                        const response = await fetch('./updateTourVisitStatus', {
                            method: 'PUT',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify(dto)
                        });

                        if (response.ok) {
                            Swal.fire({
                                icon: 'success',
                                title: 'Success',
                                text: 'Tour Visit status updated successfully!',
                                confirmButtonColor: '#3085d6'
                            }).then(() => {
                                closeVisitModal();
                                filterTourPlans(); // Reset to page 0 and reload
                            });
                        } else {
                            const errorText = await response.text();
                            Swal.fire({
                                icon: 'error',
                                title: 'Failed',
                                text: 'Failed to update Tour Visit status: ' + errorText,
                                confirmButtonColor: '#d33'
                            });
                        }
                    } catch (error) {
                        console.error("Error updating visit status:", error);
                        Swal.fire({
                            icon: 'error',
                            title: 'Error',
                            text: 'Something went wrong while updating the visit status.',
                            confirmButtonColor: '#d33'
                        });
                    }
                }

                // Initial load
                window.onload = filterTourPlans;
            </script>

</body>
</html>