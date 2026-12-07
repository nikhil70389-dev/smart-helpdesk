console.log("JS file loaded successfully!");

const form = document.querySelector("form");

form.addEventListener("submit", function(event) {
    event.preventDefault()
    const ticketTitle = document.querySelector("#ticketTitle").value;
    const ticketDescription = document.querySelector("#ticketDescription").value;
    const message = document.querySelector("#message");
    console.log(ticketTitle);
    console.log(ticketDescription);

    //  so far our form is sending the form data but our controller is expecting a json file for ticket creation so
    //  first we have convert the form data into JSON formatted string then sent to request body and then connect our frontend to backend api by fetch()
    fetch("/api/tickets", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            ticketTitle: ticketTitle,
            ticketDescription: ticketDescription
        })
    })

        .then(response=>{             // dealing with response after operation of request. when Spring Boot responds JavaScript receives a Response object
            if(!response.ok) throw new Error("Failed to create ticket"); // here response.ok tells us about the successful request execution. resonse.ok is false if ticket creation by spring application down, server side issue, requested api endpoint didn't exist or server reject submitted data
            return response.json();
          })
        .then(ticket => {
            message.style.color = "green";
            message.textContent = "Ticket created successfully! Ticket ID: " + ticket.ticketId;
            form.reset();  // reset the form filled after giving the response
            loadTickets();
        })
        .catch(error => {
            // check error in above cases including network issues
            message.style.color = "red";
        message.textContent = "Something went wrong.Please try again.";
        console.error(error);
    })
});


function loadTickets(){
    const ticketList = document.querySelector("#ticketList");

    fetch("/api/tickets")   // for get request you dont need to type method as by default fetch sends Get requests, for post you have make specific request
        .then(response =>{
            if(!response.ok) throw new Error("Failed to load tickets.");

            return response.json();
        })
        .then(tickets => {
            console.log(tickets);
            ticketList.innerHTML = ""; // clearing the previous ticket list
            if(tickets.length === 0){
                ticketList.textContent = "No ticket available";
                return;
            }

            tickets.forEach(ticket =>{
                const ticketElement = document.createElement("div");
                ticketElement.className = "ticket-card";
                const ticketHeader = document.createElement("div");
                ticketHeader.className = "ticket-header";
                const ticketDescription = document.createElement("div");
                ticketDescription.className = "ticket-description";
                const ticketStatus = document.createElement("div");
                ticketStatus.className = "ticket-status " + ticket.ticketStatus.toLowerCase().replace(" ", "-");
                const ticketDeleteBtn = document.createElement("button");
                ticketDeleteBtn.textContent = "Delete";
                ticketDeleteBtn.type = "button";
                ticketDeleteBtn.className = "delete-ticket";


                const statusDropdown = document.createElement("select");
                const possibleTicketStatus = ["OPEN", "In Progress", "CLOSED"];

                possibleTicketStatus.forEach( status=> {
                    const option = document.createElement("option");

                    option.value = status;
                    option.textContent = status;
                    if (status === ticket.ticketStatus) {
                        option.selected = ticket.ticketStatus;
                    }
                    statusDropdown.appendChild(option);
                })

                statusDropdown.addEventListener("change",
                       function changeStatus(){
                               fetch(`/api/tickets/${ticket.ticketId}/status`,      // Produces: /api/tickets/105/status
                                     {
                                              method: "PUT",
                                              headers: {
                                                        "Content-Type": "text/plain"
                                                       },
                                              body : statusDropdown.value
                                         })
                               .then(Response => {
                                   if(!Response.ok) throw new Error("Failed to update status");

                                   return Response.json();
                               })
                               .then(ticket => {
                                   ticketStatus.className = "ticket-status " + ticket.ticketStatus.toLowerCase().replace(" ", "-");
                                   ticketStatus.textContent = ticket.ticketStatus;
                               })
                               .catch(error => {
                                   ticketMessage.textContent = "Something went wrong. Please try again later";
                                   console.error(error);
                               })
                       }
                )

                ticketDeleteBtn.addEventListener("click", () => deleteTicket(ticket));   // adding deletion option to tickets

                // ticketElement.textContent =
                //     ticket.ticketId + " - " +
                //     ticket.ticketTitle + " - " +
                //     ticket.ticketStatus;

                ticketHeader.textContent = ticket.ticketId + " - " + ticket.ticketTitle;
                ticketDescription.textContent = ticket.ticketDescription;
                ticketStatus.textContent = ticket.ticketStatus;


                ticketElement.appendChild(ticketHeader);
                ticketElement.appendChild(ticketDescription);
                ticketElement.appendChild(ticketStatus);
                ticketElement.appendChild(statusDropdown);
                ticketElement.appendChild(ticketDeleteBtn);

                ticketList.appendChild(ticketElement);
            })
        })
        .catch(error =>{
            console.error(error);
            ticketList.textContent = "Unable to load ticket";
        })
}

function deleteTicket(ticket){
    fetch(`/api/tickets/${ticket.ticketId}`,
        {
            method: "DELETE",
        })
        .then(Response => {
            if(Response.ok){
                console.log("Ticket Deleted");
                loadTickets();
            }
            else if (Response.status === 404) {
                console.warn('Item not found.');
            }
            else throw new Error(`Request failed with status: ${Response.status}`);
        })
        .catch(error => {
            console.error(error);
        })
}