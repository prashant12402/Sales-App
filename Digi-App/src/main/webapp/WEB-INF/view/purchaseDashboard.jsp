<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">

<head>
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<title>Digi-Rakshak</title>
<meta content="width=device-width, initial-scale=1.0, shrink-to-fit=no"
	name="viewport" />

<style>
body {
	overflow-y: hidden;
}

iframe {
	width: 100%;
	height: 90vh;
	border: none;
}

/* Original KaiAdmin sidebar styles - keep these as they define the base hover/focus behavior */
.sidebar .nav.nav-secondary>.nav-item a:focus i, .sidebar .nav.nav-secondary>.nav-item a:hover i,
.sidebar .nav.nav-secondary>.nav-item a[data-toggle=collapse][aria-expanded=true] i,
.sidebar[data-background-color=white] .nav.nav-secondary>.nav-item a:focus i,
.sidebar[data-background-color=white] .nav.nav-secondary>.nav-item a:hover i,
.sidebar[data-background-color=white] .nav.nav-secondary>.nav-item a[data-toggle=collapse][aria-expanded=true] i
{
	color: #1572e8 !important;
}

.innerItems {
	padding-left: 31px;
}

/* Custom active state styles */
/* Active state for the top-level nav-item */
.sidebar .nav.nav-secondary > .nav-item.active > a {
    background-color: white !important;
    color: #1572e8 !important;
}

/* Active state for the icon of the top-level nav-item */
.sidebar .nav.nav-secondary > .nav-item.active > a i {
    color: #1572e8 !important;
}

/* Active state for the text of sub-items */
.sidebar .nav.nav-secondary > .nav-item .nav-collapse .nav-item.active > a .sub-item {
    color: #1572e8 !important;
}

/* Ensure caret rotates for active dropdowns, if KaiAdmin's JS doesn't handle it fully */
.sidebar .nav.nav-secondary > .nav-item.submenu-open > a .caret {
    transform: rotate(90deg);
}

</style>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<script src="./js/plugin/webfont/webfont.min.js"></script>
<script>

const loginStatus = localStorage.getItem('loginStatus');

		WebFont.load({
			google: { families: ["Public Sans:300,400,500,600,700"] },
			custom: {
				families: [
					"Font Awesome 5 Solid",
					"Font Awesome 5 Regular",
					"Font Awesome 5 Brands",
					"simple-line-icons",
				],
				urls: ["./css/fonts.min.css"],
			},
			active: function () {
				sessionStorage.fonts = true;
			},
		});
	</script>

<link rel="stylesheet" href="./css/bootstrap.min.css" />
<link rel="stylesheet" href="./css/plugins.min.css" />
<link rel="stylesheet" href="./css/kaiadmin.min.css" />
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">


</head>

