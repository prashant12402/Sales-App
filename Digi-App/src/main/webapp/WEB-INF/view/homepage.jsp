<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Daily Visit Report Dashboard</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/datatables/1.10.21/css/dataTables.bootstrap4.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap-datepicker/1.9.0/css/bootstrap-datepicker.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/select2/4.0.13/css/select2.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            font-family: "Open Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Oxygen-Sans, Ubuntu, Cantarell, "Helvetica Neue", Helvetica, Arial, sans-serif;
            font-size: 13px;
            background-color: #f5f5f5;
        }

        .card {
            border-radius: 5px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
        }

        .heading {
            color: #333;
            margin-bottom: 20px;
        }

        thead {
            /* Use the same gradient as .performance-card */
            background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
            color: white;
            position: sticky;
            top: 0;
            z-index: 1;
        }

        .btn-action {
            background-color: #028BD7;
            color: white;
            padding: 3px 6px;
            margin-right: 5px;
        }

        /* Status badges for visits */
        .status-approved {
            background-color: #28a745;
            color: white;
            padding: 3px 8px;
            border-radius: 4px;
            font-weight: 500;
        }

        .status-completed {
            background-color: #17a2b8;
            color: white;
            padding: 3px 8px;
            border-radius: 4px;
            font-weight: 500;
        }

        .status-pending {
            background-color: #ffc107;
            color: #333;
            padding: 3px 8px;
            border-radius: 4px;
            font-weight: 500;
        }

        .status-rejected {
            background-color: #dc3545;
            color: white;
            padding: 3px 8px;
            border-radius: 4px;
            font-weight: 500;
        }

        .table-responsive {
            max-height: 600px;
            overflow-y: auto;
        }

        .table th,
        .table td {
            vertical-align: middle;
        }

        .filter-section {
            border-bottom: 1px solid #dee2e6;
            padding-bottom: 15px;
            margin-bottom: 15px;
        }

        .chart-container {
            position: relative;
            height: 300px;
            margin-bottom: 20px;
        }

        .performance-card {
            background: linear-gradient(-45deg, #0a5a97, #48abf7) !important;
            color: white;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 20px;
        }

        .performance-stat {
            text-align: center;
            padding: 15px;
            background: rgba(255, 255, 255, 0.1);
            border-radius: 8px;
            margin: 5px;
        }

        .performance-stat h4 {
            margin: 0;
            font-size: 2rem;
            font-weight: bold;
        }

        .performance-stat p {
            margin: 0;
            opacity: 0.9;
        }

        .on-time-badge {
            background-color: #28a745;
            color: white;
            padding: 2px 8px;
            border-radius: 4px;
            font-size: 0.85em;
        }

        .delayed-badge {
            background-color: #dc3545;
            color: white;
            padding: 2px 8px;
            border-radius: 4px;
            font-size: 0.85em;
        }

        .chart-section {
            background: white;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 20px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        .chart-title {
            text-align: center;
            margin-bottom: 20px;
            color: #333;
            font-weight: 600;
        }

        .pie-chart-clickable {
            cursor: pointer;
        }

        .filter-indicator {
            background-color: #17a2b8;
            color: white;
            padding: 5px 10px;
            border-radius: 15px;
            font-size: 0.85em;
            margin-bottom: 10px;
            display: inline-block;
        }

        /* Styles for the "Clear All Filters" button */
        .clear-all-filters-btn {
            background: linear-gradient(-45deg, #0a5a97, #48abf7) !important; /* Same as header background */
            color: white;
            border: none;
            padding: 8px 15px;
            border-radius: 5px;
            font-size: 0.9em;
            cursor: pointer;
            transition: background-color 0.2s ease;
        }

        .clear-all-filters-btn:hover {
            opacity: 0.9; /* Slightly dim on hover */
        }

        .clear-filter-btn {
            background-color: #6c757d;
            color: white;
            border: none;
            padding: 3px 8px;
            border-radius: 4px;
            font-size: 0.8em;
            margin-left: 10px;
            cursor: pointer;
        }

        .clear-filter-btn:hover {
            background-color: #5a6268;
        }
    </style>
</head>

<body>
    <div class="container-fluid mt-3">
        <div class="row mb-4">
            <div class="col-md-12">
                <div class="card">
                    <div class="card-body">
                        <div class="filter-section">
                            <h5 class="mb-3">Visit Report Filters</h5>
                            <div class="row g-3">
                                <div class="col-md-2">
                                    <label for="salespersonFilter" class="form-label">Salesperson</label>
                                    <select class="form-control" id="salespersonFilter">
                                        </select>
                                </div>
                                <div class="col-md-2">
                                    <label for="visitStatusFilter" class="form-label">Visit Status</label>
                                    <select class="form-control" id="visitStatusFilter">
                                        </select>
                                </div>
                                <div class="col-md-2">
                                    <label for="startDate" class="form-label">From Date</label>
                                    <input type="text" class="form-control datepicker" id="startDate" placeholder="DD/MM/YYYY">
                                </div>
                                <div class="col-md-2">
                                    <label for="endDate" class="form-label">To Date</label>
                                    <input type="text" class="form-control datepicker" id="endDate" placeholder="DD/MM/YYYY">
                                </div>
                                <div class="col-md-2">
                                    <label for="visitDate" class="form-label">Visit Date</label>
                                    <input type="text" class="form-control datepicker" id="visitDate" placeholder="DD/MM/YYYY">
                                </div>
                                <div class="col-md-2 d-flex align-items-end">
                                    <button class="btn clear-all-filters-btn w-100" id="clearAllFilters">Clear All Filters</button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="row mb-4">
            <div class="col-md-12">
                <div class="performance-card">
                    <div class="row" id="performanceSummary">
                        <div class="col-md-4">
                            <div class="performance-stat">
                                <h4 id="approvedVisits"></h4>
                                <p>Approved Visits</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="performance-stat">
                                <h4 id="completedVisits"></h4>
                                <p>Completed Visits</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="performance-stat">
                                <h4 id="pendingVisits"></h4>
                                <p>Pending Visits</p>
                            </div>
                        </div>
                        <div class="col-md-4 mt-3"> <div class="performance-stat">
                                <h4 id="rejectedVisits"></h4>
                                <p>Rejected Visits</p>
                            </div>
                        </div>
                        <div class="col-md-4 mt-3"> <div class="performance-stat">
                                <h4 id="totalVisits"></h4>
                                <p>Total Visits</p>
                            </div>
                        </div>
                        <div class="col-md-4 mt-3"> <div class="performance-stat">
                                <h4 id="totalExpenses"></h4>
                                <p>Total Expenses</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="row mb-4">
            <div class="col-md-6">
                <div class="chart-section">
                    <h6 class="chart-title">Visits per Salesperson</h6>
                    <div class="chart-container">
                        <canvas id="salespersonVisitChart"></canvas>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="chart-section">
                    <h6 class="chart-title">Visit Status Distribution</h6>
                    <p class="text-center text-muted" style="font-size: 0.9em; margin-bottom: 15px;">
                        <i class="fas fa-info-circle"></i> Click on pie chart segments to filter the table below
                    </p>
                    <div class="chart-container">
                        <canvas id="visitStatusPieChart" class="pie-chart-clickable"></canvas>
                    </div>
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-12">
                <div class="card">
                    <div class="card-header" style="background: linear-gradient(-45deg, #0a5a97, #48abf7) !important; color: white;">
                        <div class="d-flex justify-content-between align-items-center">
                            <h5 class="mb-0">Daily Visit Details</h5>
                            <div id="filterIndicator" style="display: none;">
                                <span class="filter-indicator" id="filterText"></span>
                                <button class="clear-filter-btn" id="clearFilter">
                                    <i class="fas fa-times"></i> Clear Filter
                                </button>
                            </div>
                        </div>
                    </div>
                    <div class="card-body">
                        <div class="table-responsive">
                            <table id="visitReportTable" class="table table-striped table-bordered">
                                <thead>
                                    <tr>
                                        <th>Sr. No.</th>
                                        <th>Visit ID</th>
                                        <th>Salesperson</th>
                                        <th>Organization</th>
                                        <th>Zone</th>
                                        <th>Address</th>
                                        <th>Visit Date</th>
                                        <th>Purpose</th>
                                        <th>Outcome</th>
                                        <th>Products Discussed</th>
                                        <th>Order Booked</th>
                                        <th>Order Value</th>
                                        <th>Status</th>
                                        <th>Location</th>
                                        <th>Expense Status</th>
                                    </tr>
                                </thead>
                                <tbody id="visitReportTableBody">
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/datatables/1.10.21/js/jquery.dataTables.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/datatables/1.10.21/js/dataTables.bootstrap4.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/bootstrap-datepicker/1.9.0/js/bootstrap-datepicker.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/select2/4.0.13/js/select2.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/3.9.1/chart.min.js"></script>

    <script>
        let salespersonVisitChart;
        let visitStatusPieChart;
        let visitReportTable;
        let currentPieFilter = null;
        let lastApiData = null;
        let allSalespersonsCount = 0;

        jQuery(document).ready(function () {
            // Initialize datepickers
            $('.datepicker').datepicker({
                format: 'dd/mm/yyyy',
                autoclose: true,
                todayHighlight: true
            });

            // Populate dropdowns
            populateSalespersons();
            populateVisitStatuses();

            // Initialize charts and table
            initializeCharts();
            initializeTable();
            fetchApiData(); // Initial data load

            // Filter events: Trigger fetchApiData on change for all filters
            $('#salespersonFilter, #visitStatusFilter').change(function() {
                fetchApiData();
            });
            
            // For datepickers, the 'changeDate' event is more reliable for programmatic changes
            $('#startDate, #endDate, #visitDate').on('changeDate', function(e) {
                fetchApiData();
            });

            // Clear filter button for pie chart specific filter
            $('#clearFilter').click(function() {
                currentPieFilter = null;
                $('#filterIndicator').hide();
                updateUiWithApiData(lastApiData);
            });

            // Clear All Filters button
            $('#clearAllFilters').click(function() {
                $('#salespersonFilter').val('all').trigger('change');
                $('#visitStatusFilter').val('all').trigger('change');
                $('#startDate').val('');
                $('#endDate').val('');
                $('#visitDate').val('');
                currentPieFilter = null; // Also clear any active pie chart filter
                $('#filterIndicator').hide(); // Hide the pie chart filter indicator
                // Trigger fetchApiData after clearing all filters
                fetchApiData();
            });
        });

        function populateSalespersons() {
            // Using the provided API to get employees with role "employee"
            $.ajax({
                url: './getEmployeesWithRoleEmployee',
                method: 'GET',
                success: function(response) {
                    if (response && response.length > 0) {
                        const $salespersonFilter = $('#salespersonFilter');
                        $salespersonFilter.empty();
                        $salespersonFilter.append('<option value="all">All Salespersons</option>');
                        response.forEach(function(emp) {
                            $salespersonFilter.append('<option value="' + emp.empId + '">' + emp.empName + ' -> ' + emp.empId + '</option>');
                        });
                        allSalespersonsCount = response.length;
                    }
                },
                error: function() {
                    console.error('Failed to fetch salespersons.');
                    Swal.fire('Error', 'Failed to fetch salesperson data.', 'error');
                }
            });
        }

        function populateVisitStatuses() {
            const statuses = ['All Statuses', 'Approved', 'Completed', 'Pending', 'Rejected'];
            const $visitStatusFilter = $('#visitStatusFilter');
            $visitStatusFilter.empty();
            statuses.forEach(function(status) {
                const value = status === 'All Statuses' ? 'all' : status;
                $visitStatusFilter.append('<option value="' + value + '">' + status + '</option>');
            });
        }

        function fetchApiData() {
            // Collect filter values
            const emdId = $('#salespersonFilter').val();
            const visitStatus = $('#visitStatusFilter').val();
            const fromDate = $('#startDate').val();
            const toDate = $('#endDate').val();
            const visitDate = $('#visitDate').val();

            // Build query params
            let params = [];
            if (emdId && emdId !== 'all') params.push('emdId=' + encodeURIComponent(emdId));
            if (visitStatus && visitStatus !== 'all') params.push('visitStatus=' + encodeURIComponent(visitStatus));
            if (fromDate) params.push('fromDate=' + encodeURIComponent(formatDateForApi(fromDate)));
            if (toDate) params.push('toDate=' + encodeURIComponent(formatDateForApi(toDate)));
            if (visitDate) params.push('visitDate=' + encodeURIComponent(formatDateForApi(visitDate)));

            const query = params.length ? '?' + params.join('&') : '';

            const apiUrl = 'getComprehensiveVisitReport' + query;

            $.ajax({
                url: apiUrl,
                method: 'GET',
                success: function(response) {
                    if (response && response.payload) {
                        lastApiData = response.payload;
                        updateUiWithApiData(response.payload);
                    } else { // Handle cases where payload might be empty or null, but no 404 alert
                        lastApiData = { dailyVisits: [], expenses: [] }; // Clear data
                        updateUiWithApiData(lastApiData);
                    }
                },
                error: function(xhr) {
                    let errorMessage = 'Failed to fetch visit data.';
                    if (xhr.responseJSON && xhr.responseJSON.message) {
                        errorMessage = xhr.responseJSON.message;
                    }
                    // Only show a general error if it's not a specific "No Data" 404 scenario you want to suppress
                    if (xhr.status !== 404 || !(xhr.responseJSON && (xhr.responseJSON.message === "No data found matching the criteria" || xhr.responseJSON.message.includes("No data")))) {
                        Swal.fire('Error', errorMessage, 'error');
                    }
                    lastApiData = { dailyVisits: [], expenses: [] }; // Clear data on error
                    updateUiWithApiData(lastApiData);
                }
            });
        }

        function formatDateForApi(dateStr) {
            // Convert DD/MM/YYYY to YYYY-MM-DD
            if (!dateStr) return '';
            const parts = dateStr.split('/');
            if (parts.length !== 3) return '';
            return parts[2] + '-' + parts[1] + '-' + parts[0];
        }

        function updateUiWithApiData(apiData) {
            if (!apiData || (!apiData.dailyVisits && !apiData.expenses)) {
                apiData = { dailyVisits: [], expenses: [] };
            }

            let filteredVisits = apiData.dailyVisits || [];

            // Apply pie chart filter if active
            if (currentPieFilter && currentPieFilter !== 'all') {
                filteredVisits = filteredVisits.filter(function(visit) {
                    return visit.status && visit.status.toLowerCase() === currentPieFilter;
                });
            }

            // Update summary cards
            updateSummaryCards(apiData.dailyVisits || [], apiData.expenses || []);

            // Update charts
            updateCharts(apiData.dailyVisits || []);

            // Update table
            updateTable(filteredVisits, apiData.expenses || []);
        }

        function scrollToPerformanceTable() {
            const tableCard = document.querySelector('.card .card-header h5.mb-0');
            if (tableCard) {
                tableCard.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        }

        function initializeCharts() {
            // Salesperson Visit Chart (Line Chart)
            const ctx1 = document.getElementById('salespersonVisitChart').getContext('2d');
            salespersonVisitChart = new Chart(ctx1, {
                type: 'bar',
                data: {
                    labels: [],
                    datasets: [{
                        label: 'Total Visits',
                        data: [],
                        backgroundColor: 'rgba(10, 90, 151, 0.7)',
                        borderColor: 'rgba(10, 90, 151, 1)',
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'top',
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                stepSize: 1
                            }
                        }
                    }
                }
            });

            // Visit Status Pie Chart
            const ctx2 = document.getElementById('visitStatusPieChart').getContext('2d');
            visitStatusPieChart = new Chart(ctx2, {
                type: 'pie',
                data: {
                    labels: [],
                    datasets: [{
                        data: [],
                        backgroundColor: [],
                        borderWidth: 2,
                        borderColor: '#fff',
                        hoverBorderWidth: 4,
                        hoverBorderColor: '#333'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom',
                        },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    const label = context.label || '';
                                    const value = context.parsed;
                                    const total = context.dataset.data.reduce(function(a, b) { return a + b; }, 0);
                                    const percentage = ((value / total) * 100).toFixed(1);
                                    return label + ': ' + percentage + '%';
                                }
                            }
                        }
                    },
                    onClick: function(event, elements) {
                        if (elements.length > 0) {
                            const elementIndex = elements[0].index;
                            const label = visitStatusPieChart.data.labels[elementIndex];
                            const status = label.includes('Total') ? 'all' : label.split(' ')[0].toLowerCase(); 

                            if (status === 'all') {
                                currentPieFilter = null;
                                $('#filterIndicator').hide();
                            } else {
                                currentPieFilter = status;
                                $('#filterText').text('Showing: ' + label.split('(')[0].trim() + ' Visits Only');
                                $('#filterIndicator').show();
                            }
                            updateUiWithApiData(lastApiData);
                            scrollToPerformanceTable();
                        }
                    }
                }
            });
        }

        function initializeTable() {
            visitReportTable = $('#visitReportTable').DataTable({
                pageLength: 10,
                lengthChange: false,
                searching: true,
                ordering: true,
                columnDefs: [
                    { orderable: false, targets: [0, 8, 9, 10, 12, 13, 14] } 
                ]
            });
        }

        function updateSummaryCards(dailyVisits, expenses) {
            let totalVisits = dailyVisits.length;
            let approvedVisits = dailyVisits.filter(function(visit) { return visit.status === 'Approved'; }).length;
            let completedVisits = dailyVisits.filter(function(visit) { return visit.status === 'Completed'; }).length;
            let pendingVisits = dailyVisits.filter(function(visit) { return visit.status === 'Pending' || visit.status === 'In_Progress'; }).length;
            let rejectedVisits = dailyVisits.filter(function(visit) { return visit.status === 'Rejected'; }).length;
            let totalExpenses = expenses.reduce(function(sum, expense) { return sum + (expense.totalExpense || 0); }, 0);

            $('#totalVisits').text(totalVisits);
            $('#approvedVisits').text(approvedVisits);
            $('#completedVisits').text(completedVisits);
            $('#pendingVisits').text(pendingVisits);
            $('#rejectedVisits').text(rejectedVisits);
            $('#totalExpenses').text(totalExpenses.toFixed(2));
        }

        function updateCharts(dailyVisits) {
            // Group visits by salesperson for the bar chart
            const salespersonVisits = dailyVisits.reduce(function(acc, visit) {
                acc[visit.salesperson] = (acc[visit.salesperson] || 0) + 1;
                return acc;
            }, {});

            const salespersonLabels = Object.keys(salespersonVisits);
            const salespersonData = Object.values(salespersonVisits);

            salespersonVisitChart.data.labels = salespersonLabels;
            salespersonVisitChart.data.datasets[0].data = salespersonData;
            salespersonVisitChart.update();

            // Group visits by status for the pie chart
            const statusCounts = dailyVisits.reduce(function(acc, visit) {
                acc[visit.status] = (acc[visit.status] || 0) + 1;
                return acc;
            }, {});

            const pieLabels = Object.keys(statusCounts).map(function(status) { return status + ' (' + statusCounts[status] + ')'; });
            const pieData = Object.values(statusCounts);
            const pieColors = pieData.map(function(_, index) {
                const status = Object.keys(statusCounts)[index];
                switch (status.toLowerCase()) {
                    case 'approved': return '#28a745';
                    case 'completed': return '#17a2b8';
                    case 'pending':
                    case 'in_progress':
                    return '#ffc107';
                    case 'rejected': return '#dc3545';
                    default: return '#6c757d';
                }
            });

            // Add a "Total" slice to the pie chart
            const totalVisitsPie = pieData.reduce(function(a, b) { return a + b; }, 0);
            pieLabels.push('Total (' + totalVisitsPie + ')');
            pieData.push(totalVisitsPie);
            pieColors.push('#0a1149');

            visitStatusPieChart.data.labels = pieLabels;
            visitStatusPieChart.data.datasets[0].data = pieData;
            visitStatusPieChart.data.datasets[0].backgroundColor = pieColors;
            visitStatusPieChart.update();
        }

        function updateTable(dailyVisits, expenses) {
            visitReportTable.clear();

            dailyVisits.forEach(function(visit, index) {
                // Find corresponding expense for the current visit
                const correspondingExpense = expenses.find(function(expense) {
                    return expense.tourVisitId === visit.tourVisitId;
                });
                const expenseStatus = correspondingExpense && correspondingExpense.expenseStatus ? correspondingExpense.expenseStatus : 'NA';

                const row = createTableRow(visit, index + 1, expenseStatus);
                visitReportTable.row.add(row);
            });

            visitReportTable.draw();
        }

        function createTableRow(visit, srNo, expenseStatus) { 
            const statusClass = getStatusClass(visit.status);
            const productsDiscussed = Array.isArray(visit.productsDiscussed) ? visit.productsDiscussed.join(', ') : 'NA';
            const orderBooked = visit.orderBooked ? '<span class="badge badge-success">Yes</span>' : '<span class="badge badge-danger">No</span>';

            return [
                srNo,
                visit.tourVisitId || 'NA',
                visit.salesperson || 'NA',
                visit.orgName || 'NA',
                visit.zoneName || 'NA',
                visit.organizationAddress || 'NA',
                formatDateTime(visit.visitTime),
                visit.purpose || 'NA',
                visit.outcome || 'NA',
                productsDiscussed,
                orderBooked,
                visit.orderValue !== undefined ? visit.orderValue.toFixed(2) : 'NA',
                '<span class="' + statusClass + '">' + (visit.status || 'NA') + '</span>',
                visit.location || 'NA',
                expenseStatus
            ];
        }

        function getStatusClass(status) {
            if (!status) return '';
            switch (status.toUpperCase()) {
                case 'APPROVED':
                    return 'status-approved';
                case 'COMPLETED':
                    return 'status-completed';
                case 'PENDING':
                case 'IN_PROGRESS':
                    return 'status-pending';
                case 'REJECTED':
                    return 'status-rejected';
                default:
                    return '';
            }
        }

        function formatDateTime(dateTime) {
            if (!dateTime) return 'NA';
            const date = new Date(dateTime);
            if (isNaN(date.getTime())) return dateTime;

            const day = String(date.getDate()).padStart(2, '0');
            const month = String(date.getMonth() + 1).padStart(2, '0');
            const year = date.getFullYear();
            const hours = String(date.getHours()).padStart(2, '0');
            const minutes = String(date.getMinutes()).padStart(2, '0');

            if (hours === '00' && minutes === '00') {
                return day + '-' + month + '-' + year;
            } else {
                return day + '-' + month + '-' + year + ', ' + hours + ':' + minutes;
            }
        }
    </script>
</body>

</html>