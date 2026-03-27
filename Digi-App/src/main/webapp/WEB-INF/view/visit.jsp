<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<title>Daily Visit Calendar</title>

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"
	rel="stylesheet">
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<link
	href="https://cdn.jsdelivr.net/npm/fullcalendar@6.1.11/index.global.min.css"
	rel="stylesheet">
<script
	src="https://cdn.jsdelivr.net/npm/fullcalendar@6.1.11/index.global.min.js"></script>

<style>
body {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
	min-height: 100vh;
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.calendar-container {
	background: white;
	border-radius: 20px;
	box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
	padding: 15px;
	margin-top: 20px;
	margin-bottom: 20px;
	max-height: 85vh;
	overflow: hidden;
}

.page-title {
	color: white;
	font-weight: 700;
	font-size: 2.5rem;
	text-align: center;
	margin-bottom: 20px;
	margin-top: 20px;
	text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

#calendar {
	border-radius: 15px;
	overflow: hidden;
	box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
	max-height: 600px;
}

/* Calendar Header Styling */
.fc .fc-toolbar-title {
	font-size: 1.3rem !important;
	font-weight: 700 !important;
	color: #667eea !important;
}

.fc .fc-daygrid-day-frame {
    min-height: 60px !important;
    max-height: 80px !important;
}

/* Hide 6th week if showing */
.fc .fc-daygrid-body tr:nth-child(6) {
	display: none !important;
}

.fc .fc-button {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
	border: none !important;
	border-radius: 8px !important;
	padding: 5px 10px !important;
    font-size: 0.85rem !important;
	font-weight: 600 !important;
	transition: all 0.3s ease !important;
}

.fc .fc-button:hover {
	transform: translateY(-2px);
	box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4) !important;
}

.fc .fc-button:disabled {
	opacity: 0.5 !important;
}

/* Day Headers */
.fc .fc-col-header-cell {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
	color: white !important;
	font-weight: 600 !important;
	padding: 6px 0 !important;
    font-size: 0.85rem !important;
	border: none !important;
}

/* Calendar Cells */
.fc .fc-daygrid-day {
	transition: all 0.3s ease;
	cursor: pointer;
}

.fc .fc-daygrid-day:hover {
	background-color: #f8f9ff !important;
	transform: scale(1.02);
}

.fc .fc-daygrid-day-number {
	font-size: 0.8rem !important;
    padding: 4px !important;
	font-weight: 600;
	color: #333;
}

/* Visit Date Highlighting */
.fc .fc-daygrid-day.has-visit {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
	position: relative;
}

.fc .fc-daygrid-day.has-visit .fc-daygrid-day-frame {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
}

.fc .fc-daygrid-day.has-visit .fc-daygrid-day-top {
	background: transparent !important;
}

.fc .fc-daygrid-day.has-visit .fc-daygrid-day-number {
	color: white !important;
	font-weight: 700 !important;
	background: rgba(255, 255, 255, 0.2);
	border-radius: 50%;
	width: 26px;
	height: 26px;
	display: flex;
	font-size: 0.8rem;
	align-items: center;
	justify-content: center;
	margin: 4px;
}

.fc .fc-daygrid-day.has-visit::after {
	content: '📍';
	position: absolute;
	font-size: 0.9rem;
    bottom: 3px;
    right: 3px;
}

/* Force background on the entire cell */
.fc .fc-daygrid-day.has-visit .fc-daygrid-day-bg {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
}

/* Today highlighting */
.fc .fc-day-today {
	background-color: #fff3cd !important;
}

.fc .fc-day-today.has-visit {
	background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%) !important;
}

/* Modal Styling */
.modal-content {
	border-radius: 20px;
	border: none;
	overflow: hidden;
}

.modal-header {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
	color: white;
	padding: 20px 30px;
}

.modal-title {
	font-weight: 700;
	font-size: 1.5rem;
}

.modal-body {
	padding: 30px;
	background: #f8f9fa;
}

.table {
	border-radius: 10px;
	overflow: hidden;
	box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
	background: white;
}