<body>
	<div class="wrapper">
		<div class="sidebar" data-background-color="light">
			<div class="sidebar-logo">
				<div class="logo-header bg-info-gradient">
					<a href="purchaseDashboard" class="logo"> <span
						class="text-light">Digi-Rakshak</span>
					</a>
					<div class="nav-toggle">
						<button class="btn btn-toggle toggle-sidebar">
							<i class="gg-menu-right"></i>
						</button>
						<button class="btn btn-toggle sidenav-toggler">
							<i class="gg-menu-left"></i>
						</button>
					</div>
					<button class="topbar-toggler more">
						<i class="gg-more-vertical-alt"></i>
					</button>
				</div>
				</div>
			<div class="sidebar-wrapper scrollbar scrollbar-inner">
				<div class="sidebar-content">
					<ul class="nav nav-secondary">

						<c:forEach items="${menuList.payload}" var="menu">
							<c:set var="hasSubmenu" value="false" />
							<c:forEach items="${menuList.payload}" var="submenu">
								<c:if test="${submenu.parentId eq menu.childId && submenu.childId eq 0}">
									<c:set var="hasSubmenu" value="true" />
								</c:if>
							</c:forEach>

							<c:choose>
								<c:when test="${menu.parentId eq 0 && hasSubmenu}">
									<li class="nav-item">
										<%-- Generate a unique ID for the collapse target, e.g., using menu.childId or menu.menuName --%>
										<c:set var="collapseId" value="${menu.menuName.replace(' ', '')}Collapse" />
										<a data-bs-toggle="collapse" href="#${collapseId}" aria-expanded="false" class="menu-dropdown-toggle">
											<i class="${menu.menuIcon}"></i>
											<p>${menu.menuName}</p>
											<span class="caret"></span>
										</a>
										<div class="collapse innerItems" id="${collapseId}">
											<ul class="nav nav-collapse">
												<c:forEach items="${menuList.payload}" var="submenu">
													<c:if test="${submenu.parentId eq menu.childId && submenu.childId eq 0}">
														<li class="nav-item"> <%-- Add nav-item to submenu items too for consistent active handling --%>
															<a href="#" onclick="loadPage(event, '${submenu.menuHandlerName}')" data-menu-handler="${submenu.menuHandlerName}">
																<span class="sub-item">${submenu.menuName}</span>
															</a>
														</li>
													</c:if>
												</c:forEach>
											</ul>
										</div>
									</li>
								</c:when>
								<c:when test="${menu.parentId eq 0 && !hasSubmenu}">
									<li class="nav-item">
										<a href="${menu.menuHandlerName}" onclick="loadPage(event, '${menu.menuHandlerName}')" data-menu-handler="${menu.menuHandlerName}">
											<i class="${menu.menuIcon}"></i>
											<p>${menu.menuName}</p>
										</a>
									</li>
								</c:when>
								<%-- Note: menu.childId eq 0 for submenus is already handled within the hasSubmenu block --%>
							</c:choose>
						</c:forEach>
						</ul>
				</div>
			</div>
		</div>
		<div class="main-panel" style="height: 105vh;">
			<div class="main-header">
				<div class="main-header-logo">
					<div class="logo-header" data-background-color=""
						style="background-color: #1572e8;">
						<a href="index.html" class="logo"> <img
							src="./img/kaiadmin/logo_light.svg" alt="navbar brand"
							class="navbar-brand" height="20" />
						</a>
						<div class="nav-toggle">
							<button class="btn btn-toggle toggle-sidebar">
								<i class="gg-menu-right"></i>
							</button>
							<button class="btn btn-toggle sidenav-toggler">
								<i class="gg-menu-left"></i>
							</button>
						</div>
						<button class="topbar-toggler more">
							<i class="gg-more-vertical-alt"></i>
						</button>
					</div>
					</div>
				<nav
					class="navbar navbar-header navbar-header-transparent navbar-expand-lg border-bottom">
					<div class="container-fluid">
						<ul class="navbar-nav topbar-nav ms-md-auto align-items-center">
							<li
								class="nav-item topbar-icon dropdown hidden-caret d-flex d-lg-none">
								<a class="nav-link dropdown-toggle" data-bs-toggle="dropdown"
								href="#" role="button" aria-expanded="false"
								aria-haspopup="true"> <i class="fa fa-search"></i>
							</a>
								<ul class="dropdown-menu dropdown-search animated fadeIn">
									<form class="navbar-left navbar-form nav-search">
										<div class="input-group">
											<input type="text" placeholder="Search ..."
												class="form-control" />
										</div>
									</form>
								</ul>
							</li>


							<li class="nav-item topbar-icon dropdown hidden-caret"><img
								src="././img/cropped-DigitalIndia-Logo.jpg" alt="..."
								width="150" /></li>

							<li class="nav-item topbar-user dropdown hidden-caret"><a
								class="dropdown-toggle profile-pic" data-bs-toggle="dropdown"
								href="#" aria-expanded="false">
									<div class="avatar-sm">
										<img src="./img/profile.png" alt="..."
											class="avatar-img rounded-circle" />
									</div> <span class="profile-username"> <span class="op-7">Hi,</span>
										<span id="welcomeMessage" class="fw-bold"></span>
								</span>
							</a>
								<ul class="dropdown-menu dropdown-user animated fadeIn">
									<div class="dropdown-user-scroll scrollbar-outer">
										<li>
											<div class="user-box">
												<div class="avatar-lg">
													<img src="./img/profile.png" alt="..."
														class="avatar-img rounded-circle" />
												</div>
												<div class="u-text">
													<span id="welcomeMessage2" class="fw-bold"></span> <span
														id="welcomeMessage3" class="fw-bold"></span>


												</div>
											</div>
										</li>
										<li>
											<div class="dropdown-divider"></div> <a class="dropdown-item"
											href="#">Notifications</a>

											<div class="dropdown-divider"></div> <a class="dropdown-item"
											id="logoutButton" href="./">Logout</a>
										</li>
									</div>
								</ul></li>
						</ul>
					</div>
				</nav>
				</div>

			<div class="container">
				<iframe id="contentFrame" src="./homepage" width="100%"
					height="700px"></iframe>
			</div>

		</div>

		</div>
	<script src="./js/core/jquery-3.7.1.min.js"></script>
	<script src="./js/core/popper.min.js"></script>
	<script src="./js/core/bootstrap.min.js"></script>

	<script src="./js/plugin/jquery-scrollbar/jquery.scrollbar.min.js"></script>

	<script src="./js/plugin/chart.js/chart.min.js"></script>

	<script src="./js/plugin/jquery.sparkline/jquery.sparkline.min.js"></script>

	<script src="./js/plugin/chart-circle/circles.min.js"></script>

	<script src="./js/plugin/datatables/datatables.min.js"></script>

	<script src="./js/plugin/bootstrap-notify/bootstrap-notify.min.js"></script>

	<script src="./js/plugin/jsvectormap/jsvectormap.min.js"></script>
	<script src="./js/plugin/jsvectormap/world.js"></script>

	<script src="./js/plugin/sweetalert/sweetalert.min.js"></script>


	<script src="./js/kaiadmin.min.js"></script>


	<script>
		function loadPage(event, page) {
			event.preventDefault();  // Prevent the default anchor link behavior
			var iframe = document.getElementById('contentFrame');
			iframe.src = "./" + page; // Set iframe src to the clicked page

            // Update active state when a page is loaded via loadPage function
            setActiveMenuItem(event.currentTarget);
		}

		document.addEventListener('DOMContentLoaded', () => {
            const userData = sessionStorage.getItem('userData');
            if (userData) {
                const parsedData = JSON.parse(userData);
                const welcomeMessageElement = document.getElementById('welcomeMessage');
                const welcomeMessageElement2 = document.getElementById('welcomeMessage2');
                const welcomeMessageElement3 = document.getElementById('welcomeMessage3');

                if (welcomeMessageElement || welcomeMessageElement2 ) {
                    welcomeMessageElement.textContent = parsedData.empName;
                    welcomeMessageElement2.textContent = parsedData.empName;
                    welcomeMessageElement3.textContent = parsedData.email;

                } else {
                    console.error('Element with id "welcomeMessage" not found.');
                }
            } else {
                console.error('No user data found. Redirecting to login page...');
                window.location.href = '.';
            }

            // Set initial active menu item based on the iframe's default src
            // This assumes the initial page is './homepage'
            const initialLink = document.querySelector(`a[data-menu-handler="homepage"]`);
            if (initialLink) {
                setActiveMenuItem(initialLink);
            }
        });

        function setActiveMenuItem(clickedElement) {
            // Remove active class and reset styles from ALL nav items
            document.querySelectorAll('.nav-item').forEach(item => {
                item.classList.remove('active');
                item.classList.remove('submenu-open'); // Remove Bootstrap's submenu-open class if present

                // Reset direct inline styles applied to 'a' tags or 'span.sub-item'
                const link = item.querySelector('a');
                if (link) {
                    link.style.backgroundColor = '';
                    link.style.color = '';
                    const icon = link.querySelector('i');
                    if(icon) icon.style.color = ''; // Reset icon color
                    const pTag = link.querySelector('p');
                    if(pTag) pTag.style.color = ''; // Reset p tag color
                }
                const subItemSpan = item.querySelector('.sub-item');
                if(subItemSpan) subItemSpan.style.color = ''; // Reset sub-item text color
            });

            // Add 'active' class to the clicked link's parent .nav-item
            // This handles both top-level items and sub-items
            let currentItem = clickedElement.closest('.nav-item');
            if (currentItem) {
                currentItem.classList.add('active');

                // Apply specific styles for the active link itself based on your CSS
                // For top-level items or direct links that are not dropdowns
                if (!clickedElement.classList.contains('menu-dropdown-toggle')) {
                    const linkText = clickedElement.querySelector('.sub-item') || clickedElement.querySelector('p');
                    const linkIcon = clickedElement.querySelector('i');
                    if (linkText) {
                        linkText.style.color = '#1572e8'; // Apply blue color to text
                    }
                    if (linkIcon) {
                        linkIcon.style.color = '#1572e8'; // Apply blue color to icon
                    }
                    // If it's a top-level item without submenu, also apply background
                    if (!clickedElement.classList.contains('menu-dropdown-toggle') && clickedElement.closest('.nav-collapse') === null) {
                         clickedElement.style.backgroundColor = 'white';
                    }
                }
            }

            // If it's a sub-item, ensure its parent collapse is open and parent nav-item is active
            const parentCollapseDiv = clickedElement.closest('.collapse.innerItems');
            if (parentCollapseDiv) {
                const parentNavItem = parentCollapseDiv.closest('.nav-item');
                if (parentNavItem) {
                    parentNavItem.classList.add('active'); // Keep parent active
                    parentNavItem.classList.add('submenu-open'); // Ensure caret rotation if applicable

                    // Make sure the parent dropdown is open (Bootstrap's show method)
                    // Use a slight delay if needed to ensure Bootstrap fully initializes
                    const bsCollapse = new bootstrap.Collapse(parentCollapseDiv, { toggle: false });
                    if (!parentCollapseDiv.classList.contains('show')) {
                        bsCollapse.show();
                    }
                }
            }
        }

        // Add event listeners to all anchor tags inside the nav
        document.querySelectorAll('.nav-item a').forEach(anchor => {
            anchor.addEventListener('click', function (event) {
                // Check if this link is a dropdown toggle
                if (this.hasAttribute('data-bs-toggle') && this.getAttribute('data-bs-toggle') === 'collapse') {
                    const targetCollapseId = this.getAttribute('href');
                    const targetCollapseElement = document.querySelector(targetCollapseId);

                    // Close other currently open dropdowns
                    document.querySelectorAll('.nav-item .collapse.show').forEach(openCollapse => {
                        if (openCollapse !== targetCollapseElement) {
                            const bsCollapse = bootstrap.Collapse.getInstance(openCollapse) || new bootstrap.Collapse(openCollapse, { toggle: false });
                            bsCollapse.hide();
                            openCollapse.closest('.nav-item').classList.remove('submenu-open');
                            openCollapse.closest('.nav-item').classList.remove('active'); // Remove active from parent of closed dropdown
                        }
                    });

                    // Manage active state for the clicked dropdown header
                    const parentNavItem = this.closest('.nav-item');
                    if (parentNavItem) {
                         // If the targetCollapse is currently shown, it means we are closing it
                        if (targetCollapseElement.classList.contains('show')) {
                            parentNavItem.classList.remove('submenu-open');
                            parentNavItem.classList.remove('active');
                             // Remove direct styles on the dropdown header when closing
                             this.style.backgroundColor = '';
                             this.style.color = '';
                             const icon = this.querySelector('i');
                             if(icon) icon.style.color = '';
                             const pTag = this.querySelector('p');
                             if(pTag) pTag.style.color = '';

                        } else {
                            // If the targetCollapse is not shown, it means we are opening it
                            setActiveMenuItem(this); // Set active state for the clicked dropdown header
                        }
                    }

                } else {
                    // This is a regular link (not a dropdown toggle), so set it active
                    setActiveMenuItem(this);
                }
            });
        });
	</script>

