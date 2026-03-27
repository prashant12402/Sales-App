let dataTable;
// API endpoint for fetching unique branch names (Fixed URL)
const UNIQUE_BRANCH_NAMES_API = 'getAllUniqueBankNames';

// --- Loader Functions ---
function showLoader() {
	document.getElementById('loaderOverlay').style.display = 'flex';
}

function hideLoader() {
	document.getElementById('loaderOverlay').style.display = 'none';
}

/**
 * Fetches unique branch names and initializes the Select2 filter dropdown.
 */
function initBranchFilterDropdown() {
	// Initialize Select2 on the filter dropdown
	$('#branchFilter').select2({
		placeholder: "Select or Search Branch Name",
		allowClear: true, // Allows clearing the selection
        // *** FIX: ADDED minimumResultsForSearch: 0 to force the search box to appear ***
        minimumResultsForSearch: 0,
		// Optional: Ensures Select2 dropdown renders correctly within the card header.
		dropdownParent: $('.card-header') // Using card-header as a likely parent for better rendering
	});

	$.ajax({
		type: 'GET',
		url: UNIQUE_BRANCH_NAMES_API,
		success: function(response) {
			if (response.statusCode === 200 && response.payload && Array.isArray(response.payload)) {
				const $dropdown = $('#branchFilter');
                
                // Clear existing options except the first placeholder one (if it exists)
                // This prevents duplicate options if the function is run more than once.
                $dropdown.find('option:not(:first)').remove();

				// Keep the default "All Branches" option, then append fetched names
				response.payload.forEach(name => {
					const newOption = new Option(name, name, false, false);
					$dropdown.append(newOption);
				});

				$dropdown.trigger('change');
			} else {
				console.error("Failed to load unique branch names:", response.message);
			}
		},
		error: function(xhr, status, error) {
			console.error("Error fetching unique branch names:", error);
		}
	});
}


