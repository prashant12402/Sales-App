<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<%-- Added for better mobile responsiveness --%>
<title>Task Assignment - DigiApp</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css"
	rel="stylesheet">
<link
	href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css"
	rel="stylesheet">
<link
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css"
	rel="stylesheet">
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<style>
.branch-form {
	border: 1px solid #ccc;
	padding: 15px;
	margin-bottom: 15px;
	border-radius: 6px;
	background: #f9f9f9;
}

.bg-info-gradient {
	background: linear-gradient(45deg, #17a2b8, #138496);
}

/* Ensure the table header gradient applies across the entire thead */
#taskTable thead {
	background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
	color: #fff; /* Ensure text color is white */
}

/* Remove individual cell backgrounds to let thead gradient show through */
#taskTable thead th {
	background: none !important;
	/* This is key to making the full gradient visible */
	color: #fff !important; /* Keep text color white for readability */
}

.dataTables_filter, .dataTables_length {
	display: none !important;
}

.select2-container .select2-selection--single {
	height: 38px !important;
	padding: 0.375rem 0.75rem;
	display: flex;
	align-items: center;
}

.modal-body {
	max-height: calc(100vh - 200px);
	overflow-y: auto;
}
/* Added for Select2 touch optimization */
.select2-container {
	touch-action: manipulation;
}

/* Updated custom header color for main card and modals */
.card-header.bg-custom-header, .modal-header.bg-custom-header {
	color: #000000 !important;
	/* White text for contrast on dark background */
	border-bottom: 1px solid #99cced; /* A subtle border */
}

/* Adjust close button for darker backgrounds */
.btn-close-white { /* Changed from btn-close-dark to btn-close-white */
	filter: invert(1) grayscale(100%) brightness(200%);
	/* Makes the SVG icon white */
}

/* Custom styles for the Questions section */
.questions-section {
	border: 1px dashed #aed6f1;
	/* Light blue dashed border */
	padding: 15px;
	margin-top: 15px;
	border-radius: 8px;
	background-color: #e9f5ff; /* Very light blue background */
}

