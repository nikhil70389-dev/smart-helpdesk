console.log("Register js file loaded successfully!");

const form = document.getElementById("registerForm");
form.addEventListener("submit", function(event){
    event.preventDefault();
    const userName = document.getElementById("userName").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const message = document.getElementById("message");



    fetch("/api/csrf")
        .then(response => response.json())
        .then(csrf => {
            // Your register POST request goes here.
            const headers = {
                "Content-Type": "application/json"
            };

            headers[csrf.headerName] = csrf.token;
            fetch("/api/users/register", {
                method: "POST",
                headers: headers,
                body: JSON.stringify({
                    userName: userName,
                    email: email,
                    password: password
                })
            })
                .then(Response => {
                    if(Response.ok){
                        console.log("User successfully registered");
                        message.style.color = "green";
                        message.textContent = "User registered successfully!";
                        window.location.href = "/login.html";
                    }
                    else throw new Error(`Request failed with status: ${Response.status}`);
                })
                .catch(error => {
                    message.style.color = "red";
                    message.textContent = "Something went wrong.Please try again.";
                    console.error(error);
                })
        })
        .catch(error=>{
            message.style.color = "red";
            message.textContent = "Unable to connect. Please try again.";
            console.error(error);
        });
});