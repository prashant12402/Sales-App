$(document).ready(function() {
    const table = $('#employeeMaster').DataTable({
        dom: 'Bfrtip',
        responsive: true,
        paging: false,
        info: false,
        ordering: true,
        searching: true,
        buttons: [
            {
                extend: 'copy',
                text: '<i class="fas fa-copy" style="color: #007bff; font-size:15px"></i>',
                className: 'btn'
            },
            {
                extend: 'excel',
                text: '<i class="fas fa-file-excel" style="color: #28a745; font-size:15px"></i>',
                className: 'btn'
            },
            {
                extend: 'pdf',
                text: '<i class="fas fa-file-pdf" style="color: #dc3545; font-size:15px"></i>',
                className: 'btn'
            },
            {
                extend: 'print',
                text: '<i class="fas fa-print" style="color: #6c757d; font-size:15px"></i>',
                className: 'btn'
            }
        ],
        columnDefs: [
            { targets: 0, orderable: false, className: 'dt-body-center' },
            { targets: 1, className: 'dt-body-left' },
            { targets: 2, className: 'dt-body-left' },
            { targets: 3, className: 'dt-body-right' },
            { targets: 4, className: 'dt-body-left' },
            { targets: 5, className: 'dt-body-left' },
            { targets: 6, className: 'dt-body-right' },
        ]
    });

    // --- EVENT DELEGATION FOR TABLE BUTTONS ---
    $('#employeeMaster tbody').on('click', '.view-attendance-btn', function() {
        const empId = $(this).data('emp-id');
        viewAttendance(empId);
    });

    $('#employeeMaster tbody').on('click', '.edit-employee-btn', function() {
        const empId = $(this).data('emp-id');
        fetchEmployeeData(empId);
    });

    $('#employeeMaster tbody').on('click', '.delete-employee-btn', function() {
        const empId = $(this).data('emp-id');
        deleteEmployee(empId);
    });
    // --- END EVENT DELEGATION ---

    // Event listener for date filter change in attendance modal
    $(document).on('change', '#attendanceDateFilter', function() {
        const selectedDate = $(this).val();
        if (currentEmpIdForAttendance && selectedDate) {
            fetchAttendanceData(currentEmpIdForAttendance, selectedDate);
        }
    });

    // Import Button Logic
    $("#importButton").on("click", function () {
      var fileInput = $("#fileInput")[0];
      var file = fileInput.files[0];

      if (!file) {
        Swal.fire({
          icon: "warning",
          title: "No file selected",
          text: "Please choose a file before importing.",
        });
        return;
      }

      var formData = new FormData();
      formData.append("file", file);

      $.ajax({
        url: "saveEmployeeMasterFile",
        type: "POST",
        data: formData,
        processData: false,
        contentType: false,
        success: function (response) {
        	if(response =="Employees data saved successfully!"){
        		Swal.fire({
                    icon: "success",
                    title: "Import Successful",
                    text: response,
                  }).then(() => {
                    window.location.reload();
                  });
        	} else{
        		Swal.fire({
                    icon: "warning",
                    title: "Import failed",
                    text: response,
                  }).then(() => {
                    window.location.reload();
                  });
        	}

        },
        error: function (xhr, status, error) {
          Swal.fire({
            icon: "error",
            title: "Import Failed",
            text: "Failed to upload and save data. Please try again.",
          });
          console.error("Error:", error);
        },
      });
    });

    // Call function to populate grade dropdown when the document is ready
    populateGradeDropdown();
});

// Global variable to store the employee ID for attendance viewing across date changes
let currentEmpIdForAttendance = null;

/**
 * Fetches the list of grades from the backend API
 * and populates the 'grade' dropdown in the form.
 */
