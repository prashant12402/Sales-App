$(document).ready(function () {
    const table = $('#groupMaster').DataTable({
        dom: 'Bfrtip',
        responsive: true,
        pageLength: 7,
        buttons: [
            {
              extend: 'copy',
              text: '<i class="fas fa-copy" style="color: #007bff; font-size:15px"></i>', // Blue for Copy
              className: 'btn'
            },
            {
              extend: 'excel',
              text: '<i class="fas fa-file-excel" style="color: #28a745; font-size:15px"></i>', // Green for Excel
              className: 'btn'
            },
            {
              extend: 'pdf',
              text: '<i class="fas fa-file-pdf" style="color: #dc3545; font-size:15px"></i>', // Red for PDF
              className: 'btn'
            },
            {
              extend: 'print',
              text: '<i class="fas fa-print" style="color: #6c757d; font-size:15px"></i>', // Gray for Print
              className: 'btn'
            }
          ]
    });
});

function saveNewGroup() {
	
if (validateGroupFormData()) {
}
    try {
            var formData = {
                groupId: $("#groupId").val(),
                groupName: $("#groupName").val(),
                groupDescription: $("#groupDescription").val(),
                createdDate: $("#createdDate").val(),
                empId: $("#empId").val(),
            };
            

            $.ajax({
                url: "saveOrUpdateGroupMaster",
                type: "POST",
                dataType: "json",
                contentType: "application/json",
                data: JSON.stringify(formData),
                success: function (data) {
					
                    try {
                        Swal.fire({
                            icon: 'success',
                            title: 'Success!',
                            text: 'Group Master saved successfully.',
                        }).then(function(){
                         location.reload();
                        });

                    } catch (successError) {
                        console.error(successError);
                    }
                },
                error: function (error) {
                    try {
                        Swal.fire({
                            icon: 'error',
                            title: 'Error!',
                            text: 'Failed to save Group Master.',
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
function resetForm() {
    try {
        $("#groupForm")[0].reset();
    } catch (resetError) {
        console.error(resetError);
    }
}
function updateGroupMaster() {
	
if (validateGroupFormData()) {
}
    try {
            var formData = {
                groupId: $("#groupId").val(),
                groupName: $("#groupName").val(),
                groupDescription: $("#groupDescription").val(),
                createdDate: $("#createdDate").val(),
                empId: $("#empId").val(),
            };
            
            $.ajax({
                url: "updateGroupMaster",
                type: "POST",
                dataType: "json",
                contentType: "application/json",
                data: JSON.stringify(formData),
                success: function (data) {
					
                    try {
                        Swal.fire({
                            icon: 'success',
                            title: 'Success!',
                            text: 'Group Master Updated successfully.',
                        }).then(function(){
                         location.reload();
                        });

                    } catch (successError) {
                        console.error(successError);
                    }
                },
                error: function (error) {
                    try {
                        Swal.fire({
                            icon: 'error',
                            title: 'Error!',
                            text: 'Failed to Update Group Master.',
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



function fetchGroupDetails(groupId) {
    document.getElementById("updateButton").style.display = "inline-block";
    document.getElementById("submitButton").style.display = "none";
    document.getElementById("addRemarkModalLabel").style.display = "none";
    document.getElementById("editRemarkModalLabel").style.display = "inline-block";

    fetch(`./getGroupById?groupId=${groupId}`, {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json'
        }
    })
    .then(response => response.json())
    .then(data => {
        if (data) {
            document.getElementById('groupId').value = data.payload.groupId || '';
            document.getElementById('groupName').value = data.payload.groupName || '';
            document.getElementById('groupDescription').value = data.payload.groupDescription || '';
            document.getElementById('empId').value = data.payload.empId || '#';

            // Format and set createdDate
            let rawDate = data.payload.createdDate;
            let formattedDate = rawDate ? new Date(rawDate).toISOString().split('T')[0] : '';
            document.getElementById('createdDate').value = formattedDate;

            document.getElementById('addRemarkModalLabel').style.display = 'none';
            document.getElementById('editRemarkModalLabel').style.display = 'block';
            $('#remarkModal').modal('show');
        }
    })
    .catch(error => {
        console.error('Error fetching group data:', error);
    });

    $('#remarkModal').on('hidden.bs.modal', function () {
        location.reload();
    });
}



function validateGroupFormData() {
	try {
		errStr = "";
		if ($('#groupName').val() == '') {
			Swal.fire({
				text: "Please enter Group Name.",
				icon: "error",
			});
			return false;
		}
		if ($('#groupDescription').val() == '') {
        	Swal.fire({
        		text: "Please Select Group description.",
        		icon: "error",
        	});
        	return false;
        }
		return true;
	} catch (err) {
		alert(err.message);
	}
}
function deleteGroupDetails(groupId) {
    Swal.fire({
        title: 'Are you sure?',
        text: "Do you really want to delete this group?",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Yes, delete it!'
    }).then((result) => {
        if (result.isConfirmed) {
            $.ajax({
                url: `./deleteEmployeeDetailsByGroupId/${groupId}`,
                type: 'DELETE',
                contentType: 'application/json',
                success: function(data, textStatus, xhr) {
                    if (xhr.status === 200) {
                        // Remove the group row from the table
                        $('#groupRow-' + groupId).remove();
                        Swal.fire({
                            icon: 'success',
                            title: 'Deleted!',
                            text: 'Group Master deleted successfully.'
                        }).then(function() {
                            location.reload();
                        });
                    } else {
                        Swal.fire({
                            icon: 'error',
                            title: 'Error!',
                            text: 'Failed to delete Group Master.'
                        }).then(function() {
                            location.reload();
                        });
                    }
                },
                error: function(xhr, textStatus, errorThrown) {
                    console.error("Error:", errorThrown);
                    Swal.fire({
                        icon: 'error',
                        title: 'Error!',
                        text: 'An error occurred while deleting the group.'
                    });
                }
            });
        }
    });
}


  $(document).ready(function () {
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
        url: "/saveGroupMasterFile",
        type: "POST",
        data: formData,
        processData: false,
        contentType: false,
        success: function (response) {
        	if(response =="Group data saved successfully!"){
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
  });

	

