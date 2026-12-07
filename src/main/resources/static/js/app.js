const form = document.querySelector("form");
form.addEventListener("submit", function(event) {
    event.preventDefault()
    const ticketTitle = document.querySelector("#ticketTitle").value;
    const ticketDescription = document.querySelector("#ticketDescription").value;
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
        .then(response=>{             // dealing with response after operation of request
            if(!response.ok) throw new Error("Failed to create ticket"); // here response.ok tells us about the successful request execution. resonse.ok is false if ticket creation by spring application down, server side issue, requested api endpoint didn't exist or server reject submitted data
           return response.json();
          })
        .then(ticket => {
            const message = document.querySelector("#message");
            message.textContent = "Ticket created successfully! Ticket ID: " + ticket.ticketId;
            form.reset();  // reset the form filled after giving the response
        })
});