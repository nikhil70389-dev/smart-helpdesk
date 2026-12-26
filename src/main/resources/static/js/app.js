console.log("JS file loaded successfully!");

const form = document.querySelector("form");
const ticketList = document.getElementById("ticketList");
const logOutBtn = document.getElementById("logOutBtn");

const previousPageBtn = document.getElementById("previousPageBtn");
const nextPageBtn = document.getElementById("nextPageBtn");
const pageInfo = document.getElementById("pageInfo");
const ticketCount = document.getElementById("ticketCount");

let currentUserRole = null;

// PAGINATION VARIABLES

let currentPage = 0;
const pageSize = 10;


// CREATE TICKET

if (form) {
    form.addEventListener("submit", function(event) {
        event.preventDefault();

        const ticketTitle = document.querySelector("#ticketTitle").value;
        const ticketDescription = document.querySelector("#ticketDescription").value;

        fetch("/api/csrf")
            .then(response => response.json())
            .then(csrf => {
                return fetch("/api/tickets", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        [csrf.headerName]: csrf.token
                    },
                    body: JSON.stringify({
                        ticketTitle: ticketTitle,
                        ticketDescription: ticketDescription
                    })
                });
            })
            .then(response => {
                if (response.ok) {
                    document.getElementById("message").textContent =
                        "Ticket created successfully!";

                    form.reset();
                    window.location.href = "/";
                } else {
                    throw new Error("Failed to create ticket.");
                }
            })
            .catch(error => {
                console.error(error);
                document.getElementById("message").textContent =
                    "Something went wrong. Please try again later.";
            });
    });
}


// LOAD CURRENT USER DETAILS

function loadCurrentUser() {
    const loggedInUserIdDiv =
        document.getElementById("loggedInUserIdContainer");

    const loggedInUserNameDiv =
        document.getElementById("loggedInUserNameContainer");

    const loggedInUserRoleDiv =
        document.getElementById("loggedInUserRoleContainer");

    return fetch("/api/users/me")
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to load user details.");
            }

            return response.json();
        })
        .then(user => {
            console.log("User details retrieved successfully");

            const userId = document.createElement("p");
            userId.className = "userId";

            const userName = document.createElement("p");
            userName.className = "userName";

            const userRole = document.createElement("p");
            userRole.className = "userRole";

            userId.textContent = "ID: " + user.userId;
            userName.textContent = user.userName;
            userRole.textContent = user.role;

            loggedInUserIdDiv.appendChild(userId);
            loggedInUserNameDiv.appendChild(userName);
            loggedInUserRoleDiv.appendChild(userRole);

            currentUserRole = user.role;
        });
}


// LOAD TICKETS WITH PAGINATION

