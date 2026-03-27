<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Role Master - DigiApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" rel="stylesheet">

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Mulish:ital,wght@0,200..1000;1,200..1000&display=swap"
        rel="stylesheet">

    <style>
        body {
            font-family: 'Mulish', sans-serif;
            font-size: 14px;
            background-color: #f8f9fa; /* Light background for the page */
        }

        .card {
            border: 1px solid #ced4da;
            box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075); /* Subtle shadow */
        }

        /* Custom header color for main card and modals - matching task assignment page */
        .card-header.bg-custom-header,
        .modal-header.bg-custom-header {
            background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
            /* Blue gradient */
            color: #ffffff !important;
            /* White text for contrast */
            border-bottom: 1px solid #99cced;
            /* A subtle border */
        }

        /* Ensure the table header gradient applies across the entire thead */
        #roleTable thead, #menuTable thead {
            background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
            color: #fff; /* Ensure text color is white */
        }

        /* Remove individual cell backgrounds to let thead gradient show through */
        #roleTable thead th, #menuTable thead th {
            background: none !important; /* This is key to making the full gradient visible */
            color: #fff !important; /* Keep text color white for readability */
        }

        /* Adjust close button for darker backgrounds in modals */
        .btn-close-white {
            filter: invert(1) grayscale(100%) brightness(200%); /* Makes the SVG icon white */
        }

        /* Blur effect for background content when modal is open */
        .blur {
            filter: blur(3px); /* Slightly less blur than original for better readability */
            pointer-events: none;
            transition: filter 0.3s ease-in-out; /* Smooth transition */
        }

        /* Style for DataTables search and length controls (if you decide to show them later) */
        .dataTables_filter, .dataTables_length {
            /* display: none !important; */ /* Uncomment to hide */
        }
    </style>
</head>

