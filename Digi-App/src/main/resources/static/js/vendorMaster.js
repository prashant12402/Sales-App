// Function to save vendor data
function saveVendor() {
    //if (validateVendorFormData()) {
        try {
            var formData = {
                vendorId: document.getElementById("vendorId").value, // Vendor ID
                vendorName: document.getElementById("vendorName").value, // Vendor Name
                contactPerson: document.getElementById("contactPerson").value, // Contact Person
                email: document.getElementById("email").value, // Email
                mobile: document.getElementById("mobile").value, // Mobile
                address: document.getElementById("address").value, // Address
                city: document.getElementById("city").value, // City
                state: document.getElementById("state").value, // State
                country: document.getElementById("country").value, // Country
                status: document.getElementById("status").value, // Status
                empId: document.getElementById("empId").value, // Employee ID
                entryDate: document.getElementById("entryDate").value, // Entry Date
                pin: document.getElementById("pin").value, // Pincode
                terminal: "your-terminal-id" // Replace with actual terminal if required
            };
//alert(formData);
            $("#loader").show(); // Show loader

            $.ajax({
                url: "/saveVendorMaster", // URL to save vendor data
                type: "POST",
                dataType: "json",
                contentType: "application/json",
                data: JSON.stringify(formData),
                success: function(data) {
                    Swal.fire({
                        icon: 'success',
                        title: 'Success!',
                        text: 'Vendor saved successfully.',
                    }).then(function() {
                        location.reload(); // Reload the page to reflect changes
                    });
                },
                error: function(error) {
                    Swal.fire({
                        icon: 'error',
                        title: 'Error!',
                        text: 'Failed to save Vendor.',
                    });
                    console.error(error);
                },
                complete: function() {
                    $("#loader").hide(); // Hide loader
                }
            });
        } catch (outerError) {
            console.error(outerError);
        }
    }
//}

// Function to delete vendor data
function deleteVendor(vendorId) {

    //alert(vendorId)
    if (confirm("Are you sure you want to delete this vendor?")) {
        $("#loader").show(); // Show loader

        $.ajax({
            url: `/deleteVendorByVendorId?vendorId=`+vendorId, // URL to delete vendor data
            type: "DELETE",
            success: function(data) {
                Swal.fire({
                    icon: 'success',
                    title: 'Deleted!',
                    text: 'Vendor deleted successfully.',
                }).then(function() {
                    location.reload(); // Reload the page to reflect changes
                });
            },
            error: function(error) {
                Swal.fire({
                    icon: 'error',
                    title: 'Error!',
                    text: 'Failed to delete vendor.',
                });
                console.error(error);
            },
            complete: function() {
                $("#loader").hide(); // Hide loader
            }
        });
    }
}


function editVendor(vendorId) {
	
    $("#loader").show(); // Show 


    $.ajax({
        url: '/getVendorMasterById', 
        method: 'GET',
        data: { vendorId: vendorId },
        success: function(response) {
            if (response && response.payload) {
                const payload = response.payload;

                
                $('#vendorId').val(payload.vendorId);
                $('#vendorName').val(payload.vendorName);
                $('#contactPerson').val(payload.contactPerson);
                $('#email').val(payload.email);
                $('#mobile').val(payload.mobile);
                $('#address').val(payload.address);
                $('#city').val(payload.city);
                $('#state').val(payload.state);
                $('#country').val(payload.country);
                $('#status').val(payload.status);
                $('#empId').val(payload.empId);
                $('#entryDate').val(payload.entryDate);
                $('#pin').val(payload.pin);
                
                $('#submitButton').hide();
                $('#updateButton').show();

                // Open the modal
                $('#remarkModal').modal('show');
            } else {
                Swal.fire({
                    icon: 'warning',
                    title: 'No Data Found',
                    text: 'No vendor data found for the provided ID.',
                });
            }
        },
        error: function(xhr, status, error) {
            Swal.fire({
                icon: 'error',
                title: 'Error!',
                text: 'An error occurred while fetching vendor details: ' + error,
            });
            console.error(error);
        },
        complete: function() {
            $("#loader").hide(); // Hide loader
        }
    });

   
    $('#remarkModal').on('hide.bs.modal', function() {
        window.location.reload();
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
        url: "/saveVendorMasterFile",
        type: "POST",
        data: formData,
        processData: false,
        contentType: false,
        success: function (response) {
        	if(response =="Vendor data saved successfully!"){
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
	


function updateVendor() {
    $("#loader").show(); // Show loader

    // Collect form data
    let vendorData = {
        vendorId: $('#vendorId').val(),
        vendorName: $('#vendorName').val(),
        contactPerson: $('#contactPerson').val(),
        email: $('#email').val(),
        mobile: $('#mobile').val(),
        address: $('#address').val(),
        city: $('#city').val(),
        state: $('#state').val(),
        country: $('#country').val(),
        status: $('#status').val(),
        empId: $('#empId').val(),
        entryDate: $('#entryDate').val(),
        pin: $('#pin').val()
    };

    $.ajax({
        url: '/updateVendorMaster', // API endpoint
        method: 'PUT', // Using PUT method
        contentType: 'application/json', // Set request type
        data: JSON.stringify(vendorData), // Convert JS object to JSON string
        success: function(response) {
            if (response.statusCode === 200) {
                Swal.fire({
                    icon: 'success',
                    title: 'Success!',
                    text: response.message
                });

                // Close the modal
                $('#remarkModal').modal('hide');

                // Reload the page after update
                setTimeout(function() {
                    window.location.reload();
                }, 1500);
            } else {
                Swal.fire({
                    icon: 'warning',
                    title: 'Update Failed!',
                    text: response.message
                });
            }
        },
        error: function(xhr, status, error) {
            Swal.fire({
                icon: 'error',
                title: 'Error!',
                text: 'An error occurred while updating vendor details: ' + error
            });
            console.error(error);
        },
        complete: function() {
            $("#loader").hide(); // Hide loader
        }
    });
}