$(document).ready(function() {
	// 1. Initialize the searchable branch filter dropdown
	initBranchFilterDropdown();

	let srNo = 0; // Initialize a variable for serial number

	// Initialize DataTable for server-side processing
	dataTable = $('#branchMaster').DataTable({
		responsive: true,
		processing: true, // Show 'processing' indicator
		serverSide: true, // Enable server-side processing
		pageLength: 50,    // Set default and fixed page length to 50
		ajax: {
			url: 'getAllBranches', // Your API endpoint
			type: 'GET',
			data: function(d) {
				// Get the current selected filter value
				const selectedBranchName = $('#branchFilter').val();
				// Global search term is now REMOVED as requested.
				// const globalSearchTerm = $('#customGlobalSearch').val(); // REMOVED

				// Map DataTables parameters to your Spring Boot API parameters
				const pageSize = d.length;
				const pageNumber = d.start / d.length;
				const sortColumnIndex = d.order.length > 0 ? d.order[0].column : -1;

				let sortColumnData = '';
				if (sortColumnIndex !== -1) {
					if (d.columns[sortColumnIndex].data === 'srNo') {
						sortColumnData = 'branchCode';
					} else {
						sortColumnData = d.columns[sortColumnIndex].data;
					}
				} else {
					sortColumnData = 'branchCode';
				}

				const sortDirection = sortColumnIndex !== -1 ? d.order[0].dir : 'asc';

				let params = {
					page: pageNumber,
					size: pageSize,
					sort: sortColumnData + ',' + sortDirection,
					branchName: selectedBranchName, // Pass the Branch Name Filter
					// Removed: search: globalSearchTerm // Removed global search parameter
				};
				return params;
			},
			dataSrc: function(json) {
				// Reset srNo for each new data load based on current page start
				srNo = json.payload.pageable.offset + 1;

				// Transform your API response to DataTables expected format
				if (json.statusCode === 200 && json.payload) {
					json.recordsTotal = json.payload.totalElements;
					json.recordsFiltered = json.payload.totalElements;

					// Add Sr No to each row
					json.payload.content.forEach(row => {
						row.srNo = srNo++;
					});

					return json.payload.content;
				} else {
					Swal.fire({
						icon: 'error',
						title: 'Error Loading Data',
						text: json.message || 'Failed to load branch data from API.',
					});
					return [];
				}
			},
			error: function(xhr, error, thrown) {
				Swal.fire({
					icon: 'error',
					title: 'Network Error',
					text: 'Could not connect to the server to load branches. ' + thrown,
				});
				console.error("Error fetching branches:", thrown, xhr);
				hideLoader();
			},
			beforeSend: function(xhr, settings) {
				showLoader();
			},
			complete: function(xhr, status) {
				hideLoader();
			}
		},
		columns: [
			{ data: 'srNo', orderable: false, searchable: false, className: 'text-left-align' }, // Sr No column
			{ data: 'branchCode', className: 'text-left-align d-none' }, // Hidden branchCode
			{ data: 'branchName', className: 'text-left-align' },
			{ data: 'officeBranch', className: 'text-left-align' }, // Added officeBranch column
			{ data: 'address', className: 'text-left-align' },
			{ data: 'clientType', className: 'text-left-align' },
			{ data: 'zoneName', className: 'text-left-align' },
			{ data: 'controllingOffice', className: 'text-left-align' },
			{ data: 'city', className: 'text-left-align' },
			{ data: 'pin', className: 'text-right-align' },
			{ data: 'state', className: 'text-left-align' },
			{ data: 'status', className: 'text-left-align' },
			{ data: 'employeeName', className: 'text-left-align' },
			{
				data: null,
				orderable: false,
				searchable: false,
				className: 'text-left-align',
				render: function(data, type, row) {
					return `
                        <button class="btn btn-sm btn-success" onclick="fetchBranch('${row.branchCode}')">
                            <i class="fas fa-edit"></i>
                        </button>
                    `;
				}
			},
			{
				data: null,
				orderable: false,
				searchable: false,
				className: 'text-left-align',
				render: function(data, type, row) {
					return `
                        <button class="btn btn-sm btn-danger" onclick="deleteBranch('${row.branchCode}')">
                            <i class="fas fa-trash"></i>
                        </button>
                    `;
				}
			}
		],
		dom: 'Brtip', // Hide default search ('f')
		buttons: [
			{
				extend: 'copy',
				text: '<i class="fas fa-copy" style="color: #007bff; font-size:20px"></i>',
				className: 'btn'
			},
			{
				extend: 'excel',
				text: '<i class="fas fa-file-excel" style="color: #28a745; font-size:20px"></i>',
				className: 'btn',
				exportOptions: {
					columns: ':not(.d-none, :last-child, :nth-last-child(2))' // Exclude hidden, Edit, and Delete columns
				}
			},
			{
				extend: 'pdf',
				text: '<i class="fas fa-file-pdf" style="color: #dc3545; font-size:20px"></i>',
				className: 'btn',
				exportOptions: {
					columns: ':not(.d-none, :last-child, :nth-last-child(2))' // Exclude hidden, Edit, and Delete columns
				}
			},
			{
				extend: 'print',
				text: '<i class="fas fa-print" style="color: #6c757d; font-size:20px"></i>',
				className: 'btn',
				exportOptions: {
					columns: ':not(.d-none, :last-child, :nth-last-child(2))' // Exclude hidden, Edit, and Delete columns
				}
			}
		]
	});

	// Event listener to reload the table when the Branch Name filter changes
	$('#branchFilter').on('change', function() {
		loadBranches();
	});

	// Event listener for modal hide to reset form
	$('#remarkModal').on('hidden.bs.modal', function() {
		resetForm();
	});
});

/**
 * Reloads the DataTables data from the server.
 */
function loadBranches() {
	if (dataTable) {
		dataTable.ajax.reload(null, false); // Reloads data without resetting current page or filter
	}
}

// --- (The rest of the JS functions: saveBranch, fetchBranch, updateBranch, deleteBranch, resetForm, import logic remain unchanged) ---