.question-item {
	background-color: #ffffff;
	border: 1px solid #dcdcdc;
	padding: 8px 12px;
	margin-bottom: 8px;
	border-radius: 5px;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.question-item input {
	flex-grow: 1;
	border: none;
	background: transparent;
	padding: 0;
	font-size: 0.95rem;
}

.question-item input:focus {
	outline: none;
	box-shadow: none;
}

.question-input-group .form-control {
	border-top-right-radius: 0;
	border-bottom-right-radius: 0;
}

.question-input-group .btn {
	border-top-left-radius: 0;
	border-bottom-left-radius: 0;
}
</style>
</head>
<body>
	<div class="container-fluid m-1 mt-4">
		<div class="card shadow-sm" style="border: 1px solid #ced4da;">
			<div
				class="card-header bg-custom-header d-flex justify-content-between align-items-center">
				<h5 class="mb-0">Task Assignment</h5>
				<button class="btn btn-sm btn-info text-white"
					data-bs-toggle="modal" data-bs-target="#taskModal"
					style="background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;">
					<i class="fas fa-plus"></i> Assign Task
				</button>
			</div>
			<div class="card-body">
				<table id="taskTable" class="table table-bordered">
					<thead class="text-white table-header-gradient">
						<tr>
							<th>Task Number</th>
							<th>Task Name</th>
							<th>Assigned To</th>
							<th>Assign Date</th>
							<th>Task Status</th>
							<th>Actions</th>
						</tr>
					</thead>
					<tbody></tbody>
				</table>
			</div>
		</div>
	</div>

	<div id="taskModal" class="modal fade" tabindex="-1">
		<div class="modal-dialog modal-xl">
			<div class="modal-content">
				<div class="modal-header bg-custom-header">
					<h5 class="modal-title">Assign Task</h5>
					<button type="button" class="btn-close btn-close-white"
						data-bs-dismiss="modal" aria-label="Close"></button>
				</div>
				<div class="modal-body">
					<form id="taskForm" enctype="multipart/form-data" novalidate>
						<div class="row mb-3">
							<div class="col-md-4">
								<label class="form-label">Task Name</label> <input type="text"
									id="taskName" name="taskName" class="form-control" required>
							</div>
							<div class="col-md-4">
								<label class="form-label">Assign Date</label> <input type="date"
									id="assignDate" name="assignDate" class="form-control" required>
							</div>
							<div class="col-md-4">
								<label class="form-label">Assign To (Employee)</label> <select
									id="assignTo" name="assignTo" class="form-select" required></select>
							</div>
						</div>
						<hr>
						<h6>Branch Details</h6>
						<div id="branchDetailsContainer"></div>
						<button type="button" class="btn btn-secondary btn-sm mb-3"
							onclick="addBranchForm()">+ Add Branch</button>
					</form>
				</div>
				<div class="modal-footer">
					<button class="btn btn-success" onclick="submitTask()">Submit</button>
				</div>
			</div>
		</div>
	</div>

	<div id="branchDetailsModal" class="modal fade" tabindex="-1">
		<div class="modal-dialog modal-lg">
			<div class="modal-content">
				<div class="modal-header bg-custom-header">
					<h5 class="modal-title">Branch Details</h5>
					<button type="button" class="btn-close btn-close"
						data-bs-dismiss="modal" aria-label="Close"></button>
				</div>
				<div class="modal-body" id="branchDetailsBody"></div>
			</div>
		</div>
	</div>

	<div id="imageModal" class="modal fade" tabindex="-1">
		<div class="modal-dialog modal-lg">
			<div class="modal-content">
				<div class="modal-header bg-custom-header">
					<h5 class="modal-title">Image</h5>
					<button type="button" class="btn-close btn-close"
						data-bs-dismiss="modal" aria-label="Close"></button>
				</div>
				<div class="modal-body">
					<img id="displayedImage" src=""
						style="max-width: 100%; max-height: 500px;">
				</div>
			</div>
		</div>
	</div>

	<script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
	<script
		src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/js/select2.min.js"></script>

	<script>
    var branchCounter = 0, branchData = [];

    $(function(){
      // Set dropdownParent for the 'assignTo' Select2 for correct modal behavior
      $('#assignTo').select2({
        dropdownParent: $('#taskModal'), // Attach to the taskModal
        placeholder: 'Select employee',
        allowClear: true,
        width: '100%',
        minimumResultsForSearch: Infinity // Hide search box for simplicity on mobile
      });
      loadTasks();
      loadEmployees();

      $('#taskForm').on('submit', function(e){ e.preventDefault(); submitTask(); });
      $(document).on('click', '.view-details', function(){ showBranchDetails($(this).data('task-id')); });
      $(document).on('click', '.view-image', function(){
        // Updated to use the new API
        var branchId = $(this).data('branch-id');
        fetchFile(branchId);
      });
      // Optional: Prevent event propagation for removal if you ever enable multi-select
      $(document).on('click', '.select2-selection__choice__remove', function(e) {
          e.stopPropagation();
      });
    });

    function loadEmployees(){
      fetch('./getEmployeesWithRoleEmployee')
        .then(r=>r.json())
        .then(data=>{
          var sel = $('#assignTo').empty().append('<option></option>');
          data.forEach(function(emp){
            sel.append('<option value="' + emp.empId + '">' + emp.empName + ' -> ' + emp.empId + '</option>');
          });
        });
      $('#assignTo').on('change', onEmployeeChange);
    }

    function loadTasks(){
      // Updated API call
      $.getJSON('getPendingTasks', function(tasks){
        var table = $('#taskTable').DataTable({ destroy: true, order: [[0, 'desc']] }); // Order by Task Number descending
        table.clear();
        tasks.forEach(function(task){
          var d = new Date(task.assignDate);
          var fd = ('0' + d.getDate()).slice(-2) + '-' + ('0' + (d.getMonth()+1)).slice(-2) + '-' + d.getFullYear();
          table.row.add([
            task.taskNumber, task.taskName, task.userName, fd, task.taskStatus,
            '<button class="btn btn-sm btn-primary view-details" data-task-id="' + task.id + '"><i class="fas fa-eye me-1"></i>View</button>'
          ]);
        });
        table.draw();
      });
    }

    function onEmployeeChange(){
      var empId = $('#assignTo').val();
      branchData = [];
      $('#branchDetailsContainer').empty();
      branchCounter = 0;
      if (!empId) return;
      fetch('./getAllBranchByEmployeeId?empId=' + encodeURIComponent(empId))
        .then(r=>r.json())
        .then(resp=>{
          branchData = resp.statusCode===200 ? resp.payload : [];
          if (!branchData.length) Swal.fire('Info','No branches found for this employee','info');
        });
    }

    function addBranchForm(){
      if (!branchData.length) return Swal.fire('Warning','Select an employee first','warning');
      var idx = branchCounter;
      var html = '<div class="branch-form" data-branch-id="'+idx+'">' +
        '<div class="d-flex justify-content-between align-items-center mb-3">' +
          '<h6 class="mb-0 fw-bold"><i class="fas fa-code-branch me-2"></i>Branch #'+(idx+1)+'</h6> <button type="button" class="btn btn-outline-danger btn-sm" onclick="$(this).closest(\'.branch-form\').remove()"><i class="fas fa-times me-1"></i>Remove</button>' +
        '</div>' +
        '<div class="row mb-3">' +
            '<div class="col-md-4"><label class="form-label">Branch Name</label><select class="form-select branchNameSelect"><option></option></select></div>' +
            '<div class="col-md-4"><label class="form-label">Zone</label><select class="form-select zoneSelect"><option></option></select></div>' +
            '<div class="col-md-4"><label class="form-label">Branch Code</label><input class="form-control branchCode" readonly></div>' +
        '</div>' +
        '<div class="row mb-3">' +
            '<div class="col-md-12"><label class="form-label">Branch Address</label><input class="form-control branchAddress" readonly></div>' +
        '</div>' +
        // Questions section moved to its own full-width row with design enhancements
        '<div class="row mb-3">' +
            '<div class="col-12">' +
                '<div class="questions-section">' +
                    '<label class="form-label d-block mb-2 fw-bold text-primary"><i class="fas fa-question-circle me-2"></i>Questions</label>' +
                    '<div class="questions-container" data-branch-id="'+idx+'">' +
                        '<p class="text-muted text-center py-2 mb-0"><small>No questions added yet.</small></p>' +
                    '</div>' +
                    '<div class="input-group mt-3 question-input-group">' +
                        '<input type="text" class="form-control question-input" data-branch-id="'+idx+'" placeholder="Enter question for this branch...">' +
                        '<button class="btn btn-primary" type="button" onclick="addQuestion('+idx+')"><i class="fas fa-plus me-1"></i>Add Question</button>' +
                    '</div>' +
                '</div>' +
            '</div>' +
        '</div>' +
        '<div class="row mb-2">' +
            '<div class="col-12"><label class="form-label">Branch Files (Optional)</label><input type="file" class="form-control branch-files" multiple></div>' +
        '</div>' +
      '</div>';
      var $div = $(html);
      $('#branchDetailsContainer').append($div);

      // Populate only unique branch names
      var selected = [];
      branchData.forEach(function(b){
        // 'b' is already a string (the branch name), not an object.
        if (selected.indexOf(b) === -1) {
          selected.push(b);
        }
      });
      var $bsel = $div.find('.branchNameSelect');
      selected.forEach(function(name){
        $bsel.append('<option value="' + name + '">' + name + '</option>');
      });

      // Set dropdownParent for newly added branchNameSelect and zoneSelect
      $bsel.select2({
        dropdownParent: $('#taskModal'), // Attach to the taskModal as it's the parent modal
        placeholder: 'Select branch',
        allowClear: true,
        width: '100%',
        minimumResultsForSearch: Infinity
      }).on('change', onBranchChange);

      $div.find('.zoneSelect').select2({
        dropdownParent: $('#taskModal'), // Attach to the taskModal as it's the parent modal
        placeholder: 'Select zone',
        allowClear: true,
        width: '100%',
        minimumResultsForSearch: Infinity
      }).on('change', onZoneChange);

      branchCounter++;
    }

    function onBranchChange(){
      var $div = $(this).closest('.branch-form');
      var name = this.value; // Selected branch name
      var empId = $('#assignTo').val(); // Get the selected employee ID

      $div.find('.branchCode, .branchAddress').val('');
      var $zsel = $div.find('.zoneSelect').empty().append('<option></option>').val(null).trigger('change');

      if (!name || !empId) { // Check if both branch name and employee are selected
        return;
      }

      // Modify the fetch call to include empId
      fetch('./getAllZoneByBranchName?branchName=' + encodeURIComponent(name) + '&empId=' + encodeURIComponent(empId))
        .then(r=>r.json()).then(resp=>{
          if (resp.statusCode===200) {
            resp.payload.forEach(function(z){
              $zsel.append('<option>' + z + '</option>');
            });
          } else {
            console.error('Failed to fetch zones:', resp.message);
          }
        })
        .catch(error => {
          console.error('Error fetching zones:', error);
        });
    }

    function onZoneChange(){
      var $div = $(this).closest('.branch-form');
      var name = $div.find('.branchNameSelect').val();
      var zone = this.value;
      if (!name || !zone) return;

      // New API call to get branch code
      fetch('./getBranchCodeByBranchNameAndZoneName?branchName=' + encodeURIComponent(name) + '&zoneName=' + encodeURIComponent(zone))
        .then(r => r.json())
        .then(resp => {
          if (resp.statusCode === 200) {
            $div.find('.branchCode').val(resp.payload || ''); // Set the branch code
          } else {
            console.error('Failed to fetch branch code:', resp.message);
            $div.find('.branchCode').val(''); // Clear if not found or error
          }
        })
        .catch(error => {
          console.error('Error fetching branch code:', error);
          $div.find('.branchCode').val(''); // Clear on network error
        });

      // Existing API call to get branch address
      fetch('./getBranchAddressByNameAndZone?branchName=' + encodeURIComponent(name) + '&zoneName=' + encodeURIComponent(zone), {
        method:'POST',
        headers:{'Content-Type':'application/json'},
        body:''
      }).then(r=>r.json()).then(resp=>{
        if (resp.statusCode===200) {
          // The branchCode value is now handled by the new API call above,
          // so we only update the branchAddress here.
          $div.find('.branchAddress').val(resp.payload || '');
        }
      });
    }

    function addQuestion(bid){
      var $in = $('.question-input[data-branch-id="'+bid+'"]'),
          txt = $in.val().trim();
      if (!txt) return Swal.fire('Warning','Please enter a question to add.','warning'); // More user-friendly message
      var $cont = $('.questions-container[data-branch-id="'+bid+'"]');
      if ($cont.find('p.text-muted').length) $cont.empty(); // Remove the "No questions added yet" message
      $cont.append('<div class="question-item"><input class="question-text" name="questions['+bid+'][]" value="'+txt+'" readonly><button class="btn btn-danger btn-sm" onclick="$(this).parent().remove(); checkEmptyQuestions('+bid+');"><i class="fas fa-trash-alt"></i></button></div>');
      $in.val('');
    }

    // New function to check if questions container is empty
    function checkEmptyQuestions(bid) {
        var $cont = $('.questions-container[data-branch-id="'+bid+'"]');
        if ($cont.children().length === 0) {
            $cont.html('<p class="text-muted text-center py-2 mb-0"><small>No questions added yet.</small></p>');
        }
    }

    function submitTask(){
        var emp = $('#assignTo').val(),
            name = $('#taskName').val(),
            date = $('#assignDate').val();
        if (!emp || !name || !date) return Swal.fire('Warning','Please fill **Task Name**, **Assign Date**, and **Assign To (Employee)**.','warning');

        var forms = $('#branchDetailsContainer .branch-form');
        if (!forms.length) return Swal.fire('Warning','Please add at least one branch to assign tasks.','warning');

        var taskDetailsList = []; // This will hold your TaskDetailsDTOs

        let isValid = true; // Flag to track form validity
        forms.each(function(i, el){
          var $e = $(el),
              bn = $e.find('.branchNameSelect').val(),
              zn = $e.find('.zoneSelect').val(),
              bc = $e.find('.branchCode').val(),
              ba = $e.find('.branchAddress').val();
          // Files are handled separately for the @RequestPart("files")
          // The files for each branch are collected later from fd.getAll('files')

          if (!bn || !zn) {
              Swal.fire('Warning','Please select **Branch Name** and **Zone** for Branch #'+(i+1)+'.','warning');
              isValid = false; // Set flag to false if validation fails
              return false; // Break out of .each loop
          }

          var questions = [];
          $e.find('.question-text').each(function(_, q){
            questions.push($(q).val());
          });

          taskDetailsList.push({
              branchName: bn,
              zoneName: zn,
              branchCode: bc,
              branchAddress: ba,
              questions: questions
              // fileData, filePath, fileName, fileType, file, visitId are typically for response or internal processing, not initial submission
          });
        });

        if (!isValid) { // If any validation failed, stop submission
          return;
        }

        // Construct the TaskDTO object
        var taskDTO = {
            taskName: name,
            assignDate: date,
            assignTo: emp, // This will be employee ID
            taskDetails: taskDetailsList
        };

        var fd = new FormData();
        // Append the TaskDTO as a JSON string under the name 'visit'
        fd.append('visit', new Blob([JSON.stringify(taskDTO)], { type: 'application/json' }));

        // Append all files from all branch forms
        forms.each(function(i, el){
          var $e = $(el);
          Array.from($e.find('.branch-files')[0].files).forEach(function(f){
            fd.append('files', f); // The controller expects a List<MultipartFile> named "files"
          });
        });

        fetch('saveVisitDetails', { method:'POST', body: fd })
          .then(r=>{
              if (!r.ok) {
                  // Try to parse error message from response if available
                  return r.json().then(err => {
                      throw new Error(err.message || 'Failed to assign task. Please try again.');
                  }).catch(() => {
                      throw new Error('Failed to assign task (Network or server error). Please check your connection.');
                  });
              }
              return r.text();
          })
          .then(function(){
            Swal.fire('Success','Task assigned successfully!','success');
            $('#taskModal').modal('hide');
            $('#taskForm')[0].reset();
            $('#assignTo').val(null).trigger('change');
            $('#branchDetailsContainer').empty();
            branchCounter = 0; branchData = [];
            loadTasks();
          }).catch(function(error){
            Swal.fire('Error', error.message || 'An unexpected error occurred. Please try again.','error');
          });
      }

    function showBranchDetails(taskId){
    	  $.getJSON('getBranchesByTaskId?taskId=' + taskId, function(taskDetails){
    	    var html = '';

    	    function card(d, single){
    	      var c = '';
    	      c += '<div class="' + (single ? 'col-12' : 'col-md-6') + ' d-flex">';
    	      c += '<div class="card shadow-sm border rounded mb-3 w-100 h-100 d-flex flex-column" style="border: 1px solid #ced4da;">';

    	      // Proper colored header
    	      c += '<div class="card-header text-white" style="background: linear-gradient(-45deg, #0a5a97, #48abf7);">';
    	      c += '<h6 class="mb-0"><i class="fas fa-code-branch me-2"></i>Branch Details</h6>';
    	      c += '</div>';

    	      c += '<div class="card-body d-flex flex-column">';

    	      c += '<p><i class="fas fa-building me-2 text-primary"></i><strong>Branch Name:</strong> ' + d.branchName + '</p>';
    	      c += '<p><i class="fas fa-map-marked-alt me-2 text-info"></i><strong>Zone:</strong> ' + d.zoneName + '</p>';
    	      c += '<p><i class="fas fa-barcode me-2 text-success"></i><strong>Code:</strong> ' + d.branchCode + '</p>';
    	      c += '<p><i class="fas fa-map-marker-alt me-2 text-danger"></i><strong>Address:</strong> ' + d.branchAddress + '</p>';

    	      if (d.questions && d.questions.length > 0) {
    	        c += '<hr>';
    	        c += '<h6 class="text-primary mb-2"><i class="fas fa-question-circle me-2"></i>Questions</h6>';
    	        c += '<ul>';
    	        d.questions.forEach(function(q, i){ c += '<li>Q'+(i+1)+': ' + q + '</li>'; });
    	        c += '</ul>';
    	      } else {
    	        c += '<p class="text-muted"><em>No questions available.</em></p>';
    	      }

    	      c += '</div>'; // close card-body

    	      // View Image button - now uses branchId
    	      c += '<div class="card-footer bg-light py-2 px-3 text-start">';
    	      if (!d.fileData || d.fileData.trim() === '') {
    	        c += '<button class="btn btn-sm btn-primary view-image" data-branch-id="' + d.id + '">';
    	        c += '<i class="fas fa-image me-1"></i>View Image</button>';
    	      } else {
                // If fileData is present (which it won't be with the new API structure), you can handle it here
                c += '<button class="btn btn-sm btn-primary view-image" data-branch-id="' + d.id + '">';
    	        c += '<i class="fas fa-image me-1"></i>View Image</button>';
    	      }
    	      c += '</div>'; // close card-footer

    	      c += '</div></div>'; // close card and column div
    	      return c;
    	    }

    	    if (taskDetails && taskDetails.length === 1) {
    	      html = card(taskDetails[0], true);
    	    } else if (taskDetails && taskDetails.length > 1) {
    	      html = '<div class="row">';
    	      taskDetails.forEach(function(d){ html += card(d, false); });
    	      html += '</div>';
    	    } else {
    	      html = '<p class="text-center text-muted">No branch details available for this task.</p>';
    	    }

    	    $('#branchDetailsBody').html(html);
    	    $('#branchDetailsModal').modal('show');
    	  });
    	}

    	function fetchFile(branchId) {
    	  fetch('getFileByBranchId?branchId=' + branchId)
    	    .then(r => {
    	      if (!r.ok) {
    	        throw new Error('No image found or an error occurred.');
    	      }
    	      return r.json();
    	    })
    	    .then(data => {
    	      if (data && data.fileData) {
    	        $('#displayedImage').attr('src', 'data:image/jpeg;base64,' + data.fileData);
    	        $('#imageModal').modal('show');
    	      } else {
    	        Swal.fire('Info', 'No image associated with this branch.', 'info');
    	      }
    	    })
    	    .catch(error => {
    	      Swal.fire('Error', error.message || 'Failed to fetch image.', 'error');
    	    });
    	}
  </script>
</body>
</html>