function populateGradeDropdown() {
    $.ajax({
        url: 'getAllGradeList', // Your API endpoint
        method: 'GET',
        success: function(response) {
            const gradeDropdown = $('#grade');
            gradeDropdown.empty(); // Clear existing options
            gradeDropdown.append('<option value="">Select Grade</option>'); // Add default option

            if (response && response.statusCode === 200 && response.payload && Array.isArray(response.payload)) {
                response.payload.forEach(grade => {
                    gradeDropdown.append(`<option value="${grade}">${grade}</option>`);
                });
            } else {
                console.warn('Failed to fetch grade list or payload is not an array.');
                Swal.fire({
                    icon: 'warning',
                    title: 'Grade List Warning',
                    text: 'Could not load grade list from the server.',
                });
            }
        },
        error: function(xhr, status, error) {
            console.error('Error fetching grade list:', error);
            Swal.fire({
                icon: 'error',
                title: 'Grade List Error',
                text: 'An error occurred while fetching the grade list. Please check the backend API.',
            });
        }
    });
}


/************* SAVE NEW EMPLOYEE *****************/
function saveEmployee() {
    if (validateEmployeeFormData()) {
        try {
            var formData = {
                empId: document.getElementById("empId").value,
                empName: document.getElementById("empName").value,
                empRole: document.getElementById("empRole").value,
                empPan: document.getElementById("empPan").value,
                address: document.getElementById("address").value,
                pin: document.getElementById("pin").value,
                country: document.getElementById("country").value,
                mobile: document.getElementById("mobile").value,
                email: document.getElementById("email").value,
              //  branch: document.getElementById("branch").value,
                postalAddress: document.getElementById("postalAddress").value,
                grade: document.getElementById("grade").value,
                baseAddress: document.getElementById("baseAddress").value // **ADDED**
            };

            $.ajax({
                url: "saveEmployeeDetails",
                type: "POST",
                dataType: "json",
                contentType: "application/json",
                data: JSON.stringify(formData),
                success: function(data) {
                    try {
                        Swal.fire({
                            icon: 'success',
                            title: 'Success!',
                            text: 'Employee saved successfully.',
                        }).then(function() {
                            $('#remarkModal').modal('hide');
                            location.reload();
                        });

                    } catch (successError) {
                        console.error(successError);
                    }
                },
                error: function(error) {
                    try {
                        Swal.fire({
                            icon: 'error',
                            title: 'Error!',
                            text: 'Failed to save Employee.',
                        });
                        console.error(error);
                    } catch (errorHandlingError) {
                        console.error(errorHandlingError);
                    }
                }
            });
        } catch (outerError) {
            console.error(outerError);
        }
    }
}

/************* FETCH EMPLOYEE DATA FOR EDIT *****************/
function fetchEmployeeData(empId) {
    $('#updateButton').show();
    $('#submitButton').hide();
    document.getElementById("remarkModalLabel").textContent = "Edit Employee Information";

    $.ajax({
        url: 'getEmployeeByEmpId',
        method: 'GET',
        data: { empId: empId },
        success: function(response) {
            if (response && response.payload) {
                const payload = response.payload;

                $('#empId').val(payload.empId);
                $('#empName').val(payload.empName);
                $('#empRole').val(payload.empRole);
                $('#empPan').val(payload.empPan);
                $('#address').val(payload.address);
                $('#pin').val(payload.pin);
                $('#country').val(payload.country);
                $('#mobile').val(payload.mobile);
                $('#email').val(payload.email);
              //  $('#branch').val(payload.branch);
                $('#postalAddress').val(payload.postalAddress);
                $('#grade').val(payload.grade);
                $('#baseAddress').val(payload.baseAddress); // **ADDED**

                $('#remarkModal').modal('show');
            } else {
                Swal.fire({
                    icon: 'warning',
                    title: 'No Data!',
                    text: 'No employee data found for this ID.',
                });
            }
        },
        error: function(xhr, status, error) {
            Swal.fire({
                icon: 'error',
                title: 'Error!',
                text: 'An error occurred while fetching employee details: ' + error,
            });
        }
    });

    $('#remarkModal').on('hide.bs.modal', function () {
        window.location.reload();
    });
}

/************* CLEAR EMPLOYEE FORM *****************/
function clearEmployeeForm() {
	$('#empForm')[0].reset();
	$('#empId').val('${empId}');
	$('#remarkModalLabel').text('Add Employee Information');
    $('#updateButton').hide();
    $('#submitButton').show();
    $('.text-danger').hide();
    // Re-populate dropdown on clear/new form to ensure it's fresh
    populateGradeDropdown();
}