<script>
	document.addEventListener('DOMContentLoaded', function () {
		const logoutButton = document.getElementById('logoutButton');

		if (logoutButton) {
			logoutButton.addEventListener('click', function (event) {
				event.preventDefault(); // Prevent any default action like form submit or link click

				Swal.fire({
					title: 'Are you sure?',
					text: "You are about to log out!",
					icon: 'warning',
					showCancelButton: true,
					confirmButtonText: 'Yes, log out',
					cancelButtonText: 'No, stay logged in',
				}).then((result) => {
					if (result.isConfirmed) {
						// Call the backend logout API
						fetch('logout', {
							method: 'POST',
							credentials: 'include'
						})
						.then(response => response.json())
						.then(data => {
							console.log('Logout API response:', data);

							if (data.statusCode === 200) {
								Swal.fire({
									title: 'Logged Out',
									text: data.message,
									icon: 'success',
									timer: 1500,
									showConfirmButton: false
								}).then(() => {
									window.location.href = './'; 
								});
							} else {
								Swal.fire({
									title: 'Logout Failed',
									text: data.message,
									icon: 'error'
								});
							}
						})
						.catch(error => {
							console.error('Logout API call failed:', error);
							Swal.fire({
								title: 'Error',
								text: 'Logout failed due to a network or server issue.',
								icon: 'error'
							});
						});
					}
				});
			});
		} else {
			console.error('Logout button not found.');
		}
	});
</script>
</body>

</html>