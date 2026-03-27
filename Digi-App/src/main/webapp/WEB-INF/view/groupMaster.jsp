<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
   <head>
      <meta http-equiv="X-UA-Compatible" content="IE=edge" />
      <title>Group Master - Kaiadmin Bootstrap 5 Admin Dashboard</title>
      <!-- Bootstrap CSS -->
      <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
      <!-- DataTables CSS -->
      <link href="https://cdn.datatables.net/1.13.1/css/jquery.dataTables.min.css" rel="stylesheet">
      <link href="https://cdn.datatables.net/buttons/2.3.6/css/buttons.dataTables.min.css" rel="stylesheet">
      <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
      <script src="./js/plugin/webfont/webfont.min.js"></script>
      <script>
     

      
         WebFont.load({
             google: { families: ["Public Sans:300,400,500,600,700"] },
             custom: {
                 families: [
                     "Font Awesome 5 Solid",
                     "Font Awesome 5 Regular",
                     "Font Awesome 5 Brands",
                     "simple-line-icons",
                 ],
                 urls: ["../assets/css/fonts.min.css"],
             },
             active: function () {
                 sessionStorage.fonts = true;
             },
         });
      </script>
      <!-- CSS Files -->
      <link rel="stylesheet" href="./css/plugins.min.css" />
      <link rel="stylesheet" href="./css/kaiadmin.min.css" />
      <!-- Include SweetAlert -->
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
               <div class="card-header">
                  <h4 class="card-title mb-0" style="font-size: 16px;">Group Master Info</h4>
                  <button class="btn btn-sm bg-info-gradient text-white" data-bs-toggle="modal" data-bs-target="#remarkModal"
                     data-bs-placement="top" title="Add a new group to the system">Add Group</button>
                  <input type="file" id="fileInput" class="btn btn-xs bg-info-gradient text-white col-2" accept=".xls,.xlsx" />
                  <button class="btn btn-sm bg-info-gradient text-white" data-bs-toggle="tooltip" data-bs-placement="top"
                     title="Import details of multiple groups" id="importButton">Import</button>
                     
                       <a href="./excelDocs/groupMasterExcel.xlsx" download> <button class="btn btn-sm bg-info-gradient text-white "
                     data-bs-toggle="tooltip" data-bs-placement="top"
                     title="Download Format of Group Saving Excel">Download Format in Excel</button> </a>
               </div>
               <div class="card-body">
                  <div class="table-responsive">
                     <table class="table table-striped table-bordered table-hover" id="groupMaster">
                        <thead class="bg-info-gradient text-white">
                           <tr>
                              <th>Group ID</th>
                              <th>Group Name</th>
                              <th>Group Description</th>
                              <th>Date of Creation</th>
                              <th>Employee ID</th>
                              <th>Edit</th>
                            
                              <th>Delete</th>
                           </tr>
                        </thead>
                        <tbody>
                           <c:forEach var="group" items="${groupList}">
                              <tr>
                                 <td>${group.groupId}</td>
                                 <td>${group.groupName}</td>
                                 <td>${group.groupDescription}</td>
                                 <td>
                                    <fmt:formatDate value="${group.createdDate}" pattern="yyyy-MM-dd" />
                                 </td>
                                 <td>${group.empId}</td>
                                 <td>
                                    <button class="btn btn-sm btn-success"
                                       onclick="fetchGroupDetails('${group.groupId}')">
                                    <i class="fas fa-edit"></i>
                                    </button>
                                 </td>
                                 <td>
                                    <button class="btn btn-sm btn-danger"
                                       onclick="deleteGroupDetails('${group.groupId}')">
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
      <!-- Modal Structure -->
      <div class="modal fade" id="remarkModal" tabindex="-1" aria-labelledby="remarkModalLabel" aria-hidden="true">
         <div class="modal-dialog modal-lg">
            <div class="modal-content">
               <div class="modal-header">
                  <h5 class="modal-title" id="addRemarkModalLabel">Add Group Information</h5>
                  <h5 class="modal-title" id="editRemarkModalLabel" style="display: none;">Edit Group Information</h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
               </div>
               <div class="modal-body" style="max-height: 72vh; overflow-y: auto;">
                  <form id="empForm" name="empForm">
                     <div class="p-3">
                        <b class="d-block mb-2 text-primary">Group Details</b>
                        <div class="row mb-3">
                           <div class="col-md-3"style = "display: none;">
                              <div class="form-group form-group-default" >
                                 <label for="groupId" class="form-label">Group Id</label>
                                 <input type="text" class="form-control form-control-sm" id="groupId" name="groupId" />
                              </div>
                           </div>
                           <div class="col-md-3">
                              <div class="form-group form-group-default">
                                 <label for="groupName" class="form-label">Group Name</label>
                                 <input type="text" class="form-control form-control-sm" id="groupName" name="groupName" />
                              </div>
                           </div>
                           <div class="col-md-5">
                              <div class="form-group form-group-default">
                                 <label for="groupDescription" class="form-label">Group Description</label>
                                 <input type="text" class="form-control form-control-sm" id="groupDescription" name="groupDescription" />
                              </div>
                           </div>
                           <div class="col-md-4">
                              <div class="form-group form-group-default">
                                 <label for="empId" class="form-label">Employee ID</label>
                                 <select class="form-select form-select-sm" name="empId" id="empId">
                                    <option value="#">--select--</option>
                                    <c:forEach var="employee" items="${employeeList}">
                                       <option value="${employee.empId}">${employee.empId} : ${employee.empName}</option>
                                    </c:forEach>
                                 </select>
                              </div>
                           </div>
                        </div>
                        <div class="row mb-3">
                           <div class="col-md-4">
                              <div class="form-group form-group-default">
                                 <label for="createdDate" class="form-label">Date of Creation</label>
                                 <input type="date" class="form-control form-control-sm" id="createdDate" name="createdDate" />
                              </div>
                           </div>
                        </div>
                     </div>
                  </form>
               </div>
               <div class="modal-footer">
                  <button type="button" class="btn btn-sm btn-success" onclick="saveNewGroup();"  id="submitButton">Submit</button>
                  <button class="btn btn-sm btn-success" id="updateButton" style="display: none;" onclick="updateGroupMaster()">Update</button>
                  <button type="button" class="btn btn-sm btn-danger" onclick="resetForm();">Reset</button>
               </div>
            </div>
         </div>
      </div>
      <!-- jQuery -->
      <script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
      <!-- Bootstrap JS -->
      <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
      <!-- DataTables JS -->
      <script src="https://cdn.datatables.net/1.13.1/js/jquery.dataTables.min.js"></script>
      <script src="https://cdn.datatables.net/buttons/2.3.6/js/dataTables.buttons.min.js"></script>
      <script src="https://cdn.datatables.net/buttons/2.3.6/js/buttons.html5.min.js"></script>
      <script src="https://cdn.datatables.net/buttons/2.3.6/js/buttons.print.min.js"></script>
      <script src="https://cdnjs.cloudflare.com/ajax/libs/jszip/3.10.1/jszip.min.js"></script>
      <script src="https://cdnjs.cloudflare.com/ajax/libs/pdfmake/0.2.7/pdfmake.min.js"></script>
      <script src="https://cdnjs.cloudflare.com/ajax/libs/pdfmake/0.2.7/vfs_fonts.js"></script>
      <script src="./js/core/bootstrap.min.js"></script>
      <script src="./js/groupMaster.js"></script>
      
   </body>
</html>