/************* UPDATE EMPLOYEE *****************/
function updateEmployee() {
	if (validateEmployeeFormData()) {
		var formData = {
			empId: $("#empId").val(),
			empName: $("#empName").val(),
			empRole: $("#empRole").val(),
			empPan: $("#empPan").val(),
			address: $("#address").val(),
			pin: $("#pin").val(),
			country: $("#country").val(),
			mobile: $("#mobile").val(),
			email: $("#email").val(),
			//branch: $("#branch").val(),
			postalAddress: $("#postalAddress").val(),
            grade: $("#grade").val(),
            baseAddress: $("#baseAddress").val() // **ADDED**
		};

		$.ajax({
			url: "updateEmployeeDetails",
			type: "PUT",
			dataType: "json",
			contentType: "application/json",
			data: JSON.stringify(formData),
			success: function(data) {
				try {
					console.log("Response from server:", data);
					if (data.statusCode === 200) {
						Swal.fire({
							icon: 'success',
							title: 'Success!',
							text: 'Employee details updated successfully.',
						}).then(function() {
							console.log("Reloading the page...");
							location.reload();
						});
					} else if (data.statusCode === 404) {
						Swal.fire({
							icon: 'error',
							title: 'Error!',
							text: data.message || 'Employee not found in the database.',
						}).then(function() {
							console.log("Reloading the page...");
							location.reload();
						});
					} else {
						Swal.fire({
							icon: 'error',
							title: 'Error!',
							text: data.message || 'Failed to update employee details.',
						}).then(function() {
							console.log("Reloading the page...");
							location.reload();
						});
					}
				} catch (error) {
					console.error("Error in success callback:", error);
				}
			},
			error: function(xhr, status, error) {
				Swal.fire({
					icon: 'error',
					title: 'Error!',
					text: 'Failed to update employee details. Please try again later.',
				}).then(function() {
					console.log("Reloading the page...");
					location.reload();
				});
				console.error(xhr.responseText);
				console.error(status);
				console.error(error);
			}
		});
	} else {
		Swal.fire({
			icon: 'error',
			title: 'Error!',
			text: 'Please fill out all required fields before updating employee details.',
		});
	}
}

/************* DELETE EMPLOYEE *****************/
function deleteEmployee(empId) {
    Swal.fire({
        title: 'Are you sure?',
        text: 'Do you really want to delete this employee?',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonText: 'Yes, delete it!',
        cancelButtonText: 'Cancel'
    }).then((result) => {
        if (result.isConfirmed) {
            fetch(`./deleteEmployeeDetailsByEmpId/${empId}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem('authToken')}`
                }
            })
            .then(response => {
                if (response.ok) {
                    Swal.fire({
                        icon: 'success',
                        title: 'Deleted!',
                        text: 'Employee deleted successfully!',
                    }).then(() => {
                        location.reload();
                    });
                } else {
                    return response.json().then(data => {
                        throw new Error(data.message || 'Failed to delete employee');
                    });
                }
            })
            .catch(error => {
                Swal.fire({
                    icon: 'error',
                    title: 'Error!',
                    text: 'There was an error deleting the employee: ' + error.message,
                });
            });
        }
    });
}

/************* GET EMPLOYEE ID (Helper) *****************/
function getEmpId() {
	const empIdElement = document.getElementById('empId');
	return empIdElement ? empIdElement.value : null;
}

