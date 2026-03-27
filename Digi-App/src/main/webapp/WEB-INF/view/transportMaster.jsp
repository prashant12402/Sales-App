<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="en">

<head>
<title>Transport Master - Purchase FMS</title>
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<!-- Bootstrap and styles (same as branch master) -->
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css"
	rel="stylesheet">
<link
	href="https://cdn.datatables.net/buttons/2.3.6/css/buttons.dataTables.min.css"
	rel="stylesheet">
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
<link rel="stylesheet" href="./css/plugins.min.css" />
<link rel="stylesheet" href="./css/kaiadmin.min.css" />
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<style>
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
</style>
</head>

<body>

	<div class="row m-1 mt-4">
		<div class="col-12">
			<div class="card shadow-sm" style="border: 1px solid #ced4da;">
				<div class="card-header d-flex justify-content-between align-items-center">
					<h4 class="card-title mb-0" style="font-size: 16px;">Transport
						Master Info</h4>
					<button class="btn btn-sm bg-info-gradient text-white"
						data-bs-toggle="modal" data-bs-target="#transportModal" id="addTransportBtn">Add
						Transport</button>
				</div>
				<div class="card-body">
					<div class="table-responsive">
						<table class="table table-striped table-bordered table-hover"
							id="transportMaster">
							<thead class="bg-info-gradient text-white">
								<tr>
									<th>Transport Name</th>
									<th style="text-align: right;">Price</th>
									<th>Edit</th>
									<th>Delete</th>
								</tr>
							</thead>
							<tbody>
								<c:forEach var="transport" items="${transportList}">
									<tr>
										<td>${transport.transportName}</td>
										<td style="text-align: right;">${transport.price}</td>
										<td>
											<button class="btn btn-sm btn-success"
												onclick="editTransport(${transport.id})">
												<i class="fas fa-edit"></i>
											</button>
										</td>
										<td>
											<button class="btn btn-sm btn-danger"
												onclick="deleteTransport(${transport.id})">
												<i class="fas fa-trash"></i>
											</button>
										</td>
									</tr>
								</c:forEach>
							</tbody>
						</table>
					</div>
				</div>
			</div>
		</div>
	</div>

	<!-- Modal -->
	<div class="modal fade" id="transportModal" tabindex="-1"
		aria-labelledby="transportModalLabel" aria-hidden="true">
		<div class="modal-dialog modal-lg">
			<div class="modal-content">
				<form id="transportForm">
					<div class="modal-header">
						<h5 class="modal-title" id="transportModalLabel">Add
							Transport Information</h5>
						<button type="button" class="btn-close" data-bs-dismiss="modal"></button>
					</div>
					<div class="modal-body">
						<input type="hidden" id="transportId" />
						<div class="p-3">
							
							<div class="row mb-3">
								<div class="col-md-6">
									<label class="form-label">Transport Name</label> <input
										type="text" class="form-control form-control-sm"
										id="transportName" placeholder="Enter Transport Name" required />
								</div>
								<div class="col-md-6">
									<label class="form-label">Price</label> <input type="number"
										step="0.01" class="form-control form-control-sm" id="price"
										placeholder="Enter Price" required />
								</div>
							</div>
						</div>
					</div>
					<div class="modal-footer">
						<button type="button" class="btn btn-sm btn-danger"
							onclick="resetTransportForm();">Reset</button>
						<button type="submit" class="btn btn-sm btn-success">Submit</button>
					</div>
				</form>
			</div>
		</div>
	</div>

	<!-- Scripts -->
	<script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
	<script
		src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>

	<script>
    $(document).ready(function () {
        $('#transportMaster').DataTable({
            "lengthChange": false
        });

        // Reset form when Add Transport button is clicked
        $('#addTransportBtn').on('click', function () {
            resetTransportForm();
            $('#transportModalLabel').text('Add Transport Information');
        });

        $('#transportForm').on('submit', function (e) {
            e.preventDefault();

            const transport = {
                transportName: $('#transportName').val(),
                price: $('#price').val()
            };
            const id = $('#transportId').val();
            const url = id ? "updateTransportById?id=" + id : "saveTransporDetails";
            const method = id ? "PUT" : "POST";

            $.ajax({
                url: url,
                method: method,
                contentType: 'application/json',
                data: JSON.stringify(transport),
                success: function () {
                    Swal.fire('Success', 'Transport saved successfully!', 'success').then(() => {
                        location.reload();
                    });
                },
                error: function () {
                    Swal.fire('Error', 'Failed to save transport', 'error');
                }
            });
        });
    });

    function editTransport(id) {
        $.get("getTransportById?id=" + id, function (data) {
            const transport = data.payload;
            $('#transportId').val(transport.id);
            $('#transportName').val(transport.transportName);
            $('#price').val(transport.price);
            $('#transportModalLabel').text('Update Transport Information');
            $('#transportModal').modal('show');
        });
    }


    function deleteTransport(id) {
        Swal.fire({
            title: 'Are you sure?',
            text: 'You will not be able to recover this entry!',
            icon: 'warning',
            showCancelButton: true,
            confirmButtonText: 'Yes, delete it!',
        }).then((result) => {
            if (result.isConfirmed) {
                $.ajax({
                    url: "deleteTransportById?id=" + id,
                    method: 'DELETE',
                    success: function () {
                        Swal.fire('Deleted!', 'Transport has been deleted.', 'success').then(() => {
                            location.reload();
                        });
                    },
                    error: function () {
                        Swal.fire('Error', 'Failed to delete transport.', 'error');
                    }
                });
            }
        });
    }

    function resetTransportForm() {
        $('#transportForm')[0].reset();
        $('#transportId').val('');
        $('#transportModalLabel').text('Add Transport Information');
    }
	</script>

</body>
</html>