.table thead {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.table thead th {
	color: Black !important;
	font-weight: 600;
	padding: 15px;
	border: none !important;
}

.table tbody td {
	padding: 12px;
	vertical-align: middle;
}

.table-striped tbody tr:nth-of-type(odd) {
	background-color: rgba(102, 126, 234, 0.05);
}

/* Legend - Now positioned inside calendar container */
.legend {
	display: flex;
	justify-content: center;
	gap: 30px;
	margin-top: 15px;
	flex-wrap: wrap;
	padding: 10px 0;
}

.legend-item {
	display: flex;
	align-items: center;
	gap: 10px;
	background: #f8f9ff;
	padding: 8px 16px;
	border-radius: 25px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.legend-color {
	width: 22px;
	height: 22px;
	border-radius: 50%;
	box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.legend-color.visit {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.legend-color.today {
	background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%);
}

.legend-text {
	font-weight: 600;
	color: #333;
	font-size: 0.9rem;
}

/* Status Badge Styling */
.badge {
	padding: 6px 12px;
	border-radius: 20px;
	font-weight: 600;
}

a {
	color: white;
	text-decoration: none;
}
</style>

</head>
<body>

	<div class="container">
		<h1 class="page-title">Daily Visit Calendar</h1>

		<div class="calendar-container">
			<div id="calendar"></div>

			<div class="legend">
				<div class="legend-item">
					<div class="legend-color visit"></div>
					<span class="legend-text">Visit Day</span>
				</div>
				<div class="legend-item">
					<div class="legend-color today"></div>
					<span class="legend-text">Today with Visit</span>
				</div>
			</div>
		</div>
	</div>


	<!-- ================= MODAL ================= -->
	<div class="modal fade" id="visitModal" tabindex="-1">
		<div class="modal-dialog modal-xl modal-dialog-scrollable">
			<div class="modal-content">

				<div class="modal-header">
					<h5 class="modal-title">📋 Daily Visits</h5>
					<button type="button" class="btn-close btn-close-white"
						data-bs-dismiss="modal"></button>
				</div>

				<div class="modal-body">
					<table class="table table-bordered table-striped">
						<thead>
							<tr>
								<th>S No.</th>
								<th>Visit Time</th>
								<th>Salesperson</th>
								<th>Organization</th>
								<th>Zone</th>
								<th>Purpose</th>
								<th>Status</th>
							</tr>
						</thead>
						<tbody id="visitTableBody">
							<tr>
								<td colspan="7" class="text-center">Select date</td>
							</tr>
						</tbody>
					</table>
				</div>

			</div>
		</div>
	</div>

	<script>
let visitDateSet = new Set();

document.addEventListener('DOMContentLoaded', function () {

    var calendarEl = document.getElementById('calendar');

    var calendar = new FullCalendar.Calendar(calendarEl, {

        initialView: 'dayGridMonth',
        height: 'auto',
        fixedWeekCount: false,
        showNonCurrentDates: false,

        headerToolbar: {
            left: 'prev,next today',
            center: 'title',
            right: ''
        },

        dateClick: function (info) {
            fetchVisitsByDate(info.dateStr);
        },

        // 🔥 Month / navigation change
        datesSet: function () {
            applyVisitHighlights(calendar);
        }
    });


    calendar.render();
    loadVisitDates(calendar);
});


// ================= LOAD VISIT DATES =================
function loadVisitDates(calendar) {

    $.ajax({
        url: './visit-dates',
        type: 'GET',
        success: function (res) {

            if (!res.payload || res.payload.length === 0) return;

            visitDateSet = new Set(res.payload);

            // ✅ APPLY highlight AFTER data arrives
            applyVisitHighlights(calendar);
        }
    });
}




// ================= FETCH VISITS BY DATE =================
function fetchVisitsByDate(selectedDate) {

    $.ajax({
        url: './visit-by-date',
        type: 'GET',
        data: { date: selectedDate },
        success: function (res) {

            var tbody = $('#visitTableBody');
            tbody.empty();

            var data = res.payload || [];

            if (data.length === 0) {
                tbody.append(
                    '<tr>' +
                        '<td colspan="7" class="text-center text-danger fw-bold">' +
                            '❌ No visit found for this date' +
                        '</td>' +
                    '</tr>'
                );
            } else {

                data.forEach(function (visit, index) {
                    var statusBadge = getStatusBadge(visit.status);
                    
                    tbody.append(
                        '<tr>' +
                            '<td class="fw-bold">' + (index + 1) + '</td>' +
                            '<td>' + formatDateTime(visit.visitTime) + '</td>' +
                            '<td>' + (visit.salesperson || '-') + '</td>' +
                            '<td>' + (visit.orgName || '-') + '</td>' +
                            '<td>' + (visit.zoneName || '-') + '</td>' +
                            '<td>' + (visit.purpose || '-') + '</td>' +
                            '<td>' + statusBadge + '</td>' +
                        '</tr>'
                    );
                });
            }

            new bootstrap.Modal(
                document.getElementById('visitModal')
            ).show();
        },
        error: function () {
            alert('❌ Error fetching visit data');
        }
    });
}


// ================= STATUS BADGE =================
function getStatusBadge(status) {
    if (!status) return '-';
    
    var statusLower = status.toLowerCase();
    var badgeClass = 'bg-secondary';
    
    if (statusLower.includes('complete') || statusLower.includes('done')) {
        badgeClass = 'bg-success';
    } else if (statusLower.includes('pending') || statusLower.includes('scheduled')) {
        badgeClass = 'bg-warning';
    } else if (statusLower.includes('cancel')) {
        badgeClass = 'bg-danger';
    }
    
    return '<span class="badge ' + badgeClass + '">' + status + '</span>';
}


// ================= DATE FORMAT =================
function formatDateTime(dateTime) {
    if (!dateTime) return '-';

    var d = new Date(dateTime);
    return d.toLocaleDateString('en-GB') + ' ' +
           d.toLocaleTimeString('en-GB', {
               hour: '2-digit',
               minute: '2-digit'
           });
}

function applyVisitHighlights(calendar) {

    var dayCells = calendar.el.querySelectorAll('.fc-daygrid-day');

    dayCells.forEach(function (cell) {

        var dateAttr = cell.getAttribute('data-date'); // YYYY-MM-DD

        if (visitDateSet.has(dateAttr)) {
            cell.classList.add('has-visit');
        } else {
            cell.classList.remove('has-visit');
        }
    });
}

</script>
</body>
</html>