<body>
    <div class="container-fluid m-1 mt-4">
        <div class="card shadow-sm">
            <div class="card-header bg-custom-header">
                <h5 class="mb-0">Role Master</h5>
            </div>
            <div class="card-body">
                <div class="table-responsive" id="roleTableContainer">
                    <table id="roleTable" class="table table-bordered">
                        <thead>
                            <tr>
                                <th>Role</th>
                                <th class="text-center">View Access</th>
                            </tr>
                        </thead>
                        <tbody>
                            </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="modal fade" id="roleMasterModal" tabindex="-1" aria-labelledby="roleMenuHeader" aria-hidden="true">
        <div class="modal-dialog modal-xl">
            <div class="modal-content">
                <div class="modal-header bg-custom-header">
                    <h5 class="modal-title" id="roleMenuHeader">Menu Master for Role</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
                        aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <div class="table-responsive" style="max-height: 400px; overflow-y: auto;">
                        <table id="menuTable" class="table table-bordered menuTable">
                            <thead>
                                <tr>
                                    <th>Menu Id</th>
                                    <th>Menu Name</th>
                                    <th class="text-center">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.7.1/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

    <script>
        // Initialize Bootstrap modal instance
        let roleMasterModalInstance;

        $(document).ready(function () {
            // Initialize DataTables for roleTable (if needed, otherwise remove)
            // $('#roleTable').DataTable();

            loadRoles();

            // Initialize Bootstrap modal for roleMasterModal
            roleMasterModalInstance = new bootstrap.Modal(document.getElementById('roleMasterModal'), {
                backdrop: 'static', // Prevents closing when clicking outside
                keyboard: false // Prevents closing with keyboard escape key
            });

            // Add event listener for modal hide event to remove blur
            document.getElementById('roleMasterModal').addEventListener('hide.bs.modal', function () {
                $('#roleTableContainer').removeClass('blur');
            });
        });

        function loadRoles() {
            $.ajax({
                type: 'GET',
                url: 'getAllRoles', // Make sure this URL is correct for your backend
                dataType: 'json',
                success: function (rolesList) {
                    var tbody = $('#roleTable tbody');
                    tbody.empty();
                    $.each(rolesList.payload, function (i, role) {
                        var row = $('<tr>' +
                            '<td>' + role.serial.toUpperCase() + '</td>' +
                            '<td class="text-center"><button class="btn btn-info btn-sm view-button" style="font-size: 12px; background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;" data-role="' + role.serial + '"><i class="fas fa-eye me-1"></i>View Access</button></td>' +
                            '</tr>');
                        tbody.append(row);
                    });
                    // Re-initialize DataTable if you are using it for roles table as well
                    // if ($.fn.DataTable.isDataTable('#roleTable')) {
                    //     $('#roleTable').DataTable().destroy();
                    // }
                    // $('#roleTable').DataTable({
                    //     "responsive": true,
                    //     "paging": true,
                    //     "lengthChange": false,
                    //     "searching": true,
                    //     "ordering": true,
                    //     "info": true,
                    //     "autoWidth": false,
                    //     "scrollX": false,
                    // });

                    $('.view-button').off('click').on('click', function () {
                        var empRole = $(this).data('role');
                        loadMenuData(empRole);
                        openRoleModal();
                    });
                },
                error: function (error) {
                    console.error('Error loading roles:', error);
                    Swal.fire({
                        icon: 'error',
                        title: 'Oops...',
                        text: 'Failed to load roles!',
                    });
                }
            });
        }

        function openRoleModal() {
            $('#roleTableContainer').addClass('blur');
            roleMasterModalInstance.show();
        }

        function closeRoleModal() {
            roleMasterModalInstance.hide();
        }

        function loadMenuData(empRole) {
            $('#roleMenuHeader').text('Menu Master for ' + empRole.toUpperCase());
            $.ajax({
                type: 'GET',
                url: 'getAllMenuDetails', // Make sure this URL is correct for your backend
                dataType: 'json',
                success: function (allMenuResponse) {
                    var tbody = $('#menuTable tbody');
                    tbody.empty();

                    $.ajax({
                        type: 'GET',
                        url: 'getMenuDetailsByRole', // Make sure this URL is correct for your backend
                        data: { empRole: empRole },
                        dataType: 'json',
                        success: function (roleMenuResponse) {
                            $.each(allMenuResponse.payload, function (index, menu) {
                                var isAssigned = false;
                                for (var i = 0; i < roleMenuResponse.payload.length; i++) {
                                    if (menu.id === roleMenuResponse.payload[i].id) {
                                        isAssigned = true;
                                        break;
                                    }
                                }
                                var actionButton;
                                if (isAssigned) {
                                    actionButton = '<button type="button" class="btn btn-danger btn-sm toggle-action revoke" style="font-size:12px;"><i class="fas fa-times me-1"></i>Revoke</button>';
                                } else {
                                    actionButton = '<button type="button" class="btn btn-success btn-sm toggle-action assign" style="font-size:12px;"><i class="fas fa-check me-1"></i>Assign</button>';
                                }
                                var newRow = $('<tr>' +
                                    '<td>' + menu.id + '</td>' +
                                    '<td>' + menu.menuName + '</td>' +
                                    '<td class="text-center">' + actionButton + '</td>' +
                                    '</tr>');

                                // Remove existing event handlers before attaching new ones
                                newRow.find('.toggle-action.assign').off('click').on('click', function () {
                                    var menuId = menu.id;
                                    confirmAction('Assign', function () {
                                        assignMenu(empRole, menuId, newRow);
                                    });
                                });
                                newRow.find('.toggle-action.revoke').off('click').on('click', function () {
                                    var menuId = menu.id;
                                    confirmAction('Revoke', function () {
                                        revokeMenu(empRole, menuId, newRow);
                                    });
                                });
                                tbody.append(newRow);
                            });
                        },
                        error: function (error) {
                            console.error('Error loading roleMenu data:', error);
                            Swal.fire({
                                icon: 'error',
                                title: 'Oops...',
                                text: 'Failed to load menu details for role!',
                            });
                        }
                    });
                },
                error: function (error) {
                    console.error('Error loading allMenu data:', error);
                    Swal.fire({
                        icon: 'error',
                        title: 'Oops...',
                        text: 'Failed to load all menu details!',
                    });
                }
            });
        }

        function confirmAction(actionType, callback) {
            Swal.fire({
                title: 'Confirm ' + actionType,
                text: 'Do you really want to ' + actionType.toLowerCase() + ' this menu?',
                icon: 'question',
                showCancelButton: true,
                confirmButtonColor: '#0a5a97', // Matching your gradient color
                cancelButtonColor: '#d33',
                confirmButtonText: 'Yes, ' + actionType.toLowerCase() + ' it!'
            }).then((result) => {
                if (result.isConfirmed) {
                    callback();
                }
            });
        }

        function assignMenu(empRole, menuId, row) {
            $.ajax({
                type: 'PUT',
                url: 'assignMenuDetailsToRole', // Ensure this matches your backend endpoint
                data: { empRole: empRole, menuId: menuId },
                contentType: 'application/x-www-form-urlencoded',
                dataType: 'json',
                success: function (response) {
                    // Check statusCode from the response instead of response.status
                    if (response.statusCode === 200) {
                        // Update the row's button from 'Assign' to 'Revoke'
                        row.find('.toggle-action.assign')
                            .removeClass('assign btn-success')
                            .addClass('revoke btn-danger')
                            .html('<i class="fas fa-times me-1"></i>Revoke');

                        // Bind revoke functionality
                        row.find('.toggle-action.revoke').off('click').on('click', function () {
                            confirmAction('Revoke', function () {
                                revokeMenu(empRole, menuId, row);
                            });
                        });

                        // Show success alert
                        Swal.fire({
                            icon: 'success',
                            title: 'Assigned!',
                            text: response.message || 'Menu assigned successfully.'
                        });
                    } else {
                        // Handle failure response
                        Swal.fire({
                            icon: 'error',
                            title: 'Failed!',
                            text: response.message || 'Failed to assign menu.'
                        });
                    }
                },
                error: function (error) {
                    // Handle request error
                    Swal.fire({
                        icon: 'error',
                        title: 'Oops...',
                        text: 'An error occurred while assigning the menu!'
                    });
                }
            });
        }


        function revokeMenu(empRole, menuId, row) {
            $.ajax({
                type: 'PUT', // Changed from POST to PUT
                url: 'revokeMenuDetailsFromTheRole',
                data: { empRole: empRole, menuId: menuId },
                contentType: 'application/x-www-form-urlencoded',
                dataType: 'json',
                success: function (response) {
                    // Use statusCode instead of response.status
                    if (response.statusCode === 200) {
                        // Change the button from 'Revoke' to 'Assign'
                        row.find('.toggle-action.revoke')
                            .removeClass('revoke btn-danger')
                            .addClass('assign btn-success')
                            .html('<i class="fas fa-check me-1"></i>Assign');

                        // Bind assign click event
                        row.find('.toggle-action.assign').off('click').on('click', function () {
                            confirmAction('Assign', function () {
                                assignMenu(empRole, menuId, row);
                            });
                        });

                        Swal.fire({
                            icon: 'success',
                            title: 'Revoked!',
                            text: response.message || 'Menu revoked successfully.'
                        });
                    } else {
                        Swal.fire({
                            icon: 'error',
                            title: 'Failed!',
                            text: response.message || 'Failed to revoke menu.'
                        });
                    }
                },
                error: function (error) {
                    Swal.fire({
                        icon: 'error',
                        title: 'Oops...',
                        text: 'An error occurred while revoking the menu!'
                    });
                }
            });
        }

        // The previous outside click handler for the modal is no longer needed with Bootstrap's modal JS.
        // It's replaced by `backdrop: 'static'` and the `hide.bs.modal` event listener.
    </script>
</body>

</html>