function loadTickets(page = currentPage) {

    fetch("/api/tickets?page=" + page + "&size=" + pageSize)
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to load tickets.");
            }

            return response.json();
        })
        .then(pageData => {

            // Handle deletion of the last ticket on the current page.
            // If that page no longer exists, move to the previous page.
            if (pageData.content.length === 0 &&
                pageData.totalPages > 0 &&
                page >= pageData.totalPages) {

                currentPage = pageData.totalPages - 1;
                loadTickets(currentPage);
                return;
            }

            currentPage = pageData.number;

            ticketList.innerHTML = "";

            const tickets = pageData.content;

            tickets.forEach(ticket => {

                const ticketCard = document.createElement("div");
                ticketCard.className = "ticket-card";

                const ticketHeader = document.createElement("div");
                ticketHeader.className = "ticket-header";

                const ticketTitle = document.createElement("h3");
                ticketTitle.textContent = ticket.ticketTitle;

                const ticketDescription = document.createElement("p");
                ticketDescription.className = "ticket-description";
                ticketDescription.textContent = ticket.ticketDescription;

                const ticketStatus = document.createElement("span");
                ticketStatus.className =
                    "ticket-status " +
                    ticket.ticketStatus.toLowerCase().replaceAll("_", "-");

                ticketStatus.textContent = ticket.ticketStatus;

                const ticketActions = document.createElement("div");
                ticketActions.className = "ticket-actions";

                ticketHeader.appendChild(ticketTitle);
                ticketHeader.appendChild(ticketStatus);

                ticketCard.appendChild(ticketHeader);
                ticketCard.appendChild(ticketDescription);

                // Only ADMIN gets status update and delete controls.
                if (currentUserRole === "ADMIN") {

                    const statusDropdown = document.createElement("select");

                    const statuses = ["OPEN", "IN_PROGRESS", "CLOSED"];

                    statuses.forEach(status => {
                        const option = document.createElement("option");
                        option.value = status;
                        option.textContent = status;
                        option.selected = (status === ticket.ticketStatus);

                        statusDropdown.appendChild(option);
                    });

                    statusDropdown.addEventListener("change", function() {
                        updateTicketStatus(ticket.ticketId, statusDropdown.value);
                    });

                    const ticketDeleteBtn = document.createElement("button");
                    ticketDeleteBtn.type = "button";
                    ticketDeleteBtn.textContent = "Delete";
                    ticketDeleteBtn.className = "delete-ticket";

                    ticketDeleteBtn.addEventListener("click", function() {
                        deleteTicket(ticket);
                    });

                    ticketActions.appendChild(statusDropdown);
                    ticketActions.appendChild(ticketDeleteBtn);
                }

                ticketCard.appendChild(ticketActions);
                ticketList.appendChild(ticketCard);
            });

            // UPDATE PAGINATION INFORMATION

            pageInfo.textContent =
                "Page " + (pageData.number + 1) +
                " of " + Math.max(pageData.totalPages, 1);

            ticketCount.textContent =
                "Total tickets: " + pageData.totalElements;

            previousPageBtn.disabled = pageData.first;
            nextPageBtn.disabled = pageData.last || pageData.totalPages === 0;

            if (tickets.length === 0) {
                ticketList.textContent = "No tickets found.";
            }
        })
        .catch(error => {
            console.error(error);
            ticketList.textContent = "Unable to load tickets.";
        });
}


// PREVIOUS AND NEXT PAGE

if (previousPageBtn) {
    previousPageBtn.addEventListener("click", function() {
        if (currentPage > 0) {
            loadTickets(currentPage - 1);
        }
    });
}

if (nextPageBtn) {
    nextPageBtn.addEventListener("click", function() {
        loadTickets(currentPage + 1);
    });
}


// UPDATE TICKET STATUS

function updateTicketStatus(ticketId, newStatus) {
    fetch("/api/csrf")
        .then(response => response.json())
        .then(csrf => {
            return fetch("/api/tickets/" + ticketId + "/status", {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    [csrf.headerName]: csrf.token
                },
                body: JSON.stringify(newStatus)
            });
        })
        .then(response => {
            if (response.ok) {
                loadTickets();
            } else {
                throw new Error("Failed to update ticket status.");
            }
        })
        .catch(error => {
            console.error(error);
            alert("Unable to update ticket status.");
        });
}


// DELETE TICKET

function deleteTicket(ticket) {
    fetch("/api/csrf")
        .then(response => response.json())
        .then(csrf => {
            return fetch("/api/tickets/" + ticket.ticketId, {
                method: "DELETE",
                headers: {
                    [csrf.headerName]: csrf.token
                }
            });
        })
        .then(response => {
            if (response.ok) {
                loadTickets();
            } else {
                throw new Error("Failed to delete ticket.");
            }
        })
        .catch(error => {
            console.error(error);
            alert("Unable to delete ticket.");
        });
}


// LOGOUT

if (logOutBtn) {
    logOutBtn.addEventListener("click", function() {
        fetch("/api/csrf")
            .then(response => response.json())
            .then(csrf => {
                return fetch("/api/users/logout", {
                    method: "POST",
                    headers: {
                        [csrf.headerName]: csrf.token
                    }
                });
            })
            .then(response => {
                if (response.ok) {
                    window.location.href = "/login.html";
                } else {
                    throw new Error("Logout failed.");
                }
            })
            .catch(error => {
                console.error(error);
                alert("Unable to log out. Please try again.");
            });
    });
}


// INITIALIZE DASHBOARD

document.addEventListener("DOMContentLoaded", function() {

    if (ticketList) {
        loadCurrentUser()
            .then(() => {
                loadTickets();
            })
            .catch(error => {
                console.error(error);
                ticketList.textContent = "Unable to load user details.";
            });
    }
});