/************* FORM VALIDATION *****************/
function validateEmployeeFormData() {
	try {
		$('.text-danger').hide();

		if ($('#empName').val().trim() === '') {
			Swal.fire({
				text: "Please enter Employee Name.",
				icon: "error",
			});
			return false;
		}
        const nameRegex = /\d/;
        if (nameRegex.test($('#empName').val().trim())) {
            Swal.fire({ text: "Name cannot contain numbers.", icon: "error" });
            $('#nameError').show();
            return false;
        }

		if ($('#empRole').val().trim() === '') {
			Swal.fire({
				text: "Please select Employee Role.",
				icon: "error",
			});
			return false;
		}

        if ($('#grade').val().trim() === '') {
            Swal.fire({
                text: "Please select Grade.",
                icon: "error",
            });
            return false;
        }

		const empPan = $('#empPan').val().trim();
		if (empPan === '') {
			Swal.fire({
				text: "Please enter Employee PAN.",
				icon: "error",
			});
			return false;
		}
		if (!/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/.test(empPan)) {
			Swal.fire({
				text: "PAN should be 10 characters long and valid format (e.g., ABCDE1234F).",
				icon: "error",
			});
            $('#panError').show();
			return false;
		}

		const mobile = $('#mobile').val().trim();
		if (mobile === '') {
			Swal.fire({
				text: "Please enter Mobile Number.",
				icon: "error",
			});
			return false;
		}
		if (!/^\d{10}$/.test(mobile)) {
			Swal.fire({
				text: "Mobile number must be exactly 10 digits.",
				icon: "error",
			});
            $('#mobileError').show();
			return false;
		}

		const email = $('#email').val().trim();
		if (email === '') {
			Swal.fire({
				text: "Please enter Email.",
				icon: "error",
			});
			return false;
		}
		const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
		if (!emailPattern.test(email)) {
			Swal.fire({
				text: "Please enter a valid Email address.",
				icon: "error",
			});
            $('#emailError').show();
			return false;
		}

		if ($('#address').val().trim() === '') {
			Swal.fire({
				text: "Please enter Assign Branch Office.",
				icon: "error",
			});
			return false;
		}

        if ($('#baseAddress').val().trim() === '') { // **ADDED BASE ADDRESS VALIDATION**
            Swal.fire({
                text: "Please enter Base Address.",
                icon: "error",
            });
            return false;
        }

        if ($('#postalAddress').val().trim() === '') {
            Swal.fire({
                text: "Please enter Postal Address.",
                icon: "error",
            });
            return false;
        }

		const pin = $('#pin').val().trim();
		if (pin === '') {
			Swal.fire({
				text: "Please enter PinCode.",
				icon: "error",
			});
			return false;
		}
		if (!/^\d{6}$/.test(pin)) {
			Swal.fire({
				text: "Pincode must be a 6-digit number.",
				icon: "error",
			});
            $('#pinError').show();
			return false;
		}

		if ($('#country').val().trim() === '') {
			Swal.fire({
				text: "Please enter Country.",
				icon: "error",
			});
			return false;
		}
        const countryRegex = /\d/;
        if (countryRegex.test($('#country').val().trim())) {
            Swal.fire({ text: "Country cannot contain numbers.", icon: "error" });
            $('#countryError').show();
            return false;
        }

		return true;
	} catch (err) {
		Swal.fire({
			text: err.message,
			icon: "error",
		});
		return false;
	}
}

/************* VIEW ATTENDANCE *****************/
function viewAttendance(empId) {
    currentEmpIdForAttendance = empId;
    const empName = $(`#employeeMaster tbody tr button.view-attendance-btn[data-emp-id="${empId}"]`).closest('tr').find('td:nth-child(2)').text();
    $('#attendanceEmployeeName').text(empName);

    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');
    const formattedToday = `${year}-${month}-${day}`;
    $('#attendanceDateFilter').val(formattedToday);

    fetchAttendanceData(empId, formattedToday);

    $('#attendanceModal').modal('show');
}

function fetchAttendanceData(empId, date) {
    $.ajax({
        url: `getAttendanceByEmpIdAndDate?empId=${empId}&date=${date}`,
        method: 'GET',
        success: function(response) {
            const attendanceTableBody = $('#attendanceTable tbody');
            attendanceTableBody.empty();

            if (response && response.payload && response.payload.length > 0) {
                response.payload.forEach(record => {
                    const recordDate = new Date(record.attendanceCreationAt);
                    const time = recordDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: true });

                    attendanceTableBody.append(`
                        <tr>
                            <td>${record.attendanceStatus}</td>
                            <td>${record.attendanceLocation}</td>
                            <td>${time}</td>
                        </tr>
                    `);
                });
            } else {
                attendanceTableBody.append('<tr><td colspan="3">No attendance records found for this date.</td></tr>');
            }
        },
        error: function(xhr, status, error) {
            Swal.fire({
                icon: 'error',
                title: 'Error!',
                text: 'Failed to fetch attendance details. Please ensure the API is running and accessible. Error: ' + error,
            });
            console.error("Error fetching attendance:", xhr.responseText);
        }
    });
}