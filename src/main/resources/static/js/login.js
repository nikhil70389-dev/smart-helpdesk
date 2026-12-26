console.log("Login js file loaded successfully!");

const form = document.getElementById("loginForm");
form.addEventListener("submit", function(event){
     event.preventDefault();
     const email = document.getElementById("email").value;
     const password = document.getElementById("password").value;
     const message = document.getElementById("message");



    fetch("/api/csrf")
         .then(response => response.json())
         .then(csrf => {
            // Your login POST request goes here.
             const headers = {
                 "Content-Type": "application/json"
             };

            headers[csrf.headerName] = csrf.token;
            fetch("/api/users/login", {
                method: "POST",
                headers: headers,
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            })
                .then(Response => {
                    if(Response.ok){
                        console.log("User successfully logged in");
                        message.style.color = "green";
                        message.textContent = "User logged in successfully!";
                        window.location.href = "/";
                    }
                    else if (Response.status === 401) {
                        console.warn('Login failed!! user is unauthorised');
                        message.style.color = "red";
                        message.textContent = "Login failed!! user unauthorised!!!";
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