function saveBranch() {
	try {
		if (validateBranchFormData()) {
			var formData = {
				branchCode: $("#branchCode").val(),
				branchName: $("#branchName").val(),
				// Removed address field from form data
				city: $("#city").val(),
				pin: $("#pin").val(),
				state: $("#state").val(),
				employeeName: $("#employeeName").val(),
				officeBranch: $("#officeBranch").val(),
				clientType: $("#clientType").val(),
				status: $("#status").val(), // Now a select, value remains the same
				zoneName: $("#zoneName").val(),
				controllingOffice: $("#controllingOffice").val()
			};

			showLoader();
			$.ajax({
				type: 'POST',
				url: 'addBranchMaster',
				contentType: 'application/json',
				data: JSON.stringify(formData),
				success: function(response) {
					hideLoader();
					if (response.statusCode === 200) {
						Swal.fire({
							icon: 'success',
							title: 'Data Saved!',
							text: 'Your data has been successfully saved.',
						}).then(() => {
							$('#remarkModal').modal('hide');
							loadBranches();
						});
					} else {
						Swal.fire({
							icon: 'error',
							title: 'Error',
							text: response.message || 'Error saving data. Please try again.',
						});
					}
				},
				error: function(xhr, status, error) {
					hideLoader();
					Swal.fire({
						icon: 'error',
						title: 'Error',
						text: 'Error saving data. Please try again. ' + (xhr.responseJSON ? xhr.responseJSON.message : ''),
					});
					console.error("Save Branch Error:", error, xhr);
				}
			});
		} else {
			Swal.fire({
				icon: 'warning',
				title: 'Validation Failed',
				text: 'Please correct the errors in the form before submitting.',
			});
		}
	} catch (error) {
		Swal.fire({
			// ... (Error handling) ...
			icon: 'error',
			title: 'Exception Occurred',
			text: 'An error occurred: ' + error.message,
		});
		console.error("Exception in saveBranch:", error);
	}
}


function fetchBranch(branchCode) {
	document.querySelector("#remarkModal .btn-success:nth-child(2)").style.display = "inline-block";
	document.querySelector("#remarkModal .btn-success:first-child").style.display = "none";
	document.getElementById("remarkModalLabel").textContent = "Edit Branch Information";
	$("#branchCode").prop("readonly", true);

	showLoader();
	$.ajax({
		type: "GET",
		url: "getBranchById/" + encodeURIComponent(branchCode),
		success: function(response) {
			hideLoader();
			if (response.statusCode === 200 && response.payload) {
				var branch = response.payload;
				$("#branchCode").val(branch.branchCode);
				$("#branchName").val(branch.branchName);
				// Removed address population
				$("#city").val(branch.city);
				$("#pin").val(branch.pin);
				$("#state").val(branch.state);
				$("#employeeName").val(branch.employeeName);
				$("#officeBranch").val(branch.officeBranch);
				$("#clientType").val(branch.clientType);
				$("#status").val(branch.status); // Set selected value for dropdown
				$("#zoneName").val(branch.zoneName);
				$("#controllingOffice").val(branch.controllingOffice);

				$('#remarkModal').modal('show');
			} else {
				Swal.fire({
					icon: 'error',
					title: 'Error',
					text: response.message || 'Error fetching branch details.',
				});
				console.error("Error fetching branch details:", response.message);
			}
		},
		error: function(xhr, status, error) {
			hideLoader();
			Swal.fire({
				icon: 'error',
				title: 'Network Error',
				text: 'Error fetching branch details. ' + error,
			});
			console.error("Error fetching branch details:", error);
		}
	});
}


function updateBranch() {
	if (!(validateBranchFormData())) { // Re-using combined validation
		Swal.fire({
			icon: 'warning',
			title: 'Validation Failed',
			text: 'Please correct the errors in the form before updating.',
		});
		return;
	}

	const branchMasterDTO = {
		branchCode: document.getElementById('branchCode').value,
		branchName: document.getElementById('branchName').value,
		// Removed address from DTO
		city: document.getElementById('city').value,
		pin: document.getElementById('pin').value,
		state: document.getElementById('state').value,
		employeeName: document.getElementById('employeeName').value,
		officeBranch: document.getElementById('officeBranch').value,
		clientType: document.getElementById('clientType').value,
		status: document.getElementById('status').value, // Get selected value from dropdown
		zoneName: document.getElementById('zoneName').value,
		controllingOffice: document.getElementById('controllingOffice').value,
	};

	showLoader();
	$.ajax({
		url: 'updateBranchMasterInformation',
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(branchMasterDTO),
		success: function(response) {
			hideLoader();
			$('#remarkModal').modal('hide');
			console.log('AJAX response:', response);

			if (response.statusCode === 200) {
				Swal.fire({
					icon: 'success',
					title: 'Success!',
					text: 'Branch details updated successfully.',
					confirmButtonText: 'OK'
				}).then(function() {
					loadBranches();
				});
			} else {
				Swal.fire({
					icon: 'error',
					title: 'Error!',
					text: response.message || 'Failed to update Branch details.',
					confirmButtonText: 'OK'
				});
			}
		},
		error: function(xhr, status, error) {
			hideLoader();
			console.error('Error updating branch information:', error, xhr);
			Swal.fire({
				icon: 'error',
				title: 'Network Error!',
				text: 'Failed to update branch information. Please try again. ' + (xhr.responseJSON ? xhr.responseJSON.message : ''),
				confirmButtonText: 'OK'
			});
		}
	});
}


function deleteBranch(branchCode) {
	Swal.fire({
		title: 'Are you sure?',
		text: 'Do you really want to delete this Branch?',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonText: 'Yes, delete it!',
		cancelButtonText: 'Cancel'
	}).then((result) => {
		if (result.isConfirmed) {
			showLoader();
			$.ajax({
				url: `deleteBranchByBranchID?branchCode=${encodeURIComponent(branchCode)}`,
				type: 'DELETE',
				headers: {
					'Authorization': `Bearer ${localStorage.getItem('authToken')}`
				},
				success: function(response) {
					hideLoader();
					if (response.statusCode === 200) {
						Swal.fire({
							icon: 'success',
							title: 'Deleted!',
							text: 'Branch deleted successfully!',
						}).then(() => {
							loadBranches();
						});
					} else {
						Swal.fire({
							icon: 'error',
							title: 'Error!',
							text: response.message || 'Failed to delete Branch',
						});
					}
				},
				error: function(xhr, status, error) {
					hideLoader();
					Swal.fire({
						icon: 'error',
						title: 'Error!',
						text: 'There was an error deleting the Branch: ' + (xhr.responseJSON ? xhr.responseJSON.message : error),
					});
					console.error("Delete Branch Error:", error, xhr);
				}
			});
		}
	});
}

function resetForm() {
	$('#branchForm')[0].reset();
	$('#remarkModalLabel').text('Add Branch Information');
	document.querySelector("#remarkModal .btn-success:nth-child(2)").style.display = "none";
	document.querySelector("#remarkModal .btn-success:first-child").style.display = "inline-block";
	$("#branchCode").prop("readonly", false);

	// Ensure status dropdown resets to default "Select Status"
	$('#status').val('');

	$('.text-danger').hide();
}


$(document).ready(function() {
	$("#importButton").on("click", function() {
		var fileInput = $("#fileInput")[0];
		var file = fileInput.files[0];

		if (!file) {
			Swal.fire({
				icon: "warning",
				title: "No file selected",
				text: "Please choose a file before importing."
			});
			return;
		}

		var formData = new FormData();
		formData.append("file", file);

		showLoader();

		var xhr = new XMLHttpRequest();
		xhr.open("POST", "saveBranchMasterFile", true);
		xhr.responseType = "blob";

		xhr.onload = function() {
			hideLoader();

			var contentType = xhr.getResponseHeader("Content-Type");

			if (xhr.status === 200) {
				if (contentType &&
					contentType.indexOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") !== -1) {

					// Duplicate data found - download Excel file
					var blob = new Blob([xhr.response], { type: contentType });
					var url = window.URL.createObjectURL(blob);
					var a = document.createElement("a");
					a.href = url;
					a.download = "duplicate_records.xlsx";
					document.body.appendChild(a);
					a.click();
					document.body.removeChild(a);
					window.URL.revokeObjectURL(url);

					Swal.fire({
						icon: "warning",
						title: "Duplicate Data Found",
						text: "Duplicates detected. Excel file downloaded."
					}).then(function() {
						loadBranches(); // Reload table after import, even with duplicates
					});

				} else {
					// Handle normal JSON response (success or no unique data)
					var reader = new FileReader();
					reader.onload = function() {
						try {
							var json = JSON.parse(reader.result);
							if (json.statusCode === 200) {
								Swal.fire({
									icon: "success",
									title: "Import Successful",
									text: json.message || "Branch data saved successfully!"
								}).then(function() {
									loadBranches(); // Reload table instead of full page refresh
								});
							} else {
								Swal.fire({
									icon: "warning",
									title: "Import Failed",
									text: json.message || "No unique data found."
								});
							}
						} catch (e) {
							Swal.fire({
								icon: "error",
								title: "Error",
								text: "Unexpected server response."
							});
						}
					};
					reader.readAsText(xhr.response);
				}
			} else {
				Swal.fire({
					icon: "error",
					title: "Import Failed",
					text: "Failed to upload file. Server error occurred."
				});
			}
		};

		xhr.onerror = function() {
			hideLoader();
			Swal.fire({
				icon: "error",
				title: "Request Failed",
				text: "Could not connect to server. Try again later."
			});
		};

		xhr.send(formData);
	});
});