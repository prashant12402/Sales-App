<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<title>Task Details - DigiApp</title>

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css"
	rel="stylesheet">
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

<style>
.bg-info-gradient {
	background: linear-gradient(45deg, #17a2b8, #138496);
}

.table-header-gradient {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
}

.dataTables_filter, .dataTables_length {
	display: none !important;
}
</style>
</head>

<body>
	<div class="container-fluid m-1 mt-4">
		<div class="card shadow-sm">
			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h5 class="mb-0">Task Details</h5>
				<div>
					<label for="taskStatusFilter" class="me-2 fw-bold">Task
						Status:</label> <select id="taskStatusFilter"
						class="form-select d-inline-block w-auto">
						<option value="Completed">Completed</option>
						<option value="In-Progress">In-Progress</option>
					</select>
				</div>
			</div>
			<div class="card-body">
				<table class="table table-bordered" id="taskTable">
					<thead class="bg-info-gradient text-white table-header-gradient">
						<tr>
							<th>Task Number</th>
							<th>Task Name</th>
							<th>Assigned To</th>
							<th>Assign Date</th>
							<th>Status</th>
							<th>Actions</th>
						</tr>
					</thead>
					<tbody></tbody>
				</table>
			</div>
		</div>
	</div>

	<div class="modal fade" id="branchDetailsModal" tabindex="-1"
		aria-labelledby="branchDetailsModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg modal-dialog-scrollable">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title">Branch Details</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"></button>
				</div>
				<div class="modal-body" id="branchDetailsBody"></div>
			</div>
		</div>
	</div>

	<div class="modal fade" id="imageModal" tabindex="-1"
		aria-labelledby="imageModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title">Image Preview</h5>
					<button type="button" class="btn-close" data-bs-dismiss="modal"></button>
				</div>
				<div class="modal-body text-center">
					<img id="displayedImage" src="" alt="Branch Image"
						class="img-fluid" style="max-height: 500px;">
				</div>
			</div>
		</div>
	</div>

	<script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
	<script
		src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>

	<script>
		$(document)
				.ready(
						function() {
							var table = $('#taskTable').DataTable({
								lengthChange : false,
								searching : false
							});

							fetchTasks('Completed');

							$('#taskStatusFilter').change(function() {
								var taskStatus = $(this).val();
								fetchTasks(taskStatus);
							});

							function fetchTasks(taskStatus) {
								$
										.ajax({
											url : 'getTasksByRoleAndStatus?taskStatus='
													+ taskStatus,
											method : 'GET',
											success : function(tasks) {
												table.clear();
												tasks
														.forEach(function(task) {
															var assignDate = new Date(
																	task.assignDate);
															var formattedDate = assignDate
																	.getDate()
																	.toString()
																	.padStart(
																			2,
																			'0')
																	+ '-'
																	+ (assignDate
																			.getMonth() + 1)
																			.toString()
																			.padStart(
																					2,
																					'0')
																	+ '-'
																	+ assignDate
																			.getFullYear();

															table.row
																	.add([
																			task.taskNumber,
																			task.taskName,
																			task.userName,
																			formattedDate,
																			task.taskStatus,
																			'<button class="btn btn-sm btn-primary view-details" data-task-id="' + task.id + '">View</button>' ]);
														});
												table.draw();
											},
											error : function(err) {
												console
														.error(
																'Failed to load tasks:',
																err);
											}
										});
							}

							function createCard(detail, singleCard) {
								let card = '';
								card += '<div class="'
										+ (singleCard ? 'col-12 d-flex'
												: 'col-md-6 d-flex') + '">';
								card += '<div class="card shadow-sm border-0 mb-3 w-100 h-100 d-flex flex-column">';
								card += '<div class="card-header text-white bg-info-gradient table-header-gradient rounded-top py-2 px-3">';
								card += '<h6 class="mb-0"><i class="fas fa-code-branch me-2"></i>Branch Details</h6>';
								card += '</div>';
								card += '<div class="card-body d-flex flex-column">';
								card += '<p><i class="fas fa-building me-2 text-primary"></i><strong>Name:</strong> '
										+ detail.branchName + '</p>';
								card += '<p><i class="fas fa-barcode me-2 text-success"></i><strong>Code:</strong> '
										+ detail.branchCode + '</p>';
								card += '<p><i class="fas fa-map-marker-alt me-2 text-danger"></i><strong>Address:</strong> '
										+ detail.branchAddress + '</p>';
								card += '<p><i class="fas fa-layer-group me-2 text-primary"></i><strong>Zone:</strong> '
										+ detail.zoneName + '</p>';
								card += '<p><i class="fas fa-toggle-on me-2 text-info"></i><strong>Status:</strong> '
										+ detail.branchStatus + '</p>';
								card += '<p><i class="fas fa-location-arrow me-2 text-secondary"></i><strong>Start Location:</strong> '
										+ detail.startLocation + '</p>';
								card += '<p><i class="fas fa-map-pin me-2 text-warning"></i><strong>End Location:</strong> '
										+ detail.endLocation + '</p>';
								card += '<p><i class="fas fa-car-side me-2 text-dark"></i><strong>Mode of Transport:</strong> '
										+ detail.modeOfTransport + '</p>';
								card += '<p><i class="fas fa-road me-2 text-muted"></i><strong>Distance (KM):</strong> '
										+ (detail.km !== null ? Number(
												detail.km).toFixed(4) : 'N/A')
										+ '</p>';
								card += '<p><i class="fas fa-money-bill-wave me-2 text-success"></i><strong>Total Price:</strong> ₹'
										+ (detail.totalPrice !== null ? Number(
												detail.totalPrice).toFixed(2)
												: 'N/A') + '</p>';

								var completedAtDate = new Date(
										detail.branchCreatedAt);
								var formattedCompletedAt = completedAtDate
										.getDate().toString().padStart(2, '0')
										+ '-'
										+ (completedAtDate.getMonth() + 1)
												.toString().padStart(2, '0')
										+ '-' + completedAtDate.getFullYear();

								card += '<p><i class="fas fa-calendar-alt me-2 text-info"></i><strong>Completed At:</strong> '
										+ formattedCompletedAt + '</p>';

								card += '<hr>';
								card += '<div class="mt-2">';
								card += '<h6 style="color:#0c5460;"><i class="fas fa-comment-dots me-2"></i>Questions & Comments:</h6>';
								if (Array.isArray(detail.questions)
										&& Array.isArray(detail.comments)
										&& (detail.questions.length > 0 || detail.comments.length > 0)) {
									var count = Math.max(
											detail.questions.length,
											detail.comments.length);
									for (var j = 0; j < count; j++) {
										var question = detail.questions[j]
												|| 'N/A';
										var comment = detail.comments[j]
												|| 'N/A';
										card += '<p class="mb-1" style="color:#212529; font-weight:600;"><strong>Q'
												+ (j + 1)
												+ ':</strong> '
												+ question + '</p>';
										card += '<p class="mb-2 text-muted"><em>'
												+ comment + '</em></p>';
									}
								} else {
									card += '<p class="text-muted"><em>No questions/comments available.</em></p>';
								}
								card += '</div>';

								card += '<div class="mt-auto pt-2">';
								card += '<button class="btn btn-outline-primary btn-sm view-image" data-branch-id="' + detail.id + '">';
								card += '<i class="fas fa-image me-1"></i>View Image</button></div>';

								card += '</div></div></div>';
								return card;
							}

							$(document)
									.on(
											'click',
											'.view-details',
											function() {
												var taskId = $(this).data(
														'task-id');
												$
														.ajax({
															url : 'getCompletedBranchDetailsByTaskId?taskId='
																	+ taskId,
															method : 'GET',
															success : function(
																	branches) {
																if (branches
																		&& branches.length > 0) {
																	let detailsHtml = '<div class="row">';
																	if (branches.length === 1) {
																		detailsHtml += createCard(
																				branches[0],
																				true);
																	} else {
																		branches
																				.forEach(function(
																						branch) {
																					detailsHtml += createCard(
																							branch,
																							false);
																				});
																	}
																	detailsHtml += '</div>';
																	$(
																			'#branchDetailsBody')
																			.html(
																					detailsHtml);
																	$(
																			'#branchDetailsModal')
																			.modal(
																					'show');
																} else {
																	$(
																			'#branchDetailsBody')
																			.html(
																					'<p>No branch details found for this task.</p>');
																	$(
																			'#branchDetailsModal')
																			.modal(
																					'show');
																}
															},
															error : function(
																	err) {
																console
																		.error(
																				'Failed to fetch task details:',
																				err);
															}
														});
											});

							$(document)
									.on(
											'click',
											'.view-image',
											function() {
												var branchId = $(this).data(
														'branch-id');
												$
														.ajax({
															url : 'getBranchImageByBranchId?branchId='
																	+ branchId,
															method : 'GET',
															success : function(
																	response) {
																if (response.imageData) {
																	$(
																			'#displayedImage')
																			.attr(
																					'src',
																					'data:image/jpeg;base64,'
																							+ response.imageData);
																	$(
																			'#imageModal')
																			.modal(
																					'show');
																} else {
																	alert('No image data found for this branch.');
																}
															},
															error : function(
																	err) {
																console
																		.error(
																				'Failed to fetch image:',
																				err);
																alert('Failed to fetch image.');
															}
														});
											});
						});
	</script>
</